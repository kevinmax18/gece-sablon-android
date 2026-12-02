package com.gecesablon.app.data.remote.mapper

import com.gecesablon.app.core.network.ApiClient
import com.gecesablon.app.data.model.WorkshopContact
import com.gecesablon.app.data.remote.dto.CategoryDto
import com.gecesablon.app.data.remote.dto.ProductDto
import com.gecesablon.app.data.remote.dto.WelcomeSlideDto
import com.gecesablon.app.data.remote.dto.WorkshopContactDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Stage7CMappersTest {

    @Test
    fun testCategoryDtoSupportsIntAndStringIds() {
        val dtoFromInt = ApiClient.json.decodeFromString<CategoryDto>(
            """{"id": 1, "nama": "Kaos Custom", "product_count": 5}"""
        )
        val dtoFromStr = ApiClient.json.decodeFromString<CategoryDto>(
            """{"id": "2", "nama": "Baju Polo", "product_count": 0}"""
        )

        assertEquals("1", dtoFromInt.toDomain().id)
        assertEquals("Kaos Custom", dtoFromInt.toDomain().nama)
        assertEquals("2", dtoFromStr.toDomain().id)
        assertEquals("Baju Polo", dtoFromStr.toDomain().nama)
    }

    @Test
    fun testProductDtoIgnoresLegacyCategoryAndReadsCategoryId() {
        val json = """
            {
              "id": 10,
              "name": "Kaos DTF Premium",
              "category": "kaos_custom",
              "category_id": 3,
              "category_name": "Kaos Custom",
              "category_obj": {"id": 3, "nama": "Kaos Custom"},
              "material": "Cotton Combed 24s",
              "description": "Nyaman dipakai",
              "image_path": "products/kaos10.jpg",
              "base_price": 75000,
              "is_active": 1
            }
        """.trimIndent()

        val dto = ApiClient.json.decodeFromString<ProductDto>(json)
        val domain = dto.toDomain()

        assertEquals("10", domain.id)
        assertEquals("3", domain.categoryId)
        assertEquals("Kaos DTF Premium", domain.nama)
        assertEquals(75000L, domain.hargaDasar)
        assertTrue(domain.aktif)
        assertTrue(domain.gambarUrl?.endsWith("storage/products/kaos10.jpg") == true)
    }

    @Test
    fun testWorkshopContactDtoAndRequestMapping() {
        val dto = WorkshopContactDto(
            namaWorkshop = "GeCe Screen Printing",
            noWhatsapp = "081234567890",
            alamat = "Jl. Contoh No. 123",
            jamOperasional = "09.00 - 17.00",
            email = "",
            tautanPeta = null,
            instagram = "@gecesablon"
        )
        val domain = dto.toDomain()
        assertNull(domain.email)
        assertNull(domain.tautanPeta)
        assertEquals("@gecesablon", domain.instagram)

        val request = WorkshopContact(
            namaWorkshop = "GeCe",
            noWhatsapp = "081234567890",
            alamat = "Makassar",
            jamOperasional = "Senin-Sabtu",
            email = null,
            tautanPeta = null,
            instagram = null
        ).toRequestDto()
        assertEquals("GeCe", request.namaWorkshop)
        assertNull(request.email)
    }

    @Test
    fun testWelcomeSlideDtoMapping() {
        val dto = ApiClient.json.decodeFromString<WelcomeSlideDto>(
            """{"id": 4, "image_path": "welcome_slides/s4.webp", "judul": "Promo", "urutan": 2, "aktif": 1}"""
        )
        val domain = dto.toDomain()
        assertEquals("4", domain.id)
        assertEquals("Promo", domain.judul)
        assertEquals(2, domain.urutan)
        assertTrue(domain.aktif)
        assertTrue(domain.imagePath.endsWith("storage/welcome_slides/s4.webp"))
    }
}
