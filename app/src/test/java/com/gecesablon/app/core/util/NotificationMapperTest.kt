package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.AppNotification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationMapperTest {

    @Test
    fun `map ORDER_STATUS extracts orderCode status and order target`() {
        val notification = AppNotification(
            id = "1",
            type = "ORDER_STATUS",
            data = mapOf("order_code" to "GEC-20261214-001", "status" to "CETAK_DTF"),
            orderId = "42",
            readAt = null,
            createdAt = "2026-12-14T01:00:00Z"
        )

        val mapped = NotificationMapper.map(notification)

        assertEquals(NotificationTextKind.ORDER_STATUS, mapped.kind)
        assertEquals("GEC-20261214-001", mapped.orderCode)
        assertEquals("CETAK_DTF", mapped.statusCode)
        assertEquals(NotificationTarget.ORDER_DETAIL, mapped.target)
        assertEquals("42", mapped.orderId)
    }

    @Test
    fun `map ORDER_CANCELLED extracts orderCode and order target`() {
        val notification = AppNotification(
            id = "2",
            type = "ORDER_CANCELLED",
            data = mapOf("order_code" to "GEC-20261214-002"),
            orderId = "43",
            readAt = null,
            createdAt = "2026-12-14T01:00:00Z"
        )

        val mapped = NotificationMapper.map(notification)

        assertEquals(NotificationTextKind.ORDER_CANCELLED, mapped.kind)
        assertEquals("GEC-20261214-002", mapped.orderCode)
        assertEquals(NotificationTarget.ORDER_DETAIL, mapped.target)
        assertEquals("43", mapped.orderId)
    }

    @Test
    fun `map ORDER_NEW extracts orderCode and order target`() {
        val notification = AppNotification(
            id = "3",
            type = "ORDER_NEW",
            data = mapOf("order_code" to "GEC-20261214-003"),
            orderId = "44",
            readAt = null,
            createdAt = "2026-12-14T01:00:00Z"
        )

        val mapped = NotificationMapper.map(notification)

        assertEquals(NotificationTextKind.ORDER_NEW, mapped.kind)
        assertEquals("GEC-20261214-003", mapped.orderCode)
        assertEquals(NotificationTarget.ORDER_DETAIL, mapped.target)
        assertEquals("44", mapped.orderId)
    }

    @Test
    fun `map STOCK_LOW extracts itemName jumlah and stock target`() {
        val notification = AppNotification(
            id = "4",
            type = "STOCK_LOW",
            data = mapOf("item_name" to "Kaos Hitam L", "jumlah" to "5"),
            orderId = null,
            readAt = null,
            createdAt = "2026-12-14T01:00:00Z"
        )

        val mapped = NotificationMapper.map(notification)

        assertEquals(NotificationTextKind.STOCK_LOW, mapped.kind)
        assertEquals("Kaos Hitam L", mapped.itemName)
        assertEquals("5", mapped.stockQuantity)
        assertEquals(NotificationTarget.STOCK_LIST, mapped.target)
        assertNull(mapped.orderId)
    }

    @Test
    fun `map unknown type falls back safely without crashing`() {
        val notification = AppNotification(
            id = "5",
            type = "PROMO_NEW",
            data = emptyMap(),
            orderId = null,
            readAt = null,
            createdAt = "2026-12-14T01:00:00Z"
        )

        val mapped = NotificationMapper.map(notification)

        assertEquals(NotificationTextKind.UNKNOWN, mapped.kind)
        assertEquals(NotificationTarget.NONE, mapped.target)
        assertNull(mapped.orderId)
    }
}
