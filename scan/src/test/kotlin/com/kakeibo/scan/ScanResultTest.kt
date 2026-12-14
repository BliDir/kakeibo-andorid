package com.kakeibo.scan

import com.kakeibo.core.Money
import kotlin.test.Test
import kotlin.test.assertEquals

class ScanResultTest {

    @Test
    fun scanResult_holdsAmountAndValidity() {
        val result = ScanResult(Money(1000, "JPY"), true)
        assertEquals(Money(1000, "JPY"), result.amount)
        assertEquals(true, result.isValid)
    }
}
