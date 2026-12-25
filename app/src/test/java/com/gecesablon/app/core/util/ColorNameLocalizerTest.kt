package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ColorNameLocalizerTest {

    @Test
    fun indonesianMode_returnsOriginalUnchanged() {
        assertEquals("Hitam Pekat", ColorNameLocalizer.localize("Hitam Pekat", isEnglish = false))
        assertEquals("Merah Muda Lembut", ColorNameLocalizer.localize("Merah Muda Lembut", isEnglish = false))
        assertEquals("Biru Dongker", ColorNameLocalizer.localize("Biru Dongker", Locale("id", "ID")))
    }

    @Test
    fun englishMode_reordersComplexNames() {
        assertEquals("Soft Pink", ColorNameLocalizer.localize("Merah Muda Lembut", isEnglish = true))
        assertEquals("Light Moss Green", ColorNameLocalizer.localize("Hijau Lumut Muda", isEnglish = true))
        assertEquals("Dark Gray", ColorNameLocalizer.localize("Abu-abu Tua", isEnglish = true))
        assertEquals("Off-White", ColorNameLocalizer.localize("Putih Tulang", isEnglish = true))
        assertEquals("Red White", ColorNameLocalizer.localize("Merah Putih", isEnglish = true))
    }

    @Test
    fun englishMode_translatesKnownSingleAndMultiWordColors() {
        assertEquals("Black", ColorNameLocalizer.localize("Hitam", isEnglish = true))
        assertEquals("White", ColorNameLocalizer.localize("Putih", isEnglish = true))
        assertEquals("Deep Black", ColorNameLocalizer.localize("Hitam Pekat", isEnglish = true))
        assertEquals("Light Blue", ColorNameLocalizer.localize("Biru Muda", isEnglish = true))
        assertEquals("Dark Green", ColorNameLocalizer.localize("Hijau Tua", isEnglish = true))
        assertEquals("Pink", ColorNameLocalizer.localize("Merah Muda", isEnglish = true))
        assertEquals("Gray", ColorNameLocalizer.localize("Abu-abu", isEnglish = true))
        assertEquals("Dark Brown", ColorNameLocalizer.localize("Cokelat Tua", isEnglish = true))
        assertEquals("Purple", ColorNameLocalizer.localize("Ungu", isEnglish = true))
        assertEquals("Orange", ColorNameLocalizer.localize("Oranye", isEnglish = true))
        assertEquals("Yellow", ColorNameLocalizer.localize("Kuning", Locale.ENGLISH))
    }

    @Test
    fun englishMode_keepsUnknownWordsUnchanged() {
        assertEquals("Burgundy", ColorNameLocalizer.localize("Burgundy", isEnglish = true))
        assertEquals("Sage Green", ColorNameLocalizer.localize("Sage Hijau", isEnglish = true))
        assertEquals("Terracotta", ColorNameLocalizer.localize("Terracotta", isEnglish = true))
        assertEquals("", ColorNameLocalizer.localize("", isEnglish = true))
    }

    @Test
    fun englishMode_preservesLetterCase() {
        assertEquals("black", ColorNameLocalizer.localize("hitam", isEnglish = true))
        assertEquals("BLACK", ColorNameLocalizer.localize("HITAM", isEnglish = true))
        assertEquals("DARK BLUE", ColorNameLocalizer.localize("BIRU TUA", isEnglish = true))
        assertEquals("Bright Red", ColorNameLocalizer.localize("Merah Terang", isEnglish = true))
        assertEquals("dark green", ColorNameLocalizer.localize("hijau tua", isEnglish = true))
    }
}
