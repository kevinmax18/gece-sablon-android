package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * Format payload error dari Laravel (termasuk validasi 422 dan error bisnis kustom).
 */
@Serializable
data class ApiErrorResponse(
    @SerialName("success") val success: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("code") val code: String? = null,
    @SerialName("product_count") val productCount: Int? = null,
    @SerialName("active_orders_count") val activeOrdersCount: Int? = null,
    @SerialName("active_order_count") val activeOrderCount: Int? = null,
    @SerialName("order_count") val orderCount: Int? = null,
    @SerialName("retry_after") val retryAfter: Int? = null,
    @SerialName("data") val data: JsonElement? = null,
    @SerialName("errors") val errors: Map<String, List<String>>? = null,
    @SerialName("error_codes") val errorCodes: Map<String, List<String>>? = null
)
