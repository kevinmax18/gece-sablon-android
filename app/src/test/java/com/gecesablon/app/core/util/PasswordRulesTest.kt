package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit untuk fungsi validasi [PasswordRules] sesuai aturan baru:
 * - Panjang 8–72 karakter
 * - Mengandung huruf kecil, huruf besar, angka, dan simbol
 * - Tidak boleh sama dengan email akun maupun kata sandi lama
 * - Konfirmasi harus cocok
 */
class PasswordRulesTest {

    @Test
    fun `kata sandi lama kosong menghasilkan error`() {
        val result = PasswordRules.validasiBaru("", "Password123!", "Password123!")
        assertFalse(result.isValid)
        assertEquals("Kata sandi lama wajib diisi.", result.oldPasswordError)
        assertNull(result.newPasswordError)
        assertNull(result.confirmPasswordError)
    }

    @Test
    fun `kata sandi baru terlalu pendek menghasilkan error`() {
        val result = PasswordRules.validasiBaru("Lama1234!", "Pass1!", "Pass1!")
        assertFalse(result.isValid)
        assertEquals("Kata sandi baru minimal 8 karakter.", result.newPasswordError)
    }

    @Test
    fun `kata sandi baru melebihi 72 karakter menghasilkan error`() {
        val tooLong = "Ab1!" + "x".repeat(69)
        val result = PasswordRules.validasiBaru("Lama1234!", tooLong, tooLong)
        assertFalse(result.isValid)
        assertEquals("Kata sandi baru maksimal 72 karakter.", result.newPasswordError)
    }

    @Test
    fun `kata sandi baru tanpa huruf kecil menghasilkan error`() {
        val result = PasswordRules.validasiBaru("Lama1234!", "PASSWORD123!", "PASSWORD123!")
        assertFalse(result.isValid)
        assertEquals("Kata sandi baru harus mengandung huruf kecil.", result.newPasswordError)
    }

    @Test
    fun `kata sandi baru tanpa huruf besar menghasilkan error`() {
        val result = PasswordRules.validasiBaru("Lama1234!", "password123!", "password123!")
        assertFalse(result.isValid)
        assertEquals("Kata sandi baru harus mengandung huruf besar.", result.newPasswordError)
    }

    @Test
    fun `kata sandi baru tanpa angka menghasilkan error`() {
        val result = PasswordRules.validasiBaru("Lama1234!", "PasswordBaru!", "PasswordBaru!")
        assertFalse(result.isValid)
        assertEquals("Kata sandi baru harus mengandung angka.", result.newPasswordError)
    }

    @Test
    fun `kata sandi baru tanpa simbol menghasilkan error`() {
        val result = PasswordRules.validasiBaru("Lama1234!", "Password123", "Password123")
        assertFalse(result.isValid)
        assertEquals("Kata sandi baru harus mengandung simbol.", result.newPasswordError)
    }

    @Test
    fun `kata sandi baru sama dengan email menghasilkan error`() {
        val result = PasswordRules.validasiBaru(
            lama = "Lama1234!",
            baru = "User1!@example.com",
            konfirmasi = "User1!@example.com",
            email = "user1!@example.com"
        )
        assertFalse(result.isValid)
        assertEquals("Kata sandi baru tidak boleh sama dengan email.", result.newPasswordError)
    }

    @Test
    fun `kata sandi baru sama dengan lama menghasilkan error`() {
        val result = PasswordRules.validasiBaru("Password123!", "Password123!", "Password123!")
        assertFalse(result.isValid)
        assertEquals("Kata sandi baru tidak boleh sama dengan kata sandi lama.", result.newPasswordError)
    }

    @Test
    fun `konfirmasi kata sandi beda menghasilkan error`() {
        val result = PasswordRules.validasiBaru("Lama1234!", "Baru1234!", "Beda1234!")
        assertFalse(result.isValid)
        assertEquals("Konfirmasi kata sandi tidak cocok.", result.confirmPasswordError)
    }

    @Test
    fun `semua input valid mengembalikan isValid true`() {
        val result = PasswordRules.validasiBaru("Lama1234!", "Baru1234!", "Baru1234!", email = "budi@example.com")
        assertTrue(result.isValid)
        assertNull(result.oldPasswordError)
        assertNull(result.newPasswordError)
        assertNull(result.confirmPasswordError)
    }

    @Test
    fun `evaluateCriteria mengevaluasi setiap kriteria secara akurat`() {
        val partial = PasswordRules.evaluateCriteria("abc", email = "budi@example.com", oldPassword = "Old1!pass")
        assertFalse(partial.lengthValid)
        assertTrue(partial.hasLowercase)
        assertFalse(partial.hasUppercase)
        assertFalse(partial.hasDigit)
        assertFalse(partial.hasSymbol)
        assertTrue(partial.notSameAsEmail)
        assertFalse(partial.allRequiredMet)

        val full = PasswordRules.evaluateCriteria("Baru1234!", email = "budi@example.com", oldPassword = "Old1!pass")
        assertTrue(full.allRequiredMet)
    }
}
