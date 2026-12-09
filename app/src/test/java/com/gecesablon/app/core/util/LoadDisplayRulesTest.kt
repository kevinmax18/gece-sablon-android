package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pengujian unit untuk [LoadDisplayRules]:
 * membedakan data lama + banner, error penuh, dan angka nol sungguhan dari server.
 */
class LoadDisplayRulesTest {

    @Test
    fun `gagal saat sudah ada data menampilkan data lama dan banner`() {
        val mode = LoadDisplayRules.resolveDisplayMode(
            isLoading = false,
            hasData = true,
            errorMessage = "Server tidak dapat dihubungi."
        )
        assertEquals(LoadDisplayMode.CONTENT_WITH_BANNER, mode)
    }

    @Test
    fun `gagal saat belum ada data menampilkan error penuh`() {
        val mode = LoadDisplayRules.resolveDisplayMode(
            isLoading = false,
            hasData = false,
            errorMessage = "Server tidak dapat dihubungi."
        )
        assertEquals(LoadDisplayMode.FULL_ERROR, mode)
    }

    @Test
    fun `sukses dengan angka nol sungguhan dari server menampilkan konten normal`() {
        val mode = LoadDisplayRules.resolveDisplayMode(
            isLoading = false,
            hasData = true,
            errorMessage = null
        )
        assertEquals(LoadDisplayMode.CONTENT_ONLY, mode)
    }

    @Test
    fun `loading awal tanpa data menampilkan loading penuh`() {
        val mode = LoadDisplayRules.resolveDisplayMode(
            isLoading = true,
            hasData = false,
            errorMessage = null
        )
        assertEquals(LoadDisplayMode.LOADING_FULL, mode)
    }
}
