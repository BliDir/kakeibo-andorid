package com.kakeibo.core

import kotlin.test.Test
import kotlin.test.assertEquals

class TextNormalizerTest {

    @Test
    fun nfkc_fullWidthDigits_toHalfWidth() {
        assertEquals("123", TextNormalizer.normalize("１２３"))
    }

    @Test
    fun nfkc_fullWidthLetters_toHalfWidth() {
        assertEquals("ABC abc", TextNormalizer.normalize("ＡＢＣ ａｂｃ"))
    }

    @Test
    fun nfkc_fullWidthSymbols_toHalfWidth() {
        assertEquals("()", TextNormalizer.normalize("（）"))
    }

    @Test
    fun currency_backslash_toYen() {
        assertEquals("¥1000", TextNormalizer.normalize("\\1000"))
    }

    @Test
    fun currency_fullwidthYen_toYen() {
        assertEquals("¥1000", TextNormalizer.normalize("￥1000"))
    }

    @Test
    fun japaneseInterCharacterSpace_removed() {
        assertEquals("合計", TextNormalizer.normalize("合 計"))
        assertEquals("お預り", TextNormalizer.normalize("お 預 り"))
    }

    @Test
    fun spacesInsideNumbers_removed() {
        assertEquals("1,000", TextNormalizer.normalize("1, 000"))
        assertEquals("1234", TextNormalizer.normalize("1 234"))
        assertEquals("1000", TextNormalizer.normalize("1 000"))
    }

    @Test
    fun digitOdigit_toZero() {
        assertEquals("100", TextNormalizer.normalize("1O0"))
        assertEquals("205", TextNormalizer.normalize("2o5"))
        assertEquals("10000", TextNormalizer.normalize("1O000"))
    }

    @Test
    fun letterO_notBetweenDigits_unchanged() {
        assertEquals("O123", TextNormalizer.normalize("O123"))
        assertEquals("123O", TextNormalizer.normalize("123O"))
        assertEquals("OPEN", TextNormalizer.normalize("OPEN"))
        assertEquals("coffee", TextNormalizer.normalize("coffee"))
    }

    @Test
    fun meaningfulSpaces_preserved() {
        assertEquals("SEVEN ELEVEN", TextNormalizer.normalize("SEVEN ELEVEN"))
        assertEquals("2026/12/14 10:30", TextNormalizer.normalize("2026/12/14 10:30"))
    }

    @Test
    fun lineOrderPreserved_blankLinesDropped_trimmed() {
        val input = "第一行\n\n  第三行  \n\n第五行"
        assertEquals("第一行\n第三行\n第五行", TextNormalizer.normalize(input))
    }

    @Test
    fun fullSampleJapaneseReceipt() {
        val input = """
            店名 ＳＥＶＥＮ ＥＬＥＶＥＮ
            2026/12/14 10:30
            合 計 ￥１， ０００
            お 預 り １O０００
            ありがとうございました
        """.trimIndent()
        val expected = """
            店名 SEVEN ELEVEN
            2026/12/14 10:30
            合計 ¥1,000
            お預り 10000
            ありがとうございました
        """.trimIndent()
        assertEquals(expected, TextNormalizer.normalize(input))
    }
}
