package com.gecesablon.app.data.repository

import com.gecesablon.app.core.network.ApiErrorStringResolver
import com.gecesablon.app.core.network.MappedApiError
import com.gecesablon.app.core.network.safeApiCall
import com.gecesablon.app.core.network.safeApiCallUnit
import com.gecesablon.app.core.util.DataRefreshManager
import com.gecesablon.app.core.util.DataSourceKey
import com.gecesablon.app.core.util.PrintSizeRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.PrintSize
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.remote.GeceRemoteApi
import com.gecesablon.app.data.remote.dto.PrintSizeRequestDto
import com.gecesablon.app.data.remote.dto.ReorderPrintSizesRequestDto
import com.gecesablon.app.data.remote.mapper.toDomain

/**
 * Implementasi Retrofit untuk [PrintSizeRepository].
 * Seluruh operasi mutasi dan daftar admin/owner memeriksa peran OWNER.
 */
class RemotePrintSizeRepository(
    private val api: GeceRemoteApi,
    private val dataRefreshManager: DataRefreshManager = DataRefreshManager()
) : PrintSizeRepository {

    override suspend fun getActivePrintSizes(): Resource<List<PrintSize>> {
        val result = safeApiCall { api.getPrintSizes() }
        return when (result) {
            is Resource.Success -> Resource.Success(
                PrintSizeRules.sortOrdered(result.data.map { it.toDomain() })
            )
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun getOwnerPrintSizes(actor: Session): Resource<List<PrintSize>> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCall { api.getOwnerPrintSizes() }
        return when (result) {
            is Resource.Success -> Resource.Success(
                PrintSizeRules.sortOrdered(result.data.map { it.toDomain() })
            )
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun createPrintSize(
        actor: Session,
        nama: String,
        keterangan: String,
        aktif: Boolean
    ): Resource<PrintSize> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val body = PrintSizeRequestDto(
            nama = nama.trim(),
            keterangan = keterangan.trim().takeIf { it.isNotEmpty() },
            aktif = aktif
        )
        val result = safeApiCall { api.createPrintSize(body) }
        return when (result) {
            is Resource.Success -> {
                dataRefreshManager.markStale(DataSourceKey.PRINT_SIZES)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun updatePrintSize(
        actor: Session,
        id: String,
        nama: String,
        keterangan: String,
        aktif: Boolean
    ): Resource<PrintSize> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val body = PrintSizeRequestDto(
            nama = nama.trim(),
            keterangan = keterangan.trim().takeIf { it.isNotEmpty() },
            aktif = aktif
        )
        val result = safeApiCall { api.updatePrintSize(id, body) }
        return when (result) {
            is Resource.Success -> {
                dataRefreshManager.markStale(DataSourceKey.PRINT_SIZES)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun deletePrintSize(
        actor: Session,
        id: String
    ): Resource<Unit> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCallUnit { api.deletePrintSize(id) }
        if (result is Resource.Success) {
            dataRefreshManager.markStale(DataSourceKey.PRINT_SIZES)
        }
        return result
    }

    override suspend fun reorderPrintSizes(
        actor: Session,
        ids: List<String>
    ): Resource<List<PrintSize>> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCall {
            api.reorderPrintSizes(ReorderPrintSizesRequestDto(ids = ids))
        }
        return when (result) {
            is Resource.Success -> {
                dataRefreshManager.markStale(DataSourceKey.PRINT_SIZES)
                Resource.Success(PrintSizeRules.sortOrdered(result.data.map { it.toDomain() }))
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }
}
