package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.OrderStatus
import com.gecesablon.app.data.model.Role
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderInvoiceRulesTest {

    @Test
    fun `canShowInvoiceButton returns true for SIAP_DIAMBIL and SELESAI for ADMIN and OWNER`() {
        val staffRoles = listOf(Role.ADMIN, Role.OWNER)
        val eligibleStatuses = listOf(OrderStatus.SIAP_DIAMBIL, OrderStatus.SELESAI)

        for (role in staffRoles) {
            for (status in eligibleStatuses) {
                assertTrue(
                    "Expected true for role=$role and status=$status",
                    OrderInvoiceRules.canShowInvoiceButton(status, role)
                )
            }
        }
    }

    @Test
    fun `canShowInvoiceButton returns false for non-eligible statuses`() {
        val nonEligibleStatuses = listOf(
            OrderStatus.DITERIMA,
            OrderStatus.SEDANG_DIPROSES,
            OrderStatus.CETAK_DTF,
            OrderStatus.PRESSING,
            OrderStatus.DIBATALKAN
        )
        for (role in listOf(Role.ADMIN, Role.OWNER)) {
            for (status in nonEligibleStatuses) {
                assertFalse(
                    "Expected false for role=$role and status=$status",
                    OrderInvoiceRules.canShowInvoiceButton(status, role)
                )
            }
        }
    }

    @Test
    fun `canShowInvoiceButton returns false for CUSTOMER or null role`() {
        for (status in OrderStatus.entries) {
            assertFalse(OrderInvoiceRules.canShowInvoiceButton(status, Role.CUSTOMER))
            assertFalse(OrderInvoiceRules.canShowInvoiceButton(status, null))
        }
    }
}
