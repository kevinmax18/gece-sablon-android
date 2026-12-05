package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO bahan produk (materials) dari Laravel API.
 */
@Serializable
data class ProductMaterialDto(
    @SerialName("id") val id: Int,
    @SerialName("product_id") val productId: Int? = null,
    @SerialName("name") val name: String,
    @SerialName("extra_price") val extraPrice: Long? = 0L,
    @Serializable(with = LenientBooleanSerializer::class)
    @SerialName("is_default") val isDefault: Boolean? = false
)

/**
 * DTO variasi warna produk (colors) dari Laravel API (merujuk ke category_colors).
 */
@Serializable
data class ProductColorDto(
    @Serializable(with = LenientNullableStringIdSerializer::class)
    @SerialName("id") val id: String? = null,
    @SerialName("product_id") val productId: Int? = null,
    @SerialName("nama") val nama: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("hex") val hex: String
)

/**
 * DTO variasi ukuran produk (sizes) dari Laravel API (merujuk ke category_sizes).
 */
@Serializable
data class ProductSizeDto(
    @Serializable(with = LenientNullableStringIdSerializer::class)
    @SerialName("id") val id: String? = null,
    @SerialName("product_id") val productId: Int? = null,
    @SerialName("label") val label: String,
    @SerialName("extra_price") val extraPrice: Long? = 0L,
    @SerialName("lebar_badan") val lebarBadan: Int? = null,
    @SerialName("panjang_badan") val panjangBadan: Int? = null,
    @SerialName("lengan_pendek") val lenganPendek: Int? = null,
    @SerialName("lengan_panjang") val lenganPanjang: Int? = null,
    @SerialName("lebar_bawah") val lebarBawah: Int? = null
)

/**
 * DTO produk lengkap dari Laravel API.
 */
@Serializable
data class ProductDto(
    @Serializable(with = LenientStringIdSerializer::class)
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @Serializable(with = LenientNullableStringIdSerializer::class)
    @SerialName("category_id") val categoryId: String? = null,
    @SerialName("category_name") val categoryName: String? = null,
    @SerialName("catatan_ukuran") val catatanUkuran: String? = null,
    @SerialName("material") val material: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("image_path") val imagePath: String? = null,
    @SerialName("base_price") val basePrice: Long,
    @Serializable(with = LenientBooleanSerializer::class)
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("materials") val materials: List<ProductMaterialDto> = emptyList(),
    @SerialName("colors") val colors: List<ProductColorDto> = emptyList(),
    @SerialName("sizes") val sizes: List<ProductSizeDto> = emptyList()
)
