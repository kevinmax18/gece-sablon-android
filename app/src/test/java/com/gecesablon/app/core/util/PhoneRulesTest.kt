package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pengujian unit untuk [PhoneRules] (normalisasi +62/62 -> 0, wajib awalan 08, 10-14 digit).
 */
class PhoneRulesTest {

    @Test
    fun `nomor 0812 valid`() {
        assertNull(PhoneRules.validate("081234567890"))
        assertEquals("081234567890", PhoneRules.normalize("081234567890"))
    }

    @Test
    fun `nomor +62812 dan 62812 dinormalisasi ke 0812 dan valid`() {
        assertNull(PhoneRules.validate("+6281234567890"))
        assertEquals("081234567890", PhoneRules.normalize("+6281234567890"))

        assertNull(PhoneRules.validate("6281234567890"))
        assertEquals("081234567890", PhoneRules.normalize("6281234567890"))
    }

    @Test
    fun `nomor dengan spasi tanda hubung dan kurung dinormalisasi dan valid`() {
        assertNull(PhoneRules.validate("+62 812-3456-7890"))
        assertEquals("081234567890", PhoneRules.normalize("+62 812-3456-7890"))

        assertNull(PhoneRules.validate("(0812) 345-6789"))
        assertEquals("08123456789", PhoneRules.normalize("(0812) 345-6789"))
    }

    @Test
    fun `nomor berawalan 021 atau bukan 08 ditolak`() {
        assertEquals("Nomor HP harus diawali 08, +62, atau 62.", PhoneRules.validate("02112345678"))
        assertEquals("Nomor HP harus diawali 08, +62, atau 62.", PhoneRules.validate("18123456789"))
    }

    @Test
    fun `nomor mengandung huruf ditolak`() {
        assertEquals("Nomor HP hanya boleh berisi angka.", PhoneRules.validate("081abc45678"))
    }

    @Test
    fun `nomor terlalu pendek dan terlalu panjang ditolak`() {
        assertEquals("Nomor HP terlalu pendek (minimal 10 digit).", PhoneRules.validate("081234567"))
        assertEquals("Nomor HP terlalu panjang (maksimal 14 digit).", PhoneRules.validate("081234567890123"))
    }

    @Test
    fun `nomor kosong ditolak`() {
        assertEquals("Nomor HP wajib diisi.", PhoneRules.validate(""))
        assertEquals("Nomor HP wajib diisi.", PhoneRules.validate("   "))
    }
}
