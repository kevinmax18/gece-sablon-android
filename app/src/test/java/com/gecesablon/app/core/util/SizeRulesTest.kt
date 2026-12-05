package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SizeRulesTest {

    @Test
    fun `valid labels are accepted case-insensitively`() {
        listOf("s", "M", "xl", "2XL", "XXL", "3xl", "XXXL", "4XL", "5XL").forEach {
            assertTrue("Expected $it to be valid", SizeRules.isValidLabel(it))
        }
        assertFalse(SizeRules.isValidLabel("XS"))
        assertFalse(SizeRules.isValidLabel("6XL"))
        assertFalse(SizeRules.isValidLabel(""))
    }

    @Test
    fun `sortOrder matches S lt M lt L lt XL lt 2XL eq XXL lt 3XL eq XXXL lt 4XL lt 5XL`() {
        assertTrue(SizeRules.sortOrder("S") < SizeRules.sortOrder("M"))
        assertTrue(SizeRules.sortOrder("M") < SizeRules.sortOrder("L"))
        assertTrue(SizeRules.sortOrder("L") < SizeRules.sortOrder("XL"))
        assertTrue(SizeRules.sortOrder("XL") < SizeRules.sortOrder("2XL"))
        assertEquals(SizeRules.sortOrder("2XL"), SizeRules.sortOrder("XXL"))
        assertTrue(SizeRules.sortOrder("2XL") < SizeRules.sortOrder("3XL"))
        assertEquals(SizeRules.sortOrder("3XL"), SizeRules.sortOrder("XXXL"))
        assertTrue(SizeRules.sortOrder("3XL") < SizeRules.sortOrder("4XL"))
        assertTrue(SizeRules.sortOrder("4XL") < SizeRules.sortOrder("5XL"))
    }

    @Test
    fun `measurement bounds are 10 to 200 cm`() {
        assertFalse(SizeRules.isValidMeasurement(9))
        assertTrue(SizeRules.isValidMeasurement(10))
        assertTrue(SizeRules.isValidMeasurement(200))
        assertFalse(SizeRules.isValidMeasurement(201))
        assertTrue(SizeRules.isValidOptionalMeasurement(null))
        assertFalse(SizeRules.isValidOptionalMeasurement(5))
    }

    @Test
    fun `activeColumns excludes empty optional columns`() {
        val cols = SizeRules.activeColumns(
            hasLenganPendek = true,
            hasLenganPanjang = false,
            hasLebarBawah = true
        )
        assertEquals(
            listOf(
                SizeRules.MeasurementColumn.LEBAR_BADAN,
                SizeRules.MeasurementColumn.PANJANG_BADAN,
                SizeRules.MeasurementColumn.LENGAN_PENDEK,
                SizeRules.MeasurementColumn.LEBAR_BAWAH
            ),
            cols
        )
    }
}
