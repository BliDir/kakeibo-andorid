package com.kakeibo.core

import java.text.Normalizer

/** Consumption tax printed on a receipt, by rate. A rate that isn't printed stays null. */
data class ReceiptTaxes(
    val tax10Yen: Int? = null,
    val tax8Yen: Int? = null,
)

/** Tax, invoice registration number and payment method read from one receipt. */
data class ReceiptTaxPayment(
    val tax10Yen: Int?,
    val tax8Yen: Int?,
    val invoiceNumber: String?,
    val payment: PaymentMethod,
)

/**
 * Extracts tax amounts by rate, the qualified-invoice registration number (登録番号) and the payment
 * method from Japanese receipt OCR text. Values that aren't printed are left null rather than
 * derived.
 */
object ReceiptTaxPaymentExtractor {

    fun extract(text: String, totalYen: Int? = null): ReceiptTaxPayment {
        val taxes = extractTaxes(text, totalYen)
        return ReceiptTaxPayment(
            tax10Yen = taxes.tax10Yen,
            tax8Yen = taxes.tax8Yen,
            invoiceNumber = extractInvoiceNumber(text),
            payment = extractPaymentMethod(text),
        )
    }

    // --- Tax ---

    private enum class Rate { ten, eight }

    /** 消費税, 内税, 外税, 税額, or 税 not starting 税込 / 税抜. */
    private val taxKeywordRegex = Regex("""消費税等?|内税|外税|税額|税(?![込抜])""")
    private val nonTaxableRegex = Regex("""非課税|免税|対象外""")
    private val rate10Regex = Regex("""(?<![\d.])10\s*%|標準""")
    private val rate8Regex = Regex("""(?<![\d.])8\s*%|軽減""")
    private val internalTaxRegex = Regex("""内消費税""")

    /**
     * Rules:
     * - A tax line (消費税, 内税, 外税, 税…) with `10%` / `標準` → [ReceiptTaxes.tax10Yen];
     *   with `8%` / `軽減` → [ReceiptTaxes.tax8Yen]. The rate may also come from a preceding
     *   `(10%対象 ¥1,100)` line.
     * - A lone 内消費税 line with no rate → tax10Yen, but only when no rate-specific tax was found
     *   (otherwise it is a combined figure and can't be split without guessing).
     * - The amount is the first one after the tax keyword and before any `対象` (tax base).
     * - When [totalYen] is known and positive, amounts `>= totalYen` are ignored.
     * - The first amount found for a rate wins; a rate that isn't printed stays null.
     */
    fun extractTaxes(text: String, totalYen: Int? = null): ReceiptTaxes {
        var tax10: Int? = null
        var tax8: Int? = null
        var loneInternal: Int? = null
        var previousContextRate: Rate? = null

        for (raw in text.split("\n")) {
            val line = TextNormalizer.normalize(raw)
            if (line.isEmpty()) continue
            val rate = rateOf(line)
            val amount = if (nonTaxableRegex.containsMatchIn(line)) {
                null
            } else {
                taxAmount(TextNormalizer.normalize(ReceiptAmounts.maskNoise(raw)))
                    ?.takeIf { it > 0 && (totalYen == null || totalYen <= 0 || it < totalYen) }
            }

            if (amount != null) {
                when (rate ?: previousContextRate) {
                    Rate.ten -> if (tax10 == null) tax10 = amount
                    Rate.eight -> if (tax8 == null) tax8 = amount
                    null -> if (loneInternal == null && internalTaxRegex.containsMatchIn(line)) loneInternal = amount
                }
            }
            // A "(10%対象 ¥1,100)" line sets the rate for a following "(内消費税等 ¥100)" line.
            previousContextRate = if (line.contains("対象") && !taxKeywordRegex.containsMatchIn(line)) rate else null
        }

        if (tax10 == null && tax8 == null) tax10 = loneInternal
        return ReceiptTaxes(tax10Yen = tax10, tax8Yen = tax8)
    }

