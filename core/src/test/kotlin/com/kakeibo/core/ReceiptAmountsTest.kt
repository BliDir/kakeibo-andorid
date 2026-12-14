package com.kakeibo.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReceiptAmountsTest {

    @Test
    fun lastAmount_ignoresNoise() {
        assertEquals(500, ReceiptAmounts.lastAmount("10:00 8% 3点 ¥500"))
        assertNull(ReceiptAmounts.lastAmount("18:42 10%"))
    }

    @Test
    fun lastAmount_negativeMarkers() {
        assertEquals(-100, ReceiptAmounts.lastAmount("値引 -100"))
        assertEquals(-100, ReceiptAmounts.lastAmount("割引 ▲100"))
    }

    @Test
    fun maskNoise_keepsUnitsButSeparatesDigits() {
        assertEquals("合計 ¥1,100  |% ", ReceiptAmounts.maskNoise("合計 ¥1,100 10%"))
        assertEquals(" |% 対象", ReceiptAmounts.maskNoise("8%対象"))
    }
}
