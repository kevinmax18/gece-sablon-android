package com.gecesablon.app.data.repository

import com.gecesablon.app.core.network.ApiErrorStringResolver
import com.gecesablon.app.core.network.MappedApiError
import com.gecesablon.app.core.network.safeApiCall
import com.gecesablon.app.core.util.DataRefreshManager
import com.gecesablon.app.core.util.DataSourceKey
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.model.WorkshopContact
import com.gecesablon.app.data.remote.GeceRemoteApi
import com.gecesablon.app.data.remote.mapper.toDomain
import com.gecesablon.app.data.remote.mapper.toRequestDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

/**
 * Implementasi WorkshopContactRepository yang terhubung ke REST API Laravel GeCe Sablon.
 */
class RemoteWorkshopContactRepository(
    private val api: GeceRemoteApi,
    private val dataRefreshManager: DataRefreshManager = DataRefreshManager()
) : WorkshopContactRepository {

    private val refreshTrigger = MutableStateFlow(0)

    override fun getContactFlow(): Flow<Resource<WorkshopContact>> = flow {
        var hasData = false
        refreshTrigger.collect {
            if (!hasData) {
                emit(Resource.Loading)
            }
            val res = getContact()
            if (res is Resource.Success) {
                hasData = true
            }
            emit(res)
        }
    }

    override suspend fun getContact(): Resource<WorkshopContact> {
        val result = safeApiCall { api.getWorkshopContact() }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.toDomain())
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun updateContact(
        actor: Session,
        contact: WorkshopContact
    ): Resource<WorkshopContact> {
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCall { api.updateWorkshopContact(contact.toRequestDto()) }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.WORKSHOP_CONTACT)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    fun refresh() {
        refreshTrigger.value++
    }
}
