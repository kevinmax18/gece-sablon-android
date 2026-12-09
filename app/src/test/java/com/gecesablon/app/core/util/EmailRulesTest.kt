package com.gecesablon.app.core.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit murni untuk [EmailRules].
 */
class EmailRulesTest {

    @Test
    fun `format email valid mengembalikan true`() {
        assertTrue(EmailRules.isValidFormat("budi@example.com"))
        assertTrue(EmailRules.isValidFormat("  budi.santoso@gece.co.id  "))
    }

    @Test
    fun `format email tidak valid mengembalikan false`() {
        assertFalse(EmailRules.isValidFormat(""))
        assertFalse(EmailRules.isValidFormat("081234567890"))
        assertFalse(EmailRules.isValidFormat("budi@"))
        assertFalse(EmailRules.isValidFormat("@example.com"))
        assertFalse(EmailRules.isValidFormat("budi@example"))
        assertFalse(EmailRules.isValidFormat("budi@.com"))
        assertFalse(EmailRules.isValidFormat("budi santoso@example.com"))
    }
}
