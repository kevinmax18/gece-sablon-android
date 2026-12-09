package com.gecesablon.app.data.repository

import com.gecesablon.app.core.network.ApiErrorStringResolver
import com.gecesablon.app.core.network.MappedApiError
import com.gecesablon.app.core.network.safeApiCall
import com.gecesablon.app.core.network.safeApiCallUnit
import com.gecesablon.app.core.util.CategoryColorRules
import com.gecesablon.app.core.util.DataRefreshManager
import com.gecesablon.app.core.util.DataSourceKey
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.core.util.SizeRules
import com.gecesablon.app.data.model.Category
import com.gecesablon.app.data.model.CategoryColor
import com.gecesablon.app.data.model.CategorySize
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.remote.GeceRemoteApi
import com.gecesablon.app.data.remote.dto.CategoryColorRequestDto
import com.gecesablon.app.data.remote.dto.CategoryRequestDto
import com.gecesablon.app.data.remote.dto.CategorySizeRequestDto
import com.gecesablon.app.data.remote.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

/**
 * Implementasi CategoryRepository yang terhubung ke REST API Laravel GeCe Sablon.
 */
class RemoteCategoryRepository(
    private val api: GeceRemoteApi,
    private val dataRefreshManager: DataRefreshManager = DataRefreshManager()
) : CategoryRepository {

    private val refreshTrigger = MutableStateFlow(0)

    override fun semuaKategoriFlow(): Flow<Resource<List<Category>>> = flow {
        var hasData = false
        refreshTrigger.collect {
            if (!hasData) {
                emit(Resource.Loading)
            }
            val res = getCategories()
            if (res is Resource.Success) {
                hasData = true
            }
            emit(res)
        }
    }

    override suspend fun getCategories(): Resource<List<Category>> {
        val result = safeApiCall { api.getCategories(activeOnly = null) }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.map { it.toDomain() })
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun getCategoryById(id: String): Resource<Category> {
        val result = safeApiCall { api.getCategoryById(id) }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.toDomain())
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override fun getCategoriesWithActiveProductsFlow(): Flow<Resource<List<Category>>> = flow {
        var hasData = false
        refreshTrigger.collect {
            if (!hasData) {
                emit(Resource.Loading)
            }
            val res = getCategoriesWithActiveProducts()
            if (res is Resource.Success) {
                hasData = true
            }
            emit(res)
        }
    }

    override suspend fun getCategoriesWithActiveProducts(): Resource<List<Category>> {
        val result = safeApiCall { api.getCategories(activeOnly = true) }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.map { it.toDomain() })
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun tambah(
        actor: Session,
        nama: String,
        catatanUkuran: String?
    ): Resource<Category> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val cleanNote = catatanUkuran?.trim()?.ifEmpty { null }
        val result = safeApiCall {
            api.createCategory(CategoryRequestDto(nama = nama.trim(), catatanUkuran = cleanNote))
        }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.CATEGORIES, DataSourceKey.PRODUCTS)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun ubahNama(
        actor: Session,
        id: String,
        namaBaru: String,
        catatanUkuran: String?
    ): Resource<Category> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val cleanNote = catatanUkuran?.trim()?.ifEmpty { null }
        val result = safeApiCall {
            api.updateCategory(id, CategoryRequestDto(nama = namaBaru.trim(), catatanUkuran = cleanNote))
        }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.CATEGORIES, DataSourceKey.PRODUCTS)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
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
            dataRefreshManager.markStale(DataSourceKey.CATEGORIES, DataSourceKey.PRODUCTS)
        }
        return result
    }

    override suspend fun tambahWarna(
        actor: Session,
        categoryId: String,
        nama: String,
        hex: String
    ): Resource<CategoryColor> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val normalizedHex = CategoryColorRules.normalizeHex(hex)
            ?: return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.ValidationFailed(listOf("hex"))))
        val result = safeApiCall {
            api.createCategoryColor(categoryId, CategoryColorRequestDto(nama = nama.trim(), hex = normalizedHex))
        }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.CATEGORIES, DataSourceKey.PRODUCTS)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun ubahWarna(
        actor: Session,
        categoryId: String,
        colorId: String,
        nama: String,
        hex: String
    ): Resource<CategoryColor> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val normalizedHex = CategoryColorRules.normalizeHex(hex)
            ?: return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.ValidationFailed(listOf("hex"))))
        val result = safeApiCall {
            api.updateCategoryColor(categoryId, colorId, CategoryColorRequestDto(nama = nama.trim(), hex = normalizedHex))
        }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.CATEGORIES, DataSourceKey.PRODUCTS)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun hapusWarna(
        actor: Session,
        categoryId: String,
        colorId: String
    ): Resource<Unit> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCallUnit { api.deleteCategoryColor(categoryId, colorId) }
        if (result is Resource.Success) {
            refreshTrigger.value++
            dataRefreshManager.markStale(DataSourceKey.CATEGORIES, DataSourceKey.PRODUCTS)
        }
        return result
    }

    override suspend fun tambahUkuran(
        actor: Session,
        categoryId: String,
        label: String,
        lebarBadan: Int,
        panjangBadan: Int,
        lenganPendek: Int?,
        lenganPanjang: Int?,
        lebarBawah: Int?
    ): Resource<CategorySize> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val normalizedLabel = SizeRules.normalizeLabel(label)
        if (!SizeRules.isValidLabel(normalizedLabel)) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.ValidationFailed(listOf("label"))))
        }
        val result = safeApiCall {
            api.createCategorySize(
                categoryId,
                CategorySizeRequestDto(
                    label = normalizedLabel,
                    lebarBadan = lebarBadan,
                    panjangBadan = panjangBadan,
                    lenganPendek = lenganPendek,
                    lenganPanjang = lenganPanjang,
                    lebarBawah = lebarBawah
                )
            )
        }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.CATEGORIES, DataSourceKey.PRODUCTS)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun ubahUkuran(
        actor: Session,
        categoryId: String,
        sizeId: String,
        label: String,
        lebarBadan: Int,
        panjangBadan: Int,
        lenganPendek: Int?,
        lenganPanjang: Int?,
        lebarBawah: Int?
    ): Resource<CategorySize> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val normalizedLabel = SizeRules.normalizeLabel(label)
        if (!SizeRules.isValidLabel(normalizedLabel)) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.ValidationFailed(listOf("label"))))
        }
        val result = safeApiCall {
            api.updateCategorySize(
                categoryId,
                sizeId,
                CategorySizeRequestDto(
                    label = normalizedLabel,
                    lebarBadan = lebarBadan,
                    panjangBadan = panjangBadan,
                    lenganPendek = lenganPendek,
                    lenganPanjang = lenganPanjang,
                    lebarBawah = lebarBawah
                )
            )
        }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.CATEGORIES, DataSourceKey.PRODUCTS)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun hapusUkuran(
        actor: Session,
        categoryId: String,
        sizeId: String
    ): Resource<Unit> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCallUnit { api.deleteCategorySize(categoryId, sizeId) }
        if (result is Resource.Success) {
            refreshTrigger.value++
            dataRefreshManager.markStale(DataSourceKey.CATEGORIES, DataSourceKey.PRODUCTS)
        }
        return result
    }
}
