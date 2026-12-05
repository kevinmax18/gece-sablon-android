package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO warna kategori dari Laravel API.
 */
@Serializable
data class CategoryColorDto(
    @Serializable(with = LenientStringIdSerializer::class)
    @SerialName("id") val id: String,
    @SerialName("nama") val nama: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("hex") val hex: String
)

/**
 * DTO ukuran kategori dari Laravel API.
 */
@Serializable
data class CategorySizeDto(
    @Serializable(with = LenientStringIdSerializer::class)
    @SerialName("id") val id: String,
    @SerialName("label") val label: String,
    @SerialName("lebar_badan") val lebarBadan: Int? = null,
    @SerialName("panjang_badan") val panjangBadan: Int? = null,
    @SerialName("lengan_pendek") val lenganPendek: Int? = null,
    @SerialName("lengan_panjang") val lenganPanjang: Int? = null,
    @SerialName("lebar_bawah") val lebarBawah: Int? = null
)

/**
 * DTO kategori produk dari Laravel API.
 */
@Serializable
data class CategoryDto(
    @Serializable(with = LenientStringIdSerializer::class)
    @SerialName("id") val id: String,
    @SerialName("nama") val nama: String,
    @SerialName("product_count") val productCount: Int? = 0,
    @SerialName("color_count") val colorCount: Int? = 0,
    @SerialName("size_count") val sizeCount: Int? = 0,
    @SerialName("catatan_ukuran") val catatanUkuran: String? = null,
    @SerialName("colors") val colors: List<CategoryColorDto> = emptyList(),
    @SerialName("sizes") val sizes: List<CategorySizeDto> = emptyList()
)

/**
 * Body request untuk menambah atau mengubah kategori.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class CategoryRequestDto(
    @SerialName("nama") val nama: String,
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    @SerialName("catatan_ukuran") val catatanUkuran: String? = null
)

/**
 * Body request untuk menambah atau mengubah warna kategori.
 */
@Serializable
data class CategoryColorRequestDto(
    @SerialName("nama") val nama: String,
    @SerialName("hex") val hex: String
)

/**
 * Body request lengkap untuk menambah atau mengubah ukuran kategori (PUT ganti-seluruh-data).
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class CategorySizeRequestDto(
    @SerialName("label") val label: String,
    @SerialName("lebar_badan") val lebarBadan: Int,
    @SerialName("panjang_badan") val panjangBadan: Int,
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    @SerialName("lengan_pendek") val lenganPendek: Int? = null,
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    @SerialName("lengan_panjang") val lenganPanjang: Int? = null,
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    @SerialName("lebar_bawah") val lebarBawah: Int? = null
)
