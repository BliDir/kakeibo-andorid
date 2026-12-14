package com.kakeibo.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReceiptTotalExtractorTest {

    private fun extract(text: String, itemPrices: List<Int> = emptyList()) =
        ReceiptTotalExtractor.extract(text.trimIndent(), itemPrices)

    private fun assertTotal(
        expected: Int?,
        confidence: Confidence,
        text: String,
        itemPrices: List<Int> = emptyList(),
    ): ReceiptTotal {
        val result = extract(text, itemPrices)
        assertEquals(expected, result.totalYen, "total for:\n$text")
        assertEquals(confidence, result.confidence, "confidence for:\n$text")
        return result
    }

    // --- Preferred labels: same line ---

    @Test
    fun label_goukei_sameLine() {
        assertTotal(1280, Confidence.medium, "合計 ¥1,280")
    }

    @Test
    fun label_okaiage_sameLine() {
        assertTotal(1280, Confidence.medium, "お買上 1,280円")
    }

    @Test
    fun label_okaiageKei_sameLine() {
        assertTotal(1280, Confidence.medium, "お買上計 ¥1,280")
    }

    @Test
    fun label_onKaiage_sameLine() {
        assertTotal(1280, Confidence.medium, "御買上 ¥1,280")
    }

    @Test
    fun label_goseikyuugaku_sameLine() {
        assertTotal(1280, Confidence.medium, "ご請求額 ¥1,280")
    }

    @Test
    fun label_total_caseInsensitive() {
        assertTotal(1280, Confidence.medium, "TOTAL ¥1,280")
        assertTotal(1280, Confidence.medium, "Total 1280")
    }

    @Test
    fun label_fullWidthAndSpacedOcr_normalized() {
        assertTotal(1280, Confidence.medium, "合 計 ￥１, ２８０")
    }

    // --- Preferred labels: next line ---

    @Test
    fun label_goukei_nextLine() {
        assertTotal(1280, Confidence.medium, "合計\n¥1,280")
    }

    @Test
    fun label_okaiage_nextLine() {
        assertTotal(1280, Confidence.medium, "お買上\n1,280円")
    }

    @Test
    fun label_okaiageKei_nextLine() {
        assertTotal(1280, Confidence.medium, "お買上計\n¥1,280")
    }

    @Test
    fun label_onKaiage_nextLine() {
        assertTotal(1280, Confidence.medium, "御買上\n¥1,280")
    }

    @Test
    fun label_goseikyuugaku_nextLine() {
        assertTotal(1280, Confidence.medium, "ご請求額\n¥1,280")
    }

    @Test
    fun label_total_nextLine() {
        assertTotal(1280, Confidence.medium, "TOTAL\n¥1,280")
    }

    @Test
    fun label_nextLineExcluded_notUsed() {
        assertNull(extract("合計\nお預り ¥2,000").totalYen)
    }

    @Test
    fun subtotalLabel_notMistakenForTotal() {
        val result = extract("SUBTOTAL ¥1,000")
        assertEquals(1000, result.totalYen)
        assertEquals(TotalSource.subtotalFallback, result.source)
    }

    // --- Exclusions ---

    @Test
    fun excluded_tendered() = assertNull(extract("お預り ¥2,000").totalYen)

    @Test
    fun excluded_change() {
        assertNull(extract("お釣り ¥720").totalYen)
        assertNull(extract("お釣 ¥720").totalYen)
        assertNull(extract("釣銭 ¥720").totalYen)
    }

    @Test
    fun excluded_itemCount() = assertNull(extract("合計点数 3").totalYen)

    @Test
    fun excluded_points() = assertNull(extract("ポイント合計 120").totalYen)

    @Test
    fun excluded_balance() = assertNull(extract("残高合計 ¥5,000").totalYen)

    @Test
    fun excluded_taxBase() {
        assertNull(extract("8%対象合計 ¥540").totalYen)
        assertNull(extract("10%対象 合計 ¥740").totalYen)
    }

    @Test
    fun excluded_lines_neverChosenOverTotal() {
        val text = """
            お買上点数 3点
            合計 ¥1,280
            お預り ¥2,000
            お釣り ¥720
            今回ポイント 12
            残高 ¥3,456
        """
        assertEquals(1280, extract(text).totalYen)
    }

    @Test
    fun taxTotal_notMistakenForTotal() {
        val result = extract("消費税合計 ¥116\n合計 ¥1,280")
        assertEquals(1280, result.totalYen)
    }

    // --- Noise on a line ---

    @Test
    fun percentage_ignored() {
        assertTotal(1100, Confidence.medium, "合計(10%) ¥1,100")
    }

    @Test
    fun percentageAfterAmount_ignored() {
        assertTotal(1100, Confidence.medium, "TOTAL ¥1,100 10%")
    }

    @Test
    fun colonTime_ignored() {
        assertTotal(1280, Confidence.medium, "合計 ¥1,280 18:42")
    }

    @Test
    fun kanjiTime_ignored() {
        assertTotal(1280, Confidence.medium, "合計 1,280円 18時42分")
    }

    @Test
    fun itemCount_onTotalLine_ignored() {
        assertTotal(1280, Confidence.medium, "合計 3点 ¥1,280")
    }

    @Test
    fun internalTaxNote_onTotalLine_ignored() {
        assertTotal(1080, Confidence.medium, "合計 ¥1,080 (内消費税等 ¥80)")
    }

    @Test
    fun lastAmount_ignoresNoise() {
        assertEquals(500, ReceiptTotalExtractor.lastAmount("10:00 8% 3点 ¥500"))
        assertEquals(-100, ReceiptTotalExtractor.lastAmount("値引 -100"))
        assertEquals(-100, ReceiptTotalExtractor.lastAmount("割引 ▲100"))
        assertNull(ReceiptTotalExtractor.lastAmount("18:42 10%"))
    }

    // --- Realistic receipts ---

    @Test
    fun externalTax_subtotalPlusTax_high() {
        val result = assertTotal(
            1100,
            Confidence.high,
            """
            スーパーマルエツ
            2026/11/03 18:42
            牛乳          ¥250
            食パン        ¥180
            洗剤          ¥570
            小計        ¥1,000
            外税10%       ¥100
            合計        ¥1,100
            """,
        )
        assertEquals(setOf(TotalCheck.subtotalPlusExternalTax), result.passedChecks)
        assertEquals(TotalSource.totalLabel, result.source)
        assertFalse(result.needsReview)
    }

    @Test
    fun externalTax_mixedRates_summed() {
        val result = assertTotal(
            1094,
            Confidence.high,
            """
            小計        ¥1,000
            (8%対象      ¥300)
            (10%対象     ¥700)
            外税8%        ¥24
            外税10%       ¥70
            合計        ¥1,094
            """,
        )
        assertEquals(setOf(TotalCheck.subtotalPlusExternalTax), result.passedChecks)
    }

    @Test
    fun internalTax_keywordOnly_medium() {
        assertTotal(
            1080,
            Confidence.medium,
            """
            おにぎり      ¥160
            弁当          ¥920
            小計        ¥1,080
            (内税8%対象  ¥1,080)
            (内消費税等     ¥80)
            合計        ¥1,080
            """,
        )
    }

    @Test
    fun internalTax_itemSum_high() {
        val result = assertTotal(
            1080,
            Confidence.high,
            """
            おにぎり      ¥160
            弁当          ¥920
            (内消費税等     ¥80)
            合計        ¥1,080
            """,
            itemPrices = listOf(160, 920),
        )
        assertEquals(setOf(TotalCheck.itemSum), result.passedChecks)
    }

    @Test
    fun discount_negativeAmounts_itemSumAndExternalTax_high() {
        val result = assertTotal(
            770,
            Confidence.high,
            """
            お弁当        ¥500
            値引          -100
            お茶          ¥300
            割引          ▲100
            小計          ¥600
            外税8%         ¥48
            外税10%       ¥122
            合計          ¥770
            """,
            itemPrices = listOf(500, -100, 300, -100),
        )
        assertEquals(setOf(TotalCheck.subtotalPlusExternalTax, TotalCheck.itemSum), result.passedChecks)
    }

    @Test
    fun discount_secondTotalAfterDiscount_lastLabelUsed() {
        assertTotal(
            1300,
            Confidence.medium,
            """
            合計        ¥1,500
            クーポン値引  -200
            お買上計    ¥1,300
            """,
        )
    }

    @Test
    fun cashPayment_changeCheck_high() {
        val result = assertTotal(
            1280,
            Confidence.high,
            """
            ファミリーマート 新宿店
            2026年11月3日(火) 18:42
            お買上点数 3点
            合計        ¥1,280
            お預り      ¥2,000
            お釣り        ¥720
            """,
        )
        assertEquals(setOf(TotalCheck.change), result.passedChecks)
    }

    @Test
    fun cashPayment_tenderedAsGenkin_high() {
        assertTotal(1280, Confidence.high, "合計 ¥1,280\n現金 ¥2,000\nお釣 ¥720")
    }

    @Test
    fun cashPayment_mismatch_keepsLabelledTotal_low() {
        val result = assertTotal(
            1280,
            Confidence.low,
            """
            合計        ¥1,280
            お預り      ¥2,000
            お釣り        ¥820
            """,
        )
        assertTrue(result.passedChecks.isEmpty())
        assertTrue(result.needsReview)
    }

    @Test
    fun cashPayment_mismatchButOtherCheckPasses_high() {
        val result = assertTotal(
            1100,
            Confidence.high,
            """
            小計        ¥1,000
            外税          ¥100
            合計        ¥1,100
            お預り      ¥2,000
            お釣り        ¥800
            """,
        )
        assertEquals(setOf(TotalCheck.subtotalPlusExternalTax), result.passedChecks)
    }

    @Test
    fun multipleLabels_prefersVerifiedOne() {
        assertTotal(
            1100,
            Confidence.high,
            "合計 ¥1,100\nTOTAL ¥1,000\nお預り ¥1,100\nお釣り ¥0",
        )
    }

    @Test
    fun keywordOnly_medium() {
        val result = assertTotal(1280, Confidence.medium, "牛乳 ¥250\n合計 ¥1,280\nVISA ¥1,280")
        assertEquals(TotalSource.totalLabel, result.source)
        assertTrue(result.passedChecks.isEmpty())
    }

    // --- Fallbacks ---

    @Test
    fun subtotalFallback_low() {
        val result = assertTotal(1080, Confidence.low, "おにぎり ¥160\n弁当 ¥920\n小計 ¥1,080")
        assertEquals(TotalSource.subtotalFallback, result.source)
    }

    @Test
    fun subtotalFallback_nextLine_low() {
        assertTotal(1080, Confidence.low, "小計\n¥1,080")
    }

    @Test
    fun subtotal_notUsedWhenTotalExists() {
        val result = assertTotal(1100, Confidence.medium, "小計 ¥1,000\n合計 ¥1,100")
        assertEquals(TotalSource.totalLabel, result.source)
    }

    @Test
    fun changeFallback_low() {
        val result = assertTotal(1280, Confidence.low, "牛乳 ¥250\nお預り ¥2,000\nお釣り ¥720")
        assertEquals(TotalSource.changeFallback, result.source)
    }

    @Test
    fun nothingFound_low() {
        val result = assertTotal(null, Confidence.low, "ありがとうございました\n2026/11/03 18:42")
        assertNull(result.source)
    }
}
