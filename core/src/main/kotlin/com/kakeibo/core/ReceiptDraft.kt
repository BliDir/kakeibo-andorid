package com.kakeibo.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReceiptDraft(
    val store: String? = null,
    val storeEn: String? = null,
    val dayKey: String? = null,
    val time: String? = null,
    val totalYen: Int? = null,
    val tax10Yen: Int? = null,
    val tax8Yen: Int? = null,
    val payment: PaymentMethod? = null,
    val category: Category? = null,
    val invoiceNumber: String? = null,
    val items: List<LineItemDraft> = emptyList(),
    val fieldConfidence: Map<ReceiptField, Confidence> = emptyMap(),
)
