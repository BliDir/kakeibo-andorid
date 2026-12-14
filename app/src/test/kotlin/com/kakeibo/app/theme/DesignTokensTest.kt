package com.kakeibo.app.theme

import com.kakeibo.core.Category
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DesignTokensTest {

    @Test
    fun categoryColors_hasAllNineCategories() {
        assertEquals(9, CategoryColors.size)
        Category.values().forEach { category ->
            assertNotNull(CategoryColors[category], "Missing color for $category")
            assertNotNull(CategoryIcons[category], "Missing icon for $category")
        }
    }

    @Test
    fun categoryColors_areUniqueAndNonNull() {
        val lightArgbs = CategoryColors.values.map { it.lightArgb }.toSet()
        val darkArgbs = CategoryColors.values.map { it.darkArgb }.toSet()
        assertEquals(9, lightArgbs.size, "Light category colors must be unique")
        assertEquals(9, darkArgbs.size, "Dark category colors must be unique")
        CategoryColors.values.forEach { pair ->
            assertTrue(pair.lightArgb != 0L && pair.darkArgb != 0L)
        }
    }

    @Test
    fun categoryArgb_returnsConfiguredColors() {
        assertEquals(0xFF15803D, categoryArgb(darkTheme = false, Category.groceries))
        assertEquals(0xFF4ADE80, categoryArgb(darkTheme = true, Category.groceries))
    }
}
