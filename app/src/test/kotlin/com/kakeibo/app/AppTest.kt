package com.kakeibo.app

import com.kakeibo.core.Money
import kotlin.test.Test
import kotlin.test.assertEquals

class AppTest {

    @Test
    fun coreMoney_isAccessibleFromApp() {
        assertEquals(Money(5, "JPY"), Money(2, "JPY") + Money(3, "JPY"))
    }
}
