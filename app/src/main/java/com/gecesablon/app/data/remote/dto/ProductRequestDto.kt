package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Item material untuk request produk.
 */
@Serializable
data class ProductMaterialRequestDto(
    @SerialName("name") val name: String,
    @SerialName("extra_price") val extraPrice: Long? = 0L,
    @SerialName("is_default") val isDefault: Boolean? = false
)

/**
 * Item pilihan ukuran kategori untuk request produk.
 */
@Serializable
data class ProductSizeSelectionRequestDto(
    @SerialName("size_id") val sizeId: Int,
    @SerialName("extra_price") val extraPrice: Long = 0L
)

/**
 * DTO request untuk menambah atau mengubah data produk oleh Owner.
 */
@Serializable
data class ProductRequestDto(
    @SerialName("name") val name: String,
    @SerialName("category_id") val categoryId: Int,
    @SerialName("material") val material: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("image_path") val imagePath: String? = null,
    @SerialName("base_price") val basePrice: Long,
    @SerialName("is_active") val isActive: Boolean? = true,
    @SerialName("materials") val materials: List<ProductMaterialRequestDto>? = null,
    @SerialName("color_ids") val colorIds: List<Int>,
    @SerialName("sizes") val sizes: List<ProductSizeSelectionRequestDto>
)

/**
 * DTO respons unggah gambar produk dari POST /api/owner/products/{id}/image.
 */
@Serializable
data class ProductImageResponseDto(
    @Serializable(with = LenientStringIdSerializer::class)
    @SerialName("id") val id: String,
    @SerialName("image_path") val imagePath: String? = null
)
