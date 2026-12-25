package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.ProductColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test
    fun `groups by family and sorts from light to dark`() {
        val colors = listOf(
            ProductColor(id = "c1", nama = "Hitam", hex = "#000000"),
            ProductColor(id = "c2", nama = "Putih", hex = "#FFFFFF"),
            ProductColor(id = "c3", nama = "Abu", hex = "#808080"),
            ProductColor(id = "c4", nama = "Biru Tua", hex = "#1E3A8A"),
            ProductColor(id = "c5", nama = "Biru Muda", hex = "#93C5FD")
        )

        val grouped = ColorFamily.groupAndSortLightToDark(colors).toMap()

        assertEquals(listOf("Putih", "Abu", "Hitam"), grouped[ColorFamily.NETRAL]?.map { it.nama })
        assertEquals(listOf("Biru Muda", "Biru Tua"), grouped[ColorFamily.BIRU]?.map { it.nama })
    }

    @Test
    fun `isSameColor matches by id or name and hex fallback`() {
        val a = ProductColor(id = "1", nama = "Hitam", hex = "#000000")
        val b = ProductColor(id = "1", nama = "Hitam Pekat", hex = "#111111")
        val c = ProductColor(id = "2", nama = "Hitam", hex = "#000000")
        val d = ProductColor(id = "", nama = "Putih", hex = "#FFFFFF")
        val e = ProductColor(id = "", nama = "putih", hex = "#ffffff")

        assertTrue(ColorFamily.isSameColor(a, b))
        assertFalse(ColorFamily.isSameColor(a, c))
        assertTrue(ColorFamily.isSameColor(d, e))
        assertFalse(ColorFamily.isSameColor(a, null))
    }

    @Test
    fun `filterByQuery matches Indonesian and English names when English enabled`() {
        val colors = listOf(
            ProductColor(id = "1", nama = "Hitam Pekat", hex = "#111111"),
            ProductColor(id = "2", nama = "Putih Bersih", hex = "#FAFAFA"),
            ProductColor(id = "3", nama = "Merah Marun", hex = "#7F1D1D")
        )

        assertEquals(listOf("1"), ColorFamily.filterByQuery(colors, "black", isEnglish = true).map { it.id })
        assertEquals(listOf("1"), ColorFamily.filterByQuery(colors, "hitam", isEnglish = false).map { it.id })
        assertTrue(ColorFamily.filterByQuery(colors, "black", isEnglish = false).isEmpty())
        assertEquals(3, ColorFamily.filterByQuery(colors, "  ", isEnglish = true).size)
    }

    @Test
    fun `lightnessOf handles invalid hex with fallback`() {
        assertEquals(0.0, ColorFamily.lightnessOf("#000000"), 0.001)
        assertEquals(1.0, ColorFamily.lightnessOf("#FFFFFF"), 0.001)
        assertEquals(0.5, ColorFamily.lightnessOf("invalid"), 0.001)
    }
}
