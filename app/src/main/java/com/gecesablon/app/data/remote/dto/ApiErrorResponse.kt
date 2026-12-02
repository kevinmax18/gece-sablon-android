package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Format payload error dari Laravel (termasuk validasi 422 dan error bisnis kustom).
 */
@Serializable
data class ApiErrorResponse(
    @SerialName("success") val success: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("code") val code: String? = null,
    @SerialName("product_count") val productCount: Int? = null,
    @SerialName("errors") val errors: Map<String, List<String>>? = null
)
