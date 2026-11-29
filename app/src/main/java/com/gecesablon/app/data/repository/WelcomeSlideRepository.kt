package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.model.WelcomeSlide
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak repository untuk manajemen slide gambar halaman Welcome.
 * Tanpa dependensi tipe Android agar mudah diganti implementasi Retrofit.
 */
interface WelcomeSlideRepository {
    fun getActiveSlidesFlow(): Flow<Resource<List<WelcomeSlide>>>
    fun getAllSlidesFlow(actor: Session): Flow<Resource<List<WelcomeSlide>>>
    suspend fun addSlide(
        actor: Session,
        imageUriString: String,
        judul: String?,
        aktif: Boolean = true
    ): Resource<WelcomeSlide>

    suspend fun updateSlide(
        actor: Session,
        id: String,
        judul: String?,
        aktif: Boolean
    ): Resource<WelcomeSlide>

    suspend fun reorderSlides(actor: Session, slideIds: List<String>): Resource<List<WelcomeSlide>>
    suspend fun deleteSlide(actor: Session, id: String): Resource<Unit>
}
