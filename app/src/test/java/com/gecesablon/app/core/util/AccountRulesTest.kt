package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit untuk [AccountRules].
 * Menguji:
 * - Validasi email valid dan tidak valid
 * - Keunikan email (case-insensitive: ADMIN@gece.test vs admin@gece.test)
 * - Validasi panjang nama
 * - Validasi password: minimal 8 karakter, wajib ada huruf dan angka
 * - Larangan penonaktifan akun OWNER
 * - Role akun admin baru selalu ADMIN
 */
class AccountRulesTest {

    @Test
    fun `format email valid diterima`() {
        assertNull(AccountRules.validasiFormatEmail("admin2@gece.test"))
        assertNull(AccountRules.validasiFormatEmail("staff.sablon+01@workshop.co.id"))
    }

    @Test
    fun `format email kosong atau salah format menghasilkan error`() {
        assertEquals("Email wajib diisi.", AccountRules.validasiFormatEmail(""))
        assertEquals("Email wajib diisi.", AccountRules.validasiFormatEmail("   "))
        assertEquals("Format email tidak valid.", AccountRules.validasiFormatEmail("admin@gece"))
        assertEquals("Format email tidak valid.", AccountRules.validasiFormatEmail("admingece.test"))
        assertEquals("Format email tidak valid.", AccountRules.validasiFormatEmail("@gece.test"))
    }

    @Test
    fun `keunikan email case-insensitive mendeteksi duplikat terhadap semua akun`() {
        val existing = listOf("pelanggan@gece.test", "admin@gece.test", "owner@gece.test")

        val resultExact = AccountRules.validasiKeunikanEmail("admin@gece.test", existing)
        assertEquals("Email sudah digunakan oleh akun lain.", resultExact)

        val resultUpperCase = AccountRules.validasiKeunikanEmail("ADMIN@GECE.TEST", existing)
        assertEquals("Email sudah digunakan oleh akun lain.", resultUpperCase)

        val resultMixedCaseOwner = AccountRules.validasiKeunikanEmail("Owner@Gece.Test", existing)
        assertEquals("Email sudah digunakan oleh akun lain.", resultMixedCaseOwner)

        val resultUnique = AccountRules.validasiKeunikanEmail("admin2@gece.test", existing)
        assertNull(resultUnique)
    }

    @Test
    fun `validasi nama minimal 3 karakter dan maksimal 60 karakter`() {
        assertEquals("Nama lengkap wajib diisi.", AccountRules.validasiNama(""))
        assertEquals("Nama minimal 3 karakter.", AccountRules.validasiNama("AB"))
        assertNull(AccountRules.validasiNama("Budi Sablon"))

        val namaTerlaluPanjang = "A".repeat(61)
        assertEquals("Nama maksimal 60 karakter.", AccountRules.validasiNama(namaTerlaluPanjang))
    }

    @Test
    fun `password awal dan atur ulang mematuhi aturan kata sandi baru`() {
        assertEquals("Kata sandi wajib diisi.", AccountRules.validasiPassword(""))
        assertEquals("Kata sandi minimal 8 karakter.", AccountRules.validasiPassword("Abc1!"))
        assertEquals("Kata sandi maksimal 72 karakter.", AccountRules.validasiPassword("Ab1!" + "x".repeat(69)))
        assertEquals("Kata sandi harus mengandung huruf kecil.", AccountRules.validasiPassword("ADMIN123!"))
        assertEquals("Kata sandi harus mengandung huruf besar.", AccountRules.validasiPassword("admin123!"))
        assertEquals("Kata sandi harus mengandung angka.", AccountRules.validasiPassword("AdminAbc!"))
        assertEquals("Kata sandi harus mengandung simbol.", AccountRules.validasiPassword("Admin123"))
        assertEquals(
            "Kata sandi tidak boleh sama dengan email.",
            AccountRules.validasiPassword("Admin1!@gece.test", email = "admin1!@gece.test")
        )
        assertNull(AccountRules.validasiPassword("Admin123!", email = "admin@gece.test"))
        assertNull(AccountRules.validasiPassword("RahasiaWorkshop99#", email = "owner@gece.test"))
    }

    @Test
    fun `akun owner dilarang untuk dinonaktifkan`() {
        assertFalse(AccountRules.bolehDinonaktifkan(Role.OWNER))
        assertTrue(AccountRules.bolehDinonaktifkan(Role.ADMIN))
        assertTrue(AccountRules.bolehDinonaktifkan(Role.CUSTOMER))
    }

    @Test
    fun `validasi nomor HP mematuhi aturan PhoneRules`() {
        assertEquals("Nomor HP wajib diisi.", AccountRules.validasiPhone(""))
        assertEquals("Nomor HP harus diawali 08, +62, atau 62.", AccountRules.validasiPhone("18123456789"))
        assertEquals("Nomor HP harus diawali 08, +62, atau 62.", AccountRules.validasiPhone("02112345678"))
        assertEquals("Nomor HP terlalu pendek (minimal 10 digit).", AccountRules.validasiPhone("081234567"))
        assertEquals("Nomor HP terlalu panjang (maksimal 14 digit).", AccountRules.validasiPhone("081234567890123"))
        assertNull(AccountRules.validasiPhone("081200000001"))
        assertNull(AccountRules.validasiPhone("+62 812-0000-0001"))
    }

    @Test
    fun `validasi keunikan nomor HP mendeteksi duplikat terhadap semua akun`() {
        val existing = listOf("081200000001", "081200000002", "081200000003")

        assertEquals(
            "Nomor HP sudah digunakan oleh akun lain.",
            AccountRules.validasiKeunikanPhone("081200000001", existing)
        )
        assertEquals(
            "Nomor HP sudah digunakan oleh akun lain.",
            AccountRules.validasiKeunikanPhone("+62 812-0000-0002", existing)
        )
        assertNull(AccountRules.validasiKeunikanPhone("081299998888", existing))
    }

    @Test
    fun `role admin baru selalu bernilai ADMIN`() {
        assertEquals(Role.ADMIN, AccountRules.resolveRoleUntukAdminBaru())
    }
}
