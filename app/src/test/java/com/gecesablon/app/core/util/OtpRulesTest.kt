package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit murni untuk [OtpRules].
 */
class OtpRulesTest {

    @Test
    fun `kode OTP 6 digit angka valid`() {
        assertTrue(OtpRules.isValid("000000"))
        assertTrue(OtpRules.isValid("123456"))
        assertTrue(OtpRules.isValid("987654"))
        assertNull(OtpRules.validate("123456"))
    }

    @Test
    fun `kode OTP kosong atau blank mengembalikan error wajib diisi`() {
        assertFalse(OtpRules.isValid(""))
        assertFalse(OtpRules.isValid("      "))
        assertEquals("Kode OTP wajib diisi.", OtpRules.validate(""))
        assertEquals("Kode OTP wajib diisi.", OtpRules.validate("   "))
    }

    @Test
    fun `kode OTP mengandung non-angka atau spasi mengembalikan error hanya angka`() {
        assertFalse(OtpRules.isValid("123a56"))
        assertFalse(OtpRules.isValid("123 56"))
        assertFalse(OtpRules.isValid("123-56"))
        assertFalse(OtpRules.isValid("\u0661\u0662\u0663\u0664\u0665\u0666")) // digit non-ASCII
        assertEquals("Kode OTP hanya boleh berisi angka.", OtpRules.validate("12a456"))
        assertEquals("Kode OTP hanya boleh berisi angka.", OtpRules.validate("123 45"))
    }

    @Test
    fun `kode OTP kurang atau lebih dari 6 digit mengembalikan error panjang`() {
        assertFalse(OtpRules.isValid("12345"))
        assertFalse(OtpRules.isValid("1234567"))
        assertEquals("Kode OTP harus tepat 6 digit.", OtpRules.validate("12345"))
        assertEquals("Kode OTP harus tepat 6 digit.", OtpRules.validate("1234567"))
    }

    @Test
    fun `sanitize menyaring karakter non-angka dan membatasi 6 digit`() {
        assertEquals("123456", OtpRules.sanitize("12-34 56"))
        assertEquals("123456", OtpRules.sanitize("123456789"))
        assertEquals("123", OtpRules.sanitize("ab1c2d3"))
        assertEquals("", OtpRules.sanitize("abcdef"))
    }
}
