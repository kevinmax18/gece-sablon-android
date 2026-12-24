package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PushNotificationPayloadParserTest {

    @Test
    fun `parse ORDER_STATUS returns mapped payload with orderCode and status`() {
        val data = mapOf(
            "type" to "ORDER_STATUS",
            "order_code" to "GEC-20261224-001",
            "order_id" to "101",
            "status" to "CETAK_DTF",
            "notification_id" to "notif-1"
        )

        val result = PushNotificationPayloadParser.parse(data)

        assertNotNull(result)
        assertEquals("ORDER_STATUS", result?.type)
        assertEquals("notif-1", result?.notificationId)
        assertEquals("101", result?.orderId)
        assertEquals(NotificationTextKind.ORDER_STATUS, result?.content?.kind)
        assertEquals("GEC-20261224-001", result?.content?.orderCode)
        assertEquals("CETAK_DTF", result?.content?.statusCode)
        assertEquals(NotificationTarget.ORDER_DETAIL, result?.content?.target)
    }

    @Test
    fun `parse ORDER_CANCELLED returns mapped payload`() {
        val data = mapOf(
            "type" to "order_cancelled",
            "order_code" to "GEC-20261224-002",
            "order_id" to "102",
            "notification_id" to "notif-2"
        )

        val result = PushNotificationPayloadParser.parse(data)

        assertNotNull(result)
        assertEquals("ORDER_CANCELLED", result?.type)
        assertEquals(NotificationTextKind.ORDER_CANCELLED, result?.content?.kind)
        assertEquals("GEC-20261224-002", result?.content?.orderCode)
        assertEquals("102", result?.orderId)
    }

    @Test
    fun `parse ORDER_NEW returns mapped payload`() {
        val data = mapOf(
            "type" to "ORDER_NEW",
            "order_code" to "GEC-20261224-003",
            "order_id" to "103",
            "notification_id" to "notif-3"
        )

        val result = PushNotificationPayloadParser.parse(data)

        assertNotNull(result)
        assertEquals(NotificationTextKind.ORDER_NEW, result?.content?.kind)
        assertEquals("GEC-20261224-003", result?.content?.orderCode)
        assertEquals("103", result?.orderId)
    }

    @Test
    fun `parse STOCK_LOW returns mapped payload with itemName and jumlah`() {
        val data = mapOf(
            "type" to "STOCK_LOW",
            "item_name" to "Kaos Hitam XL",
            "jumlah" to "3",
            "notification_id" to "notif-4"
        )

        val result = PushNotificationPayloadParser.parse(data)

        assertNotNull(result)
        assertEquals(NotificationTextKind.STOCK_LOW, result?.content?.kind)
        assertEquals("Kaos Hitam XL", result?.content?.itemName)
        assertEquals("3", result?.content?.stockQuantity)
        assertEquals(NotificationTarget.STOCK_LIST, result?.content?.target)
        assertNull(result?.orderId)
    }

    @Test
    fun `parse unknown or blank type returns null without crashing`() {
        assertNull(PushNotificationPayloadParser.parse(emptyMap()))
        assertNull(PushNotificationPayloadParser.parse(mapOf("type" to "   ")))
        assertNull(PushNotificationPayloadParser.parse(mapOf("type" to "PROMO_UNKNOWN")))
    }

    @Test
    fun `parse handles optional empty string fields gracefully`() {
        val data = mapOf(
            "type" to "ORDER_STATUS",
            "order_code" to "",
            "order_id" to "   ",
            "item_name" to "",
            "jumlah" to "",
            "status" to "",
            "notification_id" to ""
        )

        val result = PushNotificationPayloadParser.parse(data)

        assertNotNull(result)
        assertEquals(NotificationTextKind.ORDER_STATUS, result?.content?.kind)
        assertNull(result?.orderId)
        assertNull(result?.notificationId)
        assertEquals(NotificationTarget.NONE, result?.content?.target)
    }

    @Test
    fun `resolveDestination redirects unauthenticated user to Login`() {
        val tap = PushTapData(type = "ORDER_STATUS", orderId = "42", notificationId = "n1")
        assertEquals(
            PushNavigationDestination.Login,
            PushNotificationPayloadParser.resolveDestination(role = null, tap = tap)
        )
    }

    @Test
    fun `resolveDestination routes order notification by role`() {
        val tap = PushTapData(type = "ORDER_STATUS", orderId = "42", notificationId = "n1")
        assertEquals(
            PushNavigationDestination.CustomerOrderDetail("42"),
            PushNotificationPayloadParser.resolveDestination(role = Role.CUSTOMER, tap = tap)
        )
        assertEquals(
            PushNavigationDestination.StaffOrderDetail("42"),
            PushNotificationPayloadParser.resolveDestination(role = Role.ADMIN, tap = tap)
        )
        assertEquals(
            PushNavigationDestination.StaffOrderDetail("42"),
            PushNotificationPayloadParser.resolveDestination(role = Role.OWNER, tap = tap)
        )
    }

    @Test
    fun `resolveDestination protects stock route from customer role`() {
        val tap = PushTapData(type = "STOCK_LOW", orderId = null, notificationId = "n2")
        assertEquals(
            PushNavigationDestination.Notifications,
            PushNotificationPayloadParser.resolveDestination(role = Role.CUSTOMER, tap = tap)
        )
        assertEquals(
            PushNavigationDestination.StaffStock,
            PushNotificationPayloadParser.resolveDestination(role = Role.ADMIN, tap = tap)
        )
        assertEquals(
            PushNavigationDestination.StaffStock,
            PushNotificationPayloadParser.resolveDestination(role = Role.OWNER, tap = tap)
        )
    }
}
