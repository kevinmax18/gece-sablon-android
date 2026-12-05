package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Category
import com.gecesablon.app.data.model.CategoryColor
import com.gecesablon.app.data.model.CategorySize
import com.gecesablon.app.data.model.Session
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak repository untuk data kategori produk GeCe Screen Printing.
 * Tanpa dependensi tipe Android agar mudah diganti implementasi Retrofit nantinya.
 */
interface CategoryRepository {

    // =========================================================================
    // Fungsi Baca (Publik)
    // =========================================================================

    /**
     * Mengalirkan daftar seluruh kategori secara reaktif (StateFlow di memori).
     */
    fun semuaKategoriFlow(): Flow<Resource<List<Category>>>

    /**
     * Mengambil daftar seluruh kategori produk.
     */
    suspend fun getCategories(): Resource<List<Category>>

    /**
     * Mengambil kategori berdasarkan ID.
     */
    suspend fun getCategoryById(id: String): Resource<Category>

    /**
     * Mengalirkan daftar kategori yang memiliki minimal satu produk aktif secara reaktif.
     * Digunakan untuk chip filter di katalog dan beranda pelanggan.
     */
    fun getCategoriesWithActiveProductsFlow(): Flow<Resource<List<Category>>>

    /**
     * Mengambil daftar kategori yang memiliki minimal satu produk aktif.
     */
    suspend fun getCategoriesWithActiveProducts(): Resource<List<Category>>

    // =========================================================================
    // Fungsi Tulis (Khusus OWNER)
    // =========================================================================

    /**
     * Menambahkan kategori baru.
     * // TODO: di API asli aktor dari token
     */
    suspend fun tambah(
        actor: Session,
        nama: String,
        catatanUkuran: String? = null
    ): Resource<Category>

    /**
     * Mengubah nama dan catatan ukuran kategori. ID kategori tetap stabil.
     */
    suspend fun ubahNama(
        actor: Session,
        id: String,
        namaBaru: String,
        catatanUkuran: String? = null
    ): Resource<Category>

    /**
     * Menghapus kategori.
     */
    suspend fun hapus(actor: Session, id: String): Resource<Unit>

    suspend fun tambahWarna(
        actor: Session,
        categoryId: String,
        nama: String,
        hex: String
    ): Resource<CategoryColor>

    suspend fun ubahWarna(
        actor: Session,
        categoryId: String,
        colorId: String,
        nama: String,
        hex: String
    ): Resource<CategoryColor>

    suspend fun hapusWarna(
        actor: Session,
        categoryId: String,
        colorId: String
    ): Resource<Unit>

    suspend fun tambahUkuran(
        actor: Session,
        categoryId: String,
        label: String,
        lebarBadan: Int,
        panjangBadan: Int,
        lenganPendek: Int? = null,
        lenganPanjang: Int? = null,
        lebarBawah: Int? = null
    ): Resource<CategorySize>

    suspend fun ubahUkuran(
        actor: Session,
        categoryId: String,
        sizeId: String,
        label: String,
        lebarBadan: Int,
        panjangBadan: Int,
        lenganPendek: Int? = null,
        lenganPanjang: Int? = null,
        lebarBawah: Int? = null
    ): Resource<CategorySize>

    suspend fun hapusUkuran(
        actor: Session,
        categoryId: String,
        sizeId: String
    ): Resource<Unit>
}
