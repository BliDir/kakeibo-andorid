package com.kakeibo.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReceiptTaxPaymentExtractorTest {

    private fun taxes(text: String, totalYen: Int? = null) =
        ReceiptTaxPaymentExtractor.extractTaxes(text.trimIndent(), totalYen)

    private fun invoice(text: String) = ReceiptTaxPaymentExtractor.extractInvoiceNumber(text)

    private fun payment(text: String) = ReceiptTaxPaymentExtractor.extractPaymentMethod(text.trimIndent())

    // --- Tax: 10% ---

    @Test
    fun tax10_consumptionTaxWithPercent() {
        assertEquals(ReceiptTaxes(tax10Yen = 100), taxes("消費税等(10%) ¥100"))
    }

    @Test
    fun tax10_externalTax() {
        assertEquals(ReceiptTaxes(tax10Yen = 100), taxes("外税10% ¥100"))
    }

    @Test
    fun tax10_internalTax() {
        assertEquals(ReceiptTaxes(tax10Yen = 100), taxes("内税10% ¥100"))
    }

    @Test
    fun tax10_hyoujun() {
        assertEquals(ReceiptTaxes(tax10Yen = 100), taxes("標準税率 税 ¥100"))
    }

    @Test
    fun tax10_fullWidthAndSpaced() {
        assertEquals(ReceiptTaxes(tax10Yen = 100), taxes("消 費 税 １０％ ￥１００"))
    }

    // --- Tax: 8% ---

    @Test
    fun tax8_consumptionTaxWithPercent() {
        assertEquals(ReceiptTaxes(tax8Yen = 40), taxes("消費税等(8%) ¥40"))
    }

    @Test
    fun tax8_keigen() {
        assertEquals(ReceiptTaxes(tax8Yen = 40), taxes("軽減税率 内税 ¥40"))
    }

    @Test
    fun tax8_externalTax() {
        assertEquals(ReceiptTaxes(tax8Yen = 24), taxes("外税8% ¥24"))
    }

    // --- Tax: both rates, context and lone 内消費税 ---

    @Test
    fun bothRates_separateLines() {
        val text = """
            (8%対象 ¥540 内税 ¥40)
            (10%対象 ¥1,100 内税 ¥100)
        """
        assertEquals(ReceiptTaxes(tax10Yen = 100, tax8Yen = 40), taxes(text, totalYen = 1640))
    }

    @Test
    fun rateFromPrecedingTaxBaseLine() {
        val text = """
            (10%対象 ¥1,100)
            (内消費税等 ¥100)
            (8%対象 ¥540)
            (内消費税等 ¥40)
        """
        assertEquals(ReceiptTaxes(tax10Yen = 100, tax8Yen = 40), taxes(text, totalYen = 1640))
    }

    @Test
    fun loneInternalConsumptionTax_goesToTax10() {
        assertEquals(ReceiptTaxes(tax10Yen = 80), taxes("(内消費税等 ¥80)", totalYen = 1080))
    }

    @Test
    fun loneInternalConsumptionTax_notUsedWhenRateSpecificTaxExists() {
        val text = """
            8%消費税 ¥40
            (内消費税等 ¥140)
        """
        assertEquals(ReceiptTaxes(tax8Yen = 40), taxes(text, totalYen = 1640))
    }

    @Test
    fun taxAmountBeforeTaxBaseOnSameLine() {
        assertEquals(ReceiptTaxes(tax10Yen = 100), taxes("内税 ¥100 (10%対象 ¥1,100)"))
    }

    @Test
    fun taxRateLabelBeforeTaxAmountLabel() {
        assertEquals(ReceiptTaxes(tax10Yen = 100), taxes("税率10% 対象額 ¥1,000 税額 ¥100"))
    }

    // --- Tax: not filled in ---

    @Test
    fun missingTax_staysNull() {
        assertEquals(ReceiptTaxes(), taxes("合計 ¥1,100\nお預り ¥2,000\nお釣り ¥900"))
    }

    @Test
    fun taxWithoutRate_notFilledIn() {
        assertEquals(ReceiptTaxes(), taxes("外税 ¥100"))
        assertEquals(ReceiptTaxes(), taxes("消費税 ¥100"))
    }

    @Test
    fun taxIncludedTotal_notATaxLine() {
        assertEquals(ReceiptTaxes(), taxes("10%税込合計 ¥1,100"))
    }

    @Test
    fun taxBaseOnly_notATaxAmount() {
        assertEquals(ReceiptTaxes(), taxes("外税10%対象額 ¥1,000"))
        assertEquals(ReceiptTaxes(), taxes("(10%対象 ¥1,100)"))
    }

    @Test
    fun nonTaxable_ignored() {
        assertEquals(ReceiptTaxes(), taxes("非課税 10% ¥500"))
    }

    // --- Tax: total guard ---

    @Test
    fun taxAmountEqualToTotal_ignored() {
        assertEquals(ReceiptTaxes(), taxes("10%対象 内税 ¥1,100", totalYen = 1100))
    }

    @Test
    fun taxAmountAboveTotal_ignored() {
        assertEquals(ReceiptTaxes(), taxes("消費税10% ¥2,000", totalYen = 1100))
    }

    @Test
    fun taxAmountBelowTotal_kept() {
        assertEquals(ReceiptTaxes(tax10Yen = 100), taxes("消費税10% ¥100", totalYen = 1100))
    }

    @Test
    fun guardSkipsBadCandidate_laterValidOneUsed() {
        val text = """
            消費税10% ¥1,100
            消費税10% ¥100
        """
        assertEquals(ReceiptTaxes(tax10Yen = 100), taxes(text, totalYen = 1100))
    }

    @Test
    fun unknownOrZeroTotal_noGuard() {
        assertEquals(ReceiptTaxes(tax10Yen = 1100), taxes("消費税10% ¥1,100", totalYen = null))
        assertEquals(ReceiptTaxes(tax10Yen = 1100), taxes("消費税10% ¥1,100", totalYen = 0))
    }

    // --- Invoice registration number ---

    @Test
    fun invoice_plain() {
        assertEquals("T1234567890123", invoice("登録番号 T1234567890123"))
    }

    @Test
    fun invoice_hyphens() {
        assertEquals("T1234567890123", invoice("登録番号:T1234-5678-9012-3"))
    }

    @Test
    fun invoice_spaces() {
        assertEquals("T1234567890123", invoice("登録番号 T 1234 5678 9012 3"))
    }

    @Test
    fun invoice_fullWidth() {
        assertEquals("T1234567890123", invoice("登録番号 Ｔ１２３４５６７８９０１２３"))
    }

    @Test
    fun invoice_followedByOtherNumberOnLine() {
        assertEquals("T1234567890123", invoice("登録番号 T1234567890123 2026/11/03"))
    }

    @Test
    fun invoice_twelveDigits_rejected() {
        assertNull(invoice("登録番号 T123456789012"))
        assertNull(invoice("登録番号 T1234-5678-9012"))
    }

    @Test
    fun invoice_fourteenDigits_rejected() {
        assertNull(invoice("登録番号 T12345678901234"))
        assertNull(invoice("登録番号 T1234-5678-9012-34"))
    }

    @Test
    fun invoice_insideWord_rejected() {
        assertNull(invoice("PRODUCT1234567890123"))
    }

    @Test
    fun invoice_missing() {
        assertNull(invoice("合計 ¥1,100"))
    }

    @Test
    fun invoice_prefersLabelledLine() {
        val text = "T9999999999999\n登録番号 T1234567890123"
        assertEquals("T1234567890123", invoice(text))
    }

    // --- Payment method ---

    @Test
    fun qrPay_allKeywords() {
        for (text in listOf("PayPay ¥1,100", "PAYPAY", "楽天ペイ", "d払い", "au PAY", "auPAY", "メルペイ")) {
            assertEquals(PaymentMethod.qrPay, payment(text), text)
        }
    }

    @Test
    fun icCard_allKeywords() {
        for (
            text in listOf(
                "Suica ¥1,100", "SUICA", "PASMO", "ICOCA", "iD", "iD決済", "QUICPay", "nanaco", "WAON",
                "交通系IC", "電子マネー",
            )
        ) {
            assertEquals(PaymentMethod.icCard, payment(text), text)
        }
    }

    @Test
    fun credit_allKeywords() {
        for (text in listOf("クレジット ¥1,100", "VISA", "Visa", "Master", "MasterCard", "JCB", "AMEX")) {
            assertEquals(PaymentMethod.credit, payment(text), text)
        }
    }

    @Test
    fun cash_fallback() {
        assertEquals(PaymentMethod.cash, payment("合計 ¥1,100\nお預り ¥2,000\nお釣り ¥900"))
        assertEquals(PaymentMethod.cash, payment(""))
    }

    @Test
    fun iD_notMatchedInsideWordsOrAsUppercaseId() {
        for (text in listOf("Paid", "valid", "Android", "会員ID 12345", "ID:0001", "Identity")) {
            assertEquals(PaymentMethod.cash, payment(text), text)
        }
    }

    @Test
    fun shortTokens_notMatchedInsideWords() {
        for (text in listOf("ADVISABLE", "Mastery", "Masterpiece", "JCBX", "NAMEXA")) {
            assertEquals(PaymentMethod.cash, payment(text), text)
        }
    }

    @Test
    fun pointLines_ignoredForPayment() {
        assertEquals(PaymentMethod.cash, payment("お預り ¥2,000\nWAONポイント 12"))
    }

    @Test
    fun cardSlipWithBrand_isCredit() {
        val text = """
            クレジット売上票
            カード会社 VISA
            お支払 一括
        """
        assertEquals(PaymentMethod.credit, payment(text))
    }

    // --- Combined ---

    @Test
    fun extract_realisticReceipt() {
        val text = """
            ファミリーマート 新宿店
            登録番号 T1234-5678-9012-3
            2026年11月3日(火) 18:42
            おにぎり 軽 ¥160
            弁当 軽 ¥380
            ビール ¥1,100
            合計 ¥1,640
            (8%対象 ¥540 内消費税等 ¥40)
            (10%対象 ¥1,100 内消費税等 ¥100)
            交通系IC支払 ¥1,640
        """.trimIndent()
        assertEquals(
            ReceiptTaxPayment(
                tax10Yen = 100,
                tax8Yen = 40,
                invoiceNumber = "T1234567890123",
                payment = PaymentMethod.icCard,
            ),
            ReceiptTaxPaymentExtractor.extract(text, totalYen = 1640),
        )
    }

    @Test
    fun extract_cashReceiptWithoutTaxOrInvoice() {
        assertEquals(
            ReceiptTaxPayment(tax10Yen = null, tax8Yen = null, invoiceNumber = null, payment = PaymentMethod.cash),
            ReceiptTaxPaymentExtractor.extract("合計 ¥500\nお預り ¥1,000\nお釣り ¥500", totalYen = 500),
        )
    }
}
