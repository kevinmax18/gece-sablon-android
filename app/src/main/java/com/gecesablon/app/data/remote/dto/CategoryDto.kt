package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO kategori produk dari Laravel API.
 */
@Serializable
data class CategoryDto(
    @Serializable(with = LenientStringIdSerializer::class)
    @SerialName("id") val id: String,
    @SerialName("nama") val nama: String,
    @SerialName("product_count") val productCount: Int? = 0
)

/**
 * Body request untuk menambah atau mengubah nama kategori.
 */
@Serializable
data class CategoryRequestDto(
    @SerialName("nama") val nama: String
)
