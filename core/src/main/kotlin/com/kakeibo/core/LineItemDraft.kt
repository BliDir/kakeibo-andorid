package com.kakeibo.core

import kotlinx.serialization.Serializable

@Serializable
data class LineItemDraft(
    val name: String,
    val nameEn: String? = null,
    val priceYen: Int,
    val isReducedRate: Boolean = false,
)
