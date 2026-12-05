package com.gecesablon.app.data.remote.mapper

import com.gecesablon.app.core.network.ApiClient
import com.gecesablon.app.data.remote.dto.CategoryDto
import com.gecesablon.app.data.remote.dto.ProductDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryAndProductMapperTest {

    @Test
    fun `maps CategoryDto with numeric ids and nullable migrated measurements`() {
        val json = """
            {
              "id": 1,
              "nama": "Kaos Custom",
              "product_count": 5,
              "color_count": 1,
              "size_count": 2,
              "catatan_ukuran": "Toleransi ±1 cm",
              "colors": [
                { "id": 10, "nama": "Hitam", "hex": "#111111" }
              ],
              "sizes": [
                { "id": 20, "label": "M", "lebar_badan": null, "panjang_badan": null },
                { "id": 21, "label": "L", "lebar_badan": 52, "panjang_badan": 72, "lengan_pendek": 22 }
              ]
            }
        """.trimIndent()

        val dto = ApiClient.json.decodeFromString<CategoryDto>(json)
        val domain = dto.toDomain()

        assertEquals("1", domain.id)
        assertEquals("Kaos Custom", domain.nama)
        assertEquals(5, domain.productCount)
        assertEquals("Toleransi ±1 cm", domain.catatanUkuran)
        assertEquals(1, domain.colors.size)
        assertEquals("10", domain.colors[0].id)
        assertEquals(2, domain.sizes.size)
        assertNull(domain.sizes[0].lebarBadan)
        assertNull(domain.sizes[0].panjangBadan)
        assertEquals(52, domain.sizes[1].lebarBadan)
        assertEquals(22, domain.sizes[1].lenganPendek)
        assertNull(domain.sizes[1].lenganPanjang)
    }

    @Test
    fun `maps ProductDto with root catatan_ukuran and category-linked colors and sizes`() {
        val json = """
            {
              "id": 99,
              "name": "Kaos DTF",
              "category_id": 1,
              "catatan_ukuran": "Toleransi ±1 cm",
              "base_price": 65000,
              "is_active": true,
              "colors": [
                { "id": 10, "nama": "Putih", "hex": "#FFFFFF" }
              ],
              "sizes": [
                { "id": 20, "label": "M", "extra_price": 0, "lebar_badan": 49, "panjang_badan": 70, "lengan_pendek": null }
              ]
            }
        """.trimIndent()

        val dto = ApiClient.json.decodeFromString<ProductDto>(json)
        val domain = dto.toDomain()

        assertEquals("99", domain.id)
        assertEquals("1", domain.categoryId)
        assertEquals("Toleransi ±1 cm", domain.catatanUkuran)
        assertEquals("10", domain.daftarWarna[0].id)
        assertEquals("Putih", domain.daftarWarna[0].nama)
        assertEquals("20", domain.daftarUkuran[0].id)
        assertEquals(49, domain.daftarUkuran[0].lebarBadan)
        assertNull(domain.daftarUkuran[0].lenganPendek)
    }
}
