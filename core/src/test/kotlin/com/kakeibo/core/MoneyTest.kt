package com.kakeibo.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MoneyTest {

    @Test
    fun plus_sameCurrency_sumsAmounts() {
        assertEquals(Money(100, "JPY"), Money(40, "JPY") + Money(60, "JPY"))
    }

    @Test
    fun plus_differentCurrency_throws() {
        assertFailsWith<IllegalArgumentException> {
            Money(40, "JPY") + Money(60, "USD")
        }
    }
}
