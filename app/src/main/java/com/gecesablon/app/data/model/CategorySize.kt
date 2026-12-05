package com.gecesablon.app.data.model

/**
 * Model data ukuran milik kategori produk beserta pengukuran dalam cm.
 * Pada data hasil migrasi, lebarBadan dan panjangBadan bisa bernilai null sampai diisi owner.
 */
data class CategorySize(
    val id: String,
    val label: String,
    val lebarBadan: Int? = null,
    val panjangBadan: Int? = null,
    val lenganPendek: Int? = null,
    val lenganPanjang: Int? = null,
    val lebarBawah: Int? = null
)
