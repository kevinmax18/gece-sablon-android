package com.gecesablon.app.data.repository

import com.gecesablon.app.core.network.ApiErrorStringResolver
import com.gecesablon.app.core.network.MappedApiError
import com.gecesablon.app.core.network.safeApiCall
import com.gecesablon.app.core.network.safeApiCallUnit
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Category
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.remote.GeceRemoteApi
import com.gecesablon.app.data.remote.dto.CategoryRequestDto
import com.gecesablon.app.data.remote.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

/**
 * Implementasi CategoryRepository yang terhubung ke REST API Laravel GeCe Sablon.
 */
class RemoteCategoryRepository(
    private val api: GeceRemoteApi
) : CategoryRepository {

    private val refreshTrigger = MutableStateFlow(0)

    override fun semuaKategoriFlow(): Flow<Resource<List<Category>>> = flow {
        refreshTrigger.collect {
            emit(Resource.Loading)
            emit(getCategories())
        }
    }

    override suspend fun getCategories(): Resource<List<Category>> {
        val result = safeApiCall { api.getCategories(activeOnly = null) }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.map { it.toDomain() })
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun getCategoryById(id: String): Resource<Category> {
        return when (val result = getCategories()) {
            is Resource.Success -> {
                val found = result.data.find { it.id == id }
                if (found != null) {
                    Resource.Success(found)
                } else {
                    Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.NotFound))
                }
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override fun getCategoriesWithActiveProductsFlow(): Flow<Resource<List<Category>>> = flow {
        refreshTrigger.collect {
            emit(Resource.Loading)
            emit(getCategoriesWithActiveProducts())
        }
    }

    override suspend fun getCategoriesWithActiveProducts(): Resource<List<Category>> {
        val result = safeApiCall { api.getCategories(activeOnly = true) }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.map { it.toDomain() })
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun tambah(actor: Session, nama: String): Resource<Category> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCall { api.createCategory(CategoryRequestDto(nama = nama.trim())) }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun ubahNama(actor: Session, id: String, namaBaru: String): Resource<Category> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCall { api.updateCategory(id, CategoryRequestDto(nama = namaBaru.trim())) }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun hapus(actor: Session, id: String): Resource<Unit> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCallUnit { api.deleteCategory(id) }
        if (result is Resource.Success) {
            refreshTrigger.value++
        }
        return result
    }
}
