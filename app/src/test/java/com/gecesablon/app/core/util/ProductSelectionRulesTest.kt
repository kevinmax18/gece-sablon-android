package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ProductSelectionRulesTest {

    private val catColors = setOf("c1", "c2")
    private val catSizes = setOf("s1", "s2")

    @Test
    fun `valid selection passes`() {
        val result = ProductSelectionRules.validate(
            selectedColorIds = listOf("c1"),
            selectedSizeIds = listOf("s1", "s2"),
            categoryColorIds = catColors,
            categorySizeIds = catSizes
        )
        assertEquals(ProductSelectionRules.ValidationResult.Valid, result)
    }

    @Test
    fun `empty colors or sizes are rejected`() {
        assertEquals(
            ProductSelectionRules.ValidationResult.EmptyColors,
            ProductSelectionRules.validate(emptyList(), listOf("s1"), catColors, catSizes)
        )
        assertEquals(
            ProductSelectionRules.ValidationResult.EmptySizes,
            ProductSelectionRules.validate(listOf("c1"), emptyList(), catColors, catSizes)
        )
    }

    @Test
    fun `foreign color or size is rejected`() {
        assertEquals(
            ProductSelectionRules.ValidationResult.ColorNotInCategory,
            ProductSelectionRules.validate(listOf("c99"), listOf("s1"), catColors, catSizes)
        )
        assertEquals(
            ProductSelectionRules.ValidationResult.SizeNotInCategory,
            ProductSelectionRules.validate(listOf("c1"), listOf("s99"), catColors, catSizes)
        )
    }
}
