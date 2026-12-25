package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrintSizeDtoSerializationTest {

    // Sama dengan konfigurasi ApiClient.json (encodeDefaults = false secara bawaan).
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = false
    }

    @Test
    fun printSizeRequestDto_alwaysSerializesAktifTrue() {
        val request = PrintSizeRequestDto(
            nama = "Sedang (A4)",
            keterangan = "Maks 21 x 30 cm",
            aktif = true
        )
        val encoded = json.encodeToString(request)
        assertTrue("Expected aktif:true in JSON body, got: $encoded", encoded.contains("\"aktif\":true"))
    }

    @Test
    fun printSizeRequestDto_alwaysSerializesAktifFalse() {
        val request = PrintSizeRequestDto(
            nama = "Sedang (A4)",
            keterangan = "Maks 21 x 30 cm",
            aktif = false
        )
        val encoded = json.encodeToString(request)
        assertTrue("Expected aktif:false in JSON body, got: $encoded", encoded.contains("\"aktif\":false"))
    }

    @Test
    fun printSizeDto_decodesAktifBooleanAndInteger() {
        val activeFromBool = json.decodeFromString<PrintSizeDto>(
            """{"id":1,"nama":"A4","keterangan":null,"urutan":1,"aktif":true}"""
        )
        val inactiveFromBool = json.decodeFromString<PrintSizeDto>(
            """{"id":2,"nama":"A5","keterangan":null,"urutan":2,"aktif":false}"""
        )
        val activeFromInt = json.decodeFromString<PrintSizeDto>(
            """{"id":3,"nama":"A3","keterangan":null,"urutan":3,"aktif":1}"""
        )
        val inactiveFromInt = json.decodeFromString<PrintSizeDto>(
            """{"id":4,"nama":"Mini","keterangan":null,"urutan":4,"aktif":0}"""
        )

        assertTrue(activeFromBool.aktif)
        assertFalse(inactiveFromBool.aktif)
        assertTrue(activeFromInt.aktif)
        assertFalse(inactiveFromInt.aktif)
    }
}
