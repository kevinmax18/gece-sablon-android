package com.gecesablon.app.data.remote

import com.gecesablon.app.core.network.ApiClient
import com.gecesablon.app.core.network.ApiErrorMapper
import com.gecesablon.app.core.network.MappedApiError
import com.gecesablon.app.data.model.OrderStatus
import com.gecesablon.app.data.remote.dto.OrderDto
import com.gecesablon.app.data.remote.mapper.toDomain
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class OrderDetailMappingAndErrorTest {

    @Test
    fun `OrderDto minimal dengan stages kosong, logs kosong, field opsional null, dan tipe 0-1 atau string terpetakan dengan aman`() {
        val rawJson = """
            {
              "id": 1,
              "code": "GEC-20261202-001",
              "user_id": 10,
              "created_via": "customer",
              "customer_name": "Budi",
              "customer_phone": null,
              "status": "DITERIMA",
              "total_price": "150000.00",
              "notes": null,
              "design_path": null,
              "shirt_arrived": 0,
              "dtf_arrived": 1,
              "ready_to_press": "0",
              "production_updated_at": null,
              "production_updated_by": null,
              "created_at": "2026-12-02T10:00:00.000000Z",
              "updated_at": "2026-12-02T10:00:00.000000Z",
              "items": [
                {
                  "id": 1,
                  "order_id": 1,
                  "product_id": 5,
                  "product_name": "Kaos Custom",
                  "material_name": null,
                  "color_name": "Hitam",
                  "size_label": "L",
                  "quantity": 2,
                  "unit_price": "75000"
                }
              ],
              "stages": [],
              "logs": []
            }
        """.trimIndent()

        val dto = ApiClient.json.decodeFromString<OrderDto>(rawJson)
        val order = dto.toDomain()

        assertEquals("1", order.id)
        assertEquals("GEC-20261202-001", order.kode)
        assertEquals(OrderStatus.DITERIMA, order.status)
        assertEquals(150000L, order.total)
        assertEquals("", order.catatan)
        assertNull(order.uriDesain)
        assertEquals(1, order.items.size)
        assertEquals(75000L, order.items.first().hargaSatuan)
        assertEquals("", order.items.first().bahanNama)
        assertTrue(order.produksi.tahapanSelesai.isEmpty())
        assertFalse(order.produksi.bajuTiba)
        assertTrue(order.produksi.dtfTiba)
        assertFalse(order.produksi.siapDisablon)
        assertTrue(order.riwayat.isEmpty())
    }

    @Test
    fun `OrderDto dengan status dan stage tak dikenal tidak menggagalkan pemetaan`() {
        val rawJson = """
            {
              "id": 2,
              "code": "GEC-20261202-002",
              "status": "STATUS_BARU_TAK_DIKENAL",
              "total_price": 80000,
              "stages": [
                { "stage": "STAGE_TAK_DIKENAL", "is_done": 1 }
              ],
              "logs": []
            }
        """.trimIndent()

        val dto = ApiClient.json.decodeFromString<OrderDto>(rawJson)
        val order = dto.toDomain()

        assertEquals(OrderStatus.DITERIMA, order.status)
        assertTrue(order.produksi.tahapanSelesai.isEmpty())
    }

    @Test
    fun `SerializationException dan HTTP 5xx tidak dipetakan sebagai NoConnection`() {
        val parseError = ApiErrorMapper.mapThrowable(SerializationException("Invalid JSON"))
        assertEquals(MappedApiError.Unknown(), parseError)

        val serverError = ApiErrorMapper.mapHttpError(500, null)
        assertEquals(MappedApiError.ServerError, serverError)

        val networkError = ApiErrorMapper.mapThrowable(IOException("Network down"))
        assertEquals(MappedApiError.NoConnection, networkError)
    }
}
