package com.gecesablon.app.data.repository

import android.content.Context
import com.gecesablon.app.core.network.ApiErrorStringResolver
import com.gecesablon.app.core.network.MappedApiError
import com.gecesablon.app.core.network.MultipartImageHelper
import com.gecesablon.app.core.network.safeApiCall
import com.gecesablon.app.core.network.safeApiCallUnit
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.model.WelcomeSlide
import com.gecesablon.app.data.remote.GeceRemoteApi
import com.gecesablon.app.data.remote.dto.ReorderWelcomeSlidesRequestDto
import com.gecesablon.app.data.remote.dto.UpdateWelcomeSlideRequestDto
import com.gecesablon.app.data.remote.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Implementasi WelcomeSlideRepository yang terhubung ke REST API Laravel GeCe Sablon.
 */
class RemoteWelcomeSlideRepository(
    private val api: GeceRemoteApi,
    private val context: Context
) : WelcomeSlideRepository {

    private val refreshTrigger = MutableStateFlow(0)

    override fun getActiveSlidesFlow(): Flow<Resource<List<WelcomeSlide>>> = flow {
        refreshTrigger.collect {
            emit(Resource.Loading)
            val result = safeApiCall { api.getActiveWelcomeSlides() }
            when (result) {
                is Resource.Success -> emit(Resource.Success(result.data.map { it.toDomain() }))
                is Resource.Error -> emit(Resource.Error(result.message))
                is Resource.Loading -> Unit
            }
        }
    }

    override fun getAllSlidesFlow(actor: Session): Flow<Resource<List<WelcomeSlide>>> = flow {
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            emit(Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden)))
            return@flow
        }
        refreshTrigger.collect {
            emit(Resource.Loading)
            val result = safeApiCall { api.getStaffWelcomeSlides() }
            when (result) {
                is Resource.Success -> emit(Resource.Success(result.data.map { it.toDomain() }))
                is Resource.Error -> emit(Resource.Error(result.message))
                is Resource.Loading -> Unit
            }
        }
    }

    override suspend fun addSlide(
        actor: Session,
        imageUriString: String,
        judul: String?,
        aktif: Boolean
    ): Resource<WelcomeSlide> {
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val partResult = MultipartImageHelper.buildImagePart(
            context = context,
            uriString = imageUriString,
            fieldName = "image"
        )
        if (partResult is Resource.Error) {
            return Resource.Error(partResult.message)
        }
        val imagePart = (partResult as Resource.Success).data
        val textPlain = "text/plain".toMediaTypeOrNull()
        val judulPart = judul?.trim()?.takeIf { it.isNotEmpty() }?.toRequestBody(textPlain)
        val aktifPart = (if (aktif) "true" else "false").toRequestBody(textPlain)

        val result = safeApiCall {
            api.createWelcomeSlide(
                image = imagePart,
                judul = judulPart,
                aktif = aktifPart
            )
        }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun updateSlide(
        actor: Session,
        id: String,
        judul: String?,
        aktif: Boolean
    ): Resource<WelcomeSlide> {
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val req = UpdateWelcomeSlideRequestDto(
            judul = judul?.trim()?.takeIf { it.isNotEmpty() },
            aktif = aktif
        )
        val result = safeApiCall { api.updateWelcomeSlide(id, req) }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun reorderSlides(
        actor: Session,
        slideIds: List<String>
    ): Resource<List<WelcomeSlide>> {
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCall {
            api.reorderWelcomeSlides(ReorderWelcomeSlidesRequestDto(slideIds = slideIds))
        }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                Resource.Success(result.data.map { it.toDomain() })
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun deleteSlide(actor: Session, id: String): Resource<Unit> {
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCallUnit { api.deleteWelcomeSlide(id) }
        if (result is Resource.Success) {
            refreshTrigger.value++
        }
        return result
    }
}
