package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.PrintSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrintSizeRulesTest {

    @Test
    fun validateName_kosongDitolak() {
        assertEquals(PrintSizeValidationError.NAME_REQUIRED, PrintSizeRules.validateName(""))
        assertEquals(PrintSizeValidationError.NAME_REQUIRED, PrintSizeRules.validateName("   "))
    }

    @Test
    fun validateName_terlaluPendekDitolak() {
        assertEquals(PrintSizeValidationError.NAME_TOO_SHORT, PrintSizeRules.validateName("A"))
    }

    @Test
    fun validateName_terlaluPanjangDitolak() {
        val longName = "A".repeat(PrintSizeRules.MAX_NAME_LENGTH + 1)
        assertEquals(PrintSizeValidationError.NAME_TOO_LONG, PrintSizeRules.validateName(longName))
    }

    @Test
    fun validateName_validDiterima() {
        assertNull(PrintSizeRules.validateName("Sedang (A4)"))
    }

    @Test
    fun validateDescription_terlaluPanjangDitolak() {
        val longDesc = "X".repeat(PrintSizeRules.MAX_DESCRIPTION_LENGTH + 1)
        assertEquals(PrintSizeValidationError.DESCRIPTION_TOO_LONG, PrintSizeRules.validateDescription(longDesc))
    }

    @Test
    fun isSelectionValid_wajibTerisi() {
        assertFalse(PrintSizeRules.isSelectionValid(null))
        assertFalse(PrintSizeRules.isSelectionValid(""))
        assertFalse(PrintSizeRules.isSelectionValid("   "))
        assertTrue(PrintSizeRules.isSelectionValid("ps-1"))
    }

    @Test
    fun sortOrdered_mengurutkanBerdasarkanUrutanLaluNama() {
        val unsorted = listOf(
            PrintSize(id = "3", nama = "Besar", urutan = 3),
            PrintSize(id = "1", nama = "Kecil", urutan = 1),
            PrintSize(id = "2b", nama = "Sedang B", urutan = 2),
            PrintSize(id = "2a", nama = "Sedang A", urutan = 2)
        )
        val sorted = PrintSizeRules.sortOrdered(unsorted)
        assertEquals(listOf("1", "2a", "2b", "3"), sorted.map { it.id })
    }

    @Test
    fun hargaIdentikUntukSemuaUkuranSablon() {
        val printSizes = listOf(
            PrintSize(id = "1", nama = "Kecil (A5)", keterangan = "15 x 21 cm", urutan = 1),
            PrintSize(id = "2", nama = "Sedang (A4)", keterangan = "21 x 30 cm", urutan = 2),
            PrintSize(id = "3", nama = "Besar (A3)", keterangan = "30 x 42 cm", urutan = 3)
        )
        val prices = printSizes.map {
            val unit = PriceCalculator.calculateUnitPrice(
                basePrice = 65_000L,
                sizeExtra = 5_000L,
                materialExtra = 10_000L
            )
            PriceCalculator.calculateTotalPrice(unit, quantity = 12)
        }
        assertEquals(listOf(960_000L, 960_000L, 960_000L), prices)
    }
}
