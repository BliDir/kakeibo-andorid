package com.kakeibo.core

data class Money(val amount: Long, val currency: String) {

    operator fun plus(other: Money): Money {
        require(currency == other.currency) {
            "Currency mismatch: $currency vs ${other.currency}"
        }
        return Money(amount + other.amount, currency)
    }
}
