package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.OrderStatus
import com.gecesablon.app.data.model.Role

/**
 * Aturan bisnis untuk visibilitas tombol Nota Pesanan (Tahap 13B).
 */
object OrderInvoiceRules {
    /**
     * Tombol Nota hanya tampil untuk pesanan berstatus SIAP_DIAMBIL atau SELESAI
     * dan hanya untuk peran ADMIN atau OWNER.
     */
    fun canShowInvoiceButton(status: OrderStatus, role: Role?): Boolean {
        val isStaff = role == Role.ADMIN || role == Role.OWNER
        val isEligibleStatus = status == OrderStatus.SIAP_DIAMBIL || status == OrderStatus.SELESAI
        return isStaff && isEligibleStatus
    }
}
