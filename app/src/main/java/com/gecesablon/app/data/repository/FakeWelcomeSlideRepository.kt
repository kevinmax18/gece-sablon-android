package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.model.WelcomeSlide
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * Implementasi sementara di memori untuk slide halaman Welcome.
 * TODO: ganti ke Retrofit setelah endpoint siap
 */
class FakeWelcomeSlideRepository : WelcomeSlideRepository {

    private val _slidesFlow = MutableStateFlow<List<WelcomeSlide>>(emptyList())

    override fun getActiveSlidesFlow(): Flow<Resource<List<WelcomeSlide>>> {
        return _slidesFlow.asStateFlow().map { list ->
            Resource.Success(list.filter { it.aktif }.sortedBy { it.urutan }.take(MAX_ACTIVE_SLIDES))
        }
    }

    override fun getAllSlidesFlow(actor: Session): Flow<Resource<List<WelcomeSlide>>> {
        return _slidesFlow.asStateFlow().map { list ->
            if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
                Resource.Error("Akses ditolak. Hanya Admin dan Owner yang dapat mengelola slide.")
            } else {
                Resource.Success(list.sortedBy { it.urutan })
            }
        }
    }

    override suspend fun addSlide(
        actor: Session,
        imageUriString: String,
        judul: String?,
        aktif: Boolean
    ): Resource<WelcomeSlide> {
        delay(300)
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak.")
        }
        val cleanTitle = judul?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanTitle != null && cleanTitle.length > MAX_TITLE_LENGTH) {
            return Resource.Error("Judul slide maksimal $MAX_TITLE_LENGTH karakter.")
        }
        val current = _slidesFlow.value
        if (aktif && current.count { it.aktif } >= MAX_ACTIVE_SLIDES) {
            return Resource.Error("Maksimal $MAX_ACTIVE_SLIDES slide aktif.")
        }
        val nextOrder = (current.maxOfOrNull { it.urutan } ?: 0) + 1
        val newSlide = WelcomeSlide(
            id = "slide-${UUID.randomUUID().toString().take(8)}",
            imagePath = imageUriString,
            judul = cleanTitle,
            urutan = nextOrder,
            aktif = aktif
        )
        _slidesFlow.value = current + newSlide
        return Resource.Success(newSlide)
    }

    override suspend fun updateSlide(
        actor: Session,
        id: String,
        judul: String?,
        aktif: Boolean
    ): Resource<WelcomeSlide> {
        delay(250)
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak.")
        }
        val cleanTitle = judul?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanTitle != null && cleanTitle.length > MAX_TITLE_LENGTH) {
            return Resource.Error("Judul slide maksimal $MAX_TITLE_LENGTH karakter.")
        }
        val current = _slidesFlow.value.toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx == -1) {
            return Resource.Error("Slide tidak ditemukan.")
        }
        val existing = current[idx]
        if (aktif && !existing.aktif && current.count { it.aktif } >= MAX_ACTIVE_SLIDES) {
            return Resource.Error("Maksimal $MAX_ACTIVE_SLIDES slide aktif.")
        }
        val updated = existing.copy(judul = cleanTitle, aktif = aktif)
        current[idx] = updated
        _slidesFlow.value = current
        return Resource.Success(updated)
    }

    override suspend fun reorderSlides(
        actor: Session,
        slideIds: List<String>
    ): Resource<List<WelcomeSlide>> {
        delay(200)
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak.")
        }
        val byId = _slidesFlow.value.associateBy { it.id }
        val reordered = slideIds.mapIndexedNotNull { index, slideId ->
            byId[slideId]?.copy(urutan = index + 1)
        }
        _slidesFlow.value = reordered
        return Resource.Success(reordered)
    }

    override suspend fun deleteSlide(actor: Session, id: String): Resource<Unit> {
        delay(250)
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak.")
        }
        val current = _slidesFlow.value.toMutableList()
        val removed = current.removeAll { it.id == id }
        if (!removed) {
            return Resource.Error("Slide tidak ditemukan.")
        }
        _slidesFlow.value = current.sortedBy { it.urutan }.mapIndexed { index, slide ->
            slide.copy(urutan = index + 1)
        }
        return Resource.Success(Unit)
    }

    companion object {
        const val MAX_ACTIVE_SLIDES = 6
        const val MAX_TITLE_LENGTH = 60
    }
}
