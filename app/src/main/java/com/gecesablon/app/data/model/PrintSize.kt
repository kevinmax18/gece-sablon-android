package com.gecesablon.app.data.model

/**
 * Model data ukuran sablon (PrintSize) yang dikelola Owner.
 * Bersifat hanya informasi pada pesanan dan TIDAK memengaruhi perhitungan harga.
 */
data class PrintSize(
    val id: String,
    val nama: String,
    val keterangan: String = "",
    val urutan: Int = 0,
    val aktif: Boolean = true
)
