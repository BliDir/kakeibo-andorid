package com.kakeibo.app.theme

import androidx.compose.ui.graphics.Color
import com.kakeibo.core.Category

data class CategoryColorPair(val lightArgb: Long, val darkArgb: Long)

val CategoryColors: Map<Category, CategoryColorPair> = mapOf(
    Category.groceries to CategoryColorPair(0xFF15803D, 0xFF4ADE80),
    Category.dining to CategoryColorPair(0xFFC2410C, 0xFFFB923C),
    Category.transport to CategoryColorPair(0xFF1D4ED8, 0xFF60A5FA),
    Category.household to CategoryColorPair(0xFF7C3AED, 0xFFA78BFA),
    Category.kids to CategoryColorPair(0xFFDB2777, 0xFFF472B6),
    Category.health to CategoryColorPair(0xFF0F766E, 0xFF5EEAD4),
    Category.shopping to CategoryColorPair(0xFFB45309, 0xFFFBBF24),
    Category.utilities to CategoryColorPair(0xFF0891B2, 0xFF22D3EE),
    Category.other to CategoryColorPair(0xFF4B5563, 0xFF9CA3AF),
)

val CategoryIcons: Map<Category, String> = mapOf(
    Category.groceries to "🍎",
    Category.dining to "🍽️",
    Category.transport to "🚇",
    Category.household to "🏠",
    Category.kids to "🧒",
    Category.health to "🏥",
    Category.shopping to "🛍️",
    Category.utilities to "⚡",
    Category.other to "❓",
)

fun categoryArgb(darkTheme: Boolean, category: Category): Long =
    CategoryColors[category]?.let { if (darkTheme) it.darkArgb else it.lightArgb }
        ?: 0xFF757575.toLong()

fun categoryColor(darkTheme: Boolean, category: Category): Color =
    Color(categoryArgb(darkTheme, category))
