package com.kakeibo.core

/** Where the extracted total came from. */
enum class TotalSource {
    /** A preferred total label: 合計, お買上(計), 御買上, ご請求額, TOTAL. */
    totalLabel,

    /** No total label; the 小計 amount was used. */
    subtotalFallback,

    /** No total or subtotal label; derived from お預り − お釣り. */
    changeFallback,
}

/** Arithmetic cross-checks that confirmed the extracted total. */
enum class TotalCheck {
    /** お預り − お釣り == total. */
    change,

    /** 小計 + 外税 == total. */
    subtotalPlusExternalTax,

    /** Sum of line items (optionally + 外税) == total. */
    itemSum,
}

/**
 * Amount actually charged, in yen.
 *
 * @property totalYen the total, or null when none was found.
 * @property confidence [Confidence.high] only when at least one arithmetic check passed;
 * [Confidence.medium] when found by a total label alone; [Confidence.low] for fallbacks, when
 * お預り − お釣り contradicts the labelled total, or when nothing was found.
 */
data class ReceiptTotal(
    val totalYen: Int?,
    val confidence: Confidence,
    val source: TotalSource?,
    val passedChecks: Set<TotalCheck> = emptySet(),
) {
    val needsReview: Boolean get() = confidence != Confidence.high
}

/**
 * Extracts the charged total from Japanese receipt OCR text.
 *
 * The text is run through [TextNormalizer] first. Lines mentioning tendered cash (お預り), change
 * (お釣り), item counts (点数), points (ポイント), balances (残高) or tax bases (`8%対象`) are never
 * read as the total. Percentages, clock times, dates and counts such as `3点` are ignored when
 * reading numbers from a line.
 */
object ReceiptTotalExtractor {

    private val totalLabelRegex =
        Regex("""合計|お買い?上げ?計?|御買い?上げ?計?|ご請求金?額|(?<![A-Za-z])TOTAL(?![A-Za-z])""", RegexOption.IGNORE_CASE)
    private val subtotalLabelRegex = Regex("""小計|SUB\s*-?\s*TOTAL""", RegexOption.IGNORE_CASE)
    private val tenderedRegex = Regex("""お?預か?り""")
    private val cashRegex = Regex("""現金""")
    private val changeRegex = Regex("""お?釣り?|釣銭|おつり""")
    private val externalTaxRegex = Regex("""外税|外消費税""")
    private val excludedRegex = Regex("""お?預か?り|お?釣り?|釣銭|おつり|点数|ポイント|残高|%\s*対象""")

    /** Tax keywords that, when they precede a total label, make it a tax total (消費税合計). */
    private val taxPrefixRegex = Regex("""消費税|税額|内税|外税|税\s*$""")

    /** Text after a label that starts a different field on the same line: (内消費税等 80). */
    private val trailingNoteRegex = Regex("""[(\[]\s*(?:内|外|消費税|税)|内税|内消費税|外税|消費税|税額""")

    private class Line(val text: String, val excluded: Boolean)

    /**
     * @param itemPrices parsed line-item prices (discounts as negative values) used for the item-sum
     * check; leave empty when items are not available.
     */
    fun extract(text: String, itemPrices: List<Int> = emptyList()): ReceiptTotal {
        val lines = TextNormalizer.normalize(ReceiptAmounts.maskNoise(text)).split("\n")
            .map { Line(it, excludedRegex.containsMatchIn(it)) }

        val subtotal = lines.indices.firstNotNullOfOrNull { labelledAmount(lines, it, subtotalLabelRegex) }
        val tendered = lastAmountOnLabelled(lines, tenderedRegex) ?: lastAmountOnLabelled(lines, cashRegex)
        val change = lastAmountOnLabelled(lines, changeRegex)
        val externalTaxes = lines
            .filter { externalTaxRegex.containsMatchIn(it.text) && !it.text.contains("対象") }
            .mapNotNull { ReceiptAmounts.lastAmount(it.text) }
        val externalTax = if (externalTaxes.isEmpty()) null else externalTaxes.sum()

        fun checksFor(total: Int): Set<TotalCheck> = buildSet {
            if (tendered != null && change != null && tendered - change == total) add(TotalCheck.change)
            if (subtotal != null && externalTax != null && subtotal + externalTax == total) {
                add(TotalCheck.subtotalPlusExternalTax)
            }
            if (itemPrices.isNotEmpty()) {
                val itemSum = itemPrices.sum()
                if (itemSum == total || (externalTax != null && itemSum + externalTax == total)) {
                    add(TotalCheck.itemSum)
                }
            }
        }

        val labelled = lines.indices.mapNotNull { labelledAmount(lines, it, totalLabelRegex) }.filter { it > 0 }
        if (labelled.isNotEmpty()) {
            // Prefer a labelled total confirmed by arithmetic; otherwise the last one (the amount
            // charged after any discounts is printed last, just before payment).
            val verified = labelled.lastOrNull { checksFor(it).isNotEmpty() }
            val total = verified ?: labelled.last()
            val checks = checksFor(total)
            val changeContradicts = tendered != null && change != null && tendered - change != total
            val confidence = when {
                checks.isNotEmpty() -> Confidence.high
                changeContradicts -> Confidence.low
                else -> Confidence.medium
            }
            return ReceiptTotal(total, confidence, TotalSource.totalLabel, checks)
        }

        if (subtotal != null && subtotal > 0) {
            return ReceiptTotal(subtotal, Confidence.low, TotalSource.subtotalFallback, checksFor(subtotal))
        }

        if (tendered != null && change != null && tendered - change > 0) {
            return ReceiptTotal(tendered - change, Confidence.low, TotalSource.changeFallback)
        }

        return ReceiptTotal(null, Confidence.low, null)
    }

    /**
     * Amount for a label on line [index]: on the same line after the label, or on the next line
     * when the label line has none. Excluded lines are never used.
     */
    private fun labelledAmount(lines: List<Line>, index: Int, label: Regex): Int? {
        val line = lines[index]
        if (line.excluded) return null
        val match = label.find(line.text) ?: return null
        if (taxPrefixRegex.containsMatchIn(line.text.substring(0, match.range.first))) return null
        if (label !== subtotalLabelRegex && subtotalLabelRegex.containsMatchIn(line.text)) return null

        val rest = line.text.substring(match.range.last + 1)
        val restUntilNote = trailingNoteRegex.find(rest)?.let { rest.substring(0, it.range.first) } ?: rest
        ReceiptAmounts.lastAmount(restUntilNote)?.let { return it }

        val next = lines.getOrNull(index + 1) ?: return null
        if (next.excluded ||
            totalLabelRegex.containsMatchIn(next.text) ||
            subtotalLabelRegex.containsMatchIn(next.text) ||
            trailingNoteRegex.containsMatchIn(next.text)
        ) {
            return null
        }
        return ReceiptAmounts.lastAmount(next.text)
    }

    private fun lastAmountOnLabelled(lines: List<Line>, label: Regex): Int? =
        lines.lastOrNull { label.containsMatchIn(it.text) }?.let { line ->
            val match = label.find(line.text) ?: return@let null
            ReceiptAmounts.lastAmount(line.text.substring(match.range.last + 1))
        }
}
