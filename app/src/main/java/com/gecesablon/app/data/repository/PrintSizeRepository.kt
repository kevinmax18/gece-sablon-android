package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.PrintSize
import com.gecesablon.app.data.model.Session

/**
 * Kontrak repository ukuran sablon.
 * Tanpa tipe Android agar mudah diganti atau diuji.
 */
interface PrintSizeRepository {

    /**
     * Daftar ukuran sablon aktif terurut untuk publik (form pelanggan & pesanan manual staf).
     */
    suspend fun getActivePrintSizes(): Resource<List<PrintSize>>

    /**
     * Daftar seluruh ukuran sablon (aktif dan nonaktif) untuk OWNER.
     */
    suspend fun getOwnerPrintSizes(actor: Session): Resource<List<PrintSize>>

    suspend fun createPrintSize(
        actor: Session,
        nama: String,
        keterangan: String,
        aktif: Boolean = true
    ): Resource<PrintSize>

    suspend fun updatePrintSize(
        actor: Session,
        id: String,
        nama: String,
        keterangan: String,
        aktif: Boolean
    ): Resource<PrintSize>

    suspend fun deletePrintSize(
        actor: Session,
        id: String
    ): Resource<Unit>

    suspend fun reorderPrintSizes(
        actor: Session,
        ids: List<String>
    ): Resource<List<PrintSize>>
}
