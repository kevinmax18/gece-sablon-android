package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationDtoParsingTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun `parse server response with numeric id and order_id succeeds`() {
        val rawJson = """
            {
                "success": true,
                "data": [
                    {
                        "id": 7,
                        "type": "ORDER_NEW",
                        "data": {
                            "order_code": "GEC-20261213-002"
                        },
                        "order_id": 14,
                        "read_at": null,
                        "created_at": "2026-12-13T19:15:45.000000Z"
                    },
                    {
                        "id": 2,
                        "type": "ORDER_NEW",
                        "data": {
                            "order_code": "GEC-20261213-001"
                        },
                        "order_id": 13,
                        "read_at": null,
                        "created_at": "2026-12-13T18:59:06.000000Z"
                    }
                ],
                "unread_count": 2
            }
        """.trimIndent()

        val response = json.decodeFromString<NotificationListResponseDto>(rawJson)

        assertTrue(response.success)
        assertEquals(2, response.unreadCount)
        assertEquals(2, response.data.size)

        val first = response.data[0]
        assertEquals("7", first.id.content)
        assertEquals("ORDER_NEW", first.type)
        assertEquals("14", first.orderId?.contentOrNull)
        assertNull(first.readAt)
        assertEquals("GEC-20261213-002", (first.data?.get("order_code") as? JsonPrimitive)?.content)
    }

    @Test
    fun `parse ORDER_STATUS and STOCK_LOW with numeric jumlah succeeds`() {
        val rawJson = """
            {
                "success": true,
                "data": [
                    {
                        "id": 10,
                        "type": "ORDER_STATUS",
                        "data": {
                            "order_code": "GEC-20261214-001",
                            "status": "CETAK_DTF"
                        },
                        "order_id": 20,
                        "read_at": "2026-12-14T01:00:00.000000Z",
                        "created_at": "2026-12-14T00:50:00.000000Z"
                    },
                    {
                        "id": 11,
                        "type": "STOCK_LOW",
                        "data": {
                            "item_name": "Kaos Hitam L",
                            "jumlah": 3
                        },
                        "order_id": null,
                        "read_at": null,
                        "created_at": "2026-12-14T01:05:00.000000Z"
                    }
                ],
                "unread_count": 1
            }
        """.trimIndent()

        val response = json.decodeFromString<NotificationListResponseDto>(rawJson)

        assertEquals(2, response.data.size)
        val statusItem = response.data[0]
        assertEquals("ORDER_STATUS", statusItem.type)
        assertEquals("CETAK_DTF", (statusItem.data?.get("status") as? JsonPrimitive)?.content)

        val stockItem = response.data[1]
        assertEquals("STOCK_LOW", stockItem.type)
        assertNull(stockItem.orderId?.contentOrNull)
        assertEquals("3", (stockItem.data?.get("jumlah") as? JsonPrimitive)?.content)
    }
}
