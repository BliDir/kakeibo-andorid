package com.kakeibo.core

import java.text.DecimalFormat

object Yen {
    private val formatter = DecimalFormat("#,##0")

    fun format(amount: Int): String {
        val sign = if (amount < 0) "-" else ""
        return "$sign\u00A5${formatter.format(Math.abs(amount.toLong()))}"
    }
}
