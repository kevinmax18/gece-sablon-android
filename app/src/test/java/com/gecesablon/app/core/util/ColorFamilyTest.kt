package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ColorFamilyTest {

    @Test
    fun `classifies primary and neutral colors accurately`() {
        assertEquals(ColorFamily.MERAH, ColorFamily.of("#DC2626"))
        assertEquals(ColorFamily.BIRU, ColorFamily.of("#2563EB"))
        assertEquals(ColorFamily.HIJAU, ColorFamily.of("#16A34A"))
        assertEquals(ColorFamily.NETRAL, ColorFamily.of("#000000"))
        assertEquals(ColorFamily.NETRAL, ColorFamily.of("#FFFFFF"))
        assertEquals(ColorFamily.NETRAL, ColorFamily.of("#6B7280"))
    }

    @Test
    fun `classifies pink, orange, yellow, purple, brown`() {
        assertEquals(ColorFamily.PINK, ColorFamily.of("#F472B6"))
        assertEquals(ColorFamily.ORANYE, ColorFamily.of("#F97316"))
        assertEquals(ColorFamily.KUNING, ColorFamily.of("#EAB308"))
        assertEquals(ColorFamily.UNGU, ColorFamily.of("#9333EA"))
        assertEquals(ColorFamily.COKELAT, ColorFamily.of("#78350F"))
    }
}
