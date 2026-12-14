package com.kakeibo.scan

import com.kakeibo.core.Money

data class ScanResult(val amount: Money, val isValid: Boolean)
