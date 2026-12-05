package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryColorRulesTest {

    @Test
    fun `normalizeHex normalizes valid hex and rejects invalid`() {
        assertEquals("#FF00AA", CategoryColorRules.normalizeHex("ff00aa"))
        assertEquals("#112233", CategoryColorRules.normalizeHex(" #112233 "))
        assertNull(CategoryColorRules.normalizeHex("#FFF"))
        assertNull(CategoryColorRules.normalizeHex("#GGGGGG"))
    }

    @Test
    fun `isValidName enforces 2 to 40 chars`() {
        assertFalse(CategoryColorRules.isValidName("A"))
        assertTrue(CategoryColorRules.isValidName("Ab"))
        assertTrue(CategoryColorRules.isValidName("A".repeat(40)))
        assertFalse(CategoryColorRules.isValidName("A".repeat(41)))
    }

    @Test
    fun `isUniqueName is case-insensitive`() {
        assertFalse(CategoryColorRules.isUniqueName("hitam", listOf("Hitam", "Putih")))
        assertTrue(CategoryColorRules.isUniqueName("Biru", listOf("Hitam", "Putih")))
    }
}