    /** Rate named on [line]; null when none, or when both rates appear (ambiguous). */
    private fun rateOf(line: String): Rate? {
        val ten = rate10Regex.containsMatchIn(line)
        val eight = rate8Regex.containsMatchIn(line)
        return when {
            ten && !eight -> Rate.ten
            eight && !ten -> Rate.eight
            else -> null
        }
    }

    /** First amount after a tax keyword and before any `対象`, trying each keyword in turn. */
    private fun taxAmount(maskedLine: String): Int? =
        taxKeywordRegex.findAll(maskedLine).firstNotNullOfOrNull { keyword ->
            val rest = maskedLine.substring(keyword.range.last + 1)
            val base = rest.indexOf("対象")
            firstAmount(if (base >= 0) rest.substring(0, base) else rest)
        }

    private fun firstAmount(text: String): Int? {
        // Split at the first amount boundary so lastAmount sees just one number.
        val firstNumber = Regex("""\d""").find(text) ?: return null
        val end = Regex("""[^\d,]""").find(text, firstNumber.range.first)?.range?.first ?: text.length
        return ReceiptAmounts.lastAmount(text.substring(0, end))
    }

    // --- Invoice registration number ---

    /** `T` + 13 digits, allowing spaces or hyphens between digits; a 14th digit rejects the match. */
    private val invoiceRegex = Regex("""(?<![A-Za-z0-9])T[ \t-]*(\d(?:[ \t-]*\d){12})(?!-?\d)""")

    /** Returns the registration number normalized to `T1234567890123`, or null. */
    fun extractInvoiceNumber(text: String): String? {
        val normalized = Normalizer.normalize(text, Normalizer.Form.NFKC)
        val matches = invoiceRegex.findAll(normalized).toList()
        if (matches.isEmpty()) return null
        // Prefer the number on a 登録番号 line when several T-numbers appear.
        val labelled = matches.firstOrNull { m ->
            val lineStart = normalized.lastIndexOf('\n', m.range.first) + 1
            normalized.substring(lineStart, m.range.first).contains("登録")
        }
        val match = labelled ?: matches.first()
        return "T" + match.groupValues[1].filter { it.isDigit() }
    }

    // --- Payment method ---

    private fun word(pattern: String, ignoreCase: Boolean = true): Regex = Regex(
        """(?<![A-Za-z])(?:$pattern)(?![A-Za-z])""",
        if (ignoreCase) setOf(RegexOption.IGNORE_CASE) else emptySet(),
    )

    private val paymentRules: List<Pair<PaymentMethod, List<Regex>>> = listOf(
        PaymentMethod.qrPay to listOf(
            word("""PayPay"""),
            Regex("""楽天ペイ"""),
            word("""d払い"""),
            word("""au\s*PAY"""),
            Regex("""メルペイ"""),
        ),
        PaymentMethod.icCard to listOf(
            word("""Suica|PASMO|ICOCA|QUICPay|nanaco|WAON"""),
            // Case-sensitive: "ID" on receipts is usually a member/terminal ID.
            word("""iD""", ignoreCase = false),
            Regex("""交通系|電子マネー"""),
        ),
        PaymentMethod.credit to listOf(
            Regex("""クレジット"""),
            word("""VISA|Master(?:\s*Card)?|JCB|AMEX|American\s*Express"""),
        ),
    )

    /**
     * First matching category in priority order qrPay → icCard → credit; otherwise
     * [PaymentMethod.cash]. Lines about points (ポイント) are skipped so "WAONポイント" on a cash
     * receipt doesn't count as an IC payment.
     */
    fun extractPaymentMethod(text: String): PaymentMethod {
        val lines = TextNormalizer.normalize(text).split("\n").filterNot { it.contains("ポイント") }
        for ((method, patterns) in paymentRules) {
            if (lines.any { line -> patterns.any { it.containsMatchIn(line) } }) return method
        }
        return PaymentMethod.cash
    }
}
