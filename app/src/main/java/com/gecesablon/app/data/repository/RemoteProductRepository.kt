package com.gecesablon.app.data.repository

import android.content.Context
import com.gecesablon.app.core.network.ApiErrorStringResolver
import com.gecesablon.app.core.network.MappedApiError
import com.gecesablon.app.core.network.MultipartImageHelper
import com.gecesablon.app.core.network.safeApiCall
import com.gecesablon.app.core.network.safeApiCallUnit
import com.gecesablon.app.core.util.DataRefreshManager
import com.gecesablon.app.core.util.DataSourceKey
import com.gecesablon.app.core.util.ImageUrlHelper
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Product
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.remote.GeceRemoteApi
import com.gecesablon.app.data.remote.dto.ProductMaterialRequestDto
import com.gecesablon.app.data.remote.dto.ProductRequestDto
import com.gecesablon.app.data.remote.dto.ProductSizeSelectionRequestDto
import com.gecesablon.app.data.remote.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

/**
 * Implementasi ProductRepository yang terhubung ke REST API Laravel GeCe Sablon.
 */
class RemoteProductRepository(
    private val api: GeceRemoteApi,
    private val context: Context,
    private val dataRefreshManager: DataRefreshManager = DataRefreshManager()
) : ProductRepository {

    private val refreshTrigger = MutableStateFlow(0)

    override fun getActiveProductsStream(): Flow<Resource<List<Product>>> = flow {
        var hasData = false
        refreshTrigger.collect {
            if (!hasData) {
                emit(Resource.Loading)
            }
            val res = getProducts()
            if (res is Resource.Success) {
                hasData = true
            }
            emit(res)
        }
    }

    override suspend fun getProducts(): Resource<List<Product>> {
        val result = safeApiCall { api.getProducts() }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.map { it.toDomain() })
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun getProductById(id: String): Resource<Product> {
        val result = safeApiCall { api.getProductById(id) }
        return when (result) {
            is Resource.Success -> {
                val domain = result.data.toDomain()
                if (domain.aktif) {
                    Resource.Success(domain)
                } else {
                    Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.NotFound))
                }
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun searchProducts(query: String, categoryId: String?): Resource<List<Product>> {
        val searchQuery = query.trim().ifEmpty { null }
        val categoryFilter = categoryId?.trim()?.ifEmpty { null }
        val result = safeApiCall { api.getProducts(search = searchQuery, categoryId = categoryFilter) }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.map { it.toDomain() })
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override fun semuaProdukFlow(actor: Session): Flow<Resource<List<Product>>> = flow {
        var hasData = false
        refreshTrigger.collect {
            if (!hasData) {
                emit(Resource.Loading)
            }
            val res = semuaProduk(actor)
            if (res is Resource.Success) {
                hasData = true
            }
            emit(res)
        }
    }

    private val staffRoles = setOf(Role.ADMIN, Role.OWNER)

    override suspend fun semuaProduk(actor: Session): Resource<List<Product>> {
        if (actor.role !in staffRoles) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCall { api.getStaffProducts() }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.map { it.toDomain() })
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun getProductByIdForOwner(id: String, actor: Session): Resource<Product> {
        if (actor.role !in staffRoles) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCall { api.getProductById(id) }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.toDomain())
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun tambah(actor: Session, product: Product): Resource<Product> {
        if (actor.role !in staffRoles) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val categoryIntId = product.categoryId.toIntOrNull()
            ?: return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.ValidationFailed(listOf("category_id"))))
        val req = buildProductRequest(product, categoryIntId)
        val result = safeApiCall { api.createProduct(req) }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.PRODUCTS, DataSourceKey.CATEGORIES)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun ubah(actor: Session, product: Product): Resource<Product> {
        if (actor.role !in staffRoles) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val categoryIntId = product.categoryId.toIntOrNull()
            ?: return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.ValidationFailed(listOf("category_id"))))
        val req = buildProductRequest(product, categoryIntId)
        val result = safeApiCall { api.updateProduct(product.id, req) }
        return when (result) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.PRODUCTS, DataSourceKey.CATEGORIES)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun setAktif(actor: Session, productId: String, aktif: Boolean): Resource<Product> {
        if (actor.role !in staffRoles) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val current = getProductByIdForOwner(productId, actor)
        if (current !is Resource.Success) {
            return Resource.Error((current as? Resource.Error)?.message ?: ApiErrorStringResolver.resolve(MappedApiError.NotFound))
        }
        return ubah(actor, current.data.copy(aktif = aktif))
    }

    override suspend fun hapus(actor: Session, productId: String): Resource<Unit> {
        if (actor.role != Role.OWNER) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val result = safeApiCallUnit { api.deleteProduct(productId) }
        if (result is Resource.Success) {
            refreshTrigger.value++
            dataRefreshManager.markStale(DataSourceKey.PRODUCTS, DataSourceKey.CATEGORIES)
        }
        return result
    }

    override suspend fun uploadGambar(
        actor: Session,
        productId: String,
        imageUriString: String
    ): Resource<Product> {
        if (actor.role !in staffRoles) {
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
        val uploadResult = safeApiCall { api.uploadProductImage(productId, imagePart) }
        return when (uploadResult) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.PRODUCTS, DataSourceKey.CATEGORIES)
                val refreshed = getProductByIdForOwner(productId, actor)
                if (refreshed is Resource.Success) {
                    refreshed
                } else {
                    Resource.Success(
                        Product(
                            id = productId,
                            nama = "",
                            categoryId = "",
                            bahan = "",
                            deskripsi = "",
                            hargaDasar = 0L,
                            gambarUrl = ImageUrlHelper.resolveImageUrl(uploadResult.data.imagePath)
                        )
                    )
                }
            }
            is Resource.Error -> Resource.Error(uploadResult.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun hapusGambar(actor: Session, productId: String): Resource<Product> {
        if (actor.role !in staffRoles) {
            return Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Forbidden))
        }
        val deleteResult = safeApiCallUnit { api.deleteProductImage(productId) }
        return when (deleteResult) {
            is Resource.Success -> {
                refreshTrigger.value++
                dataRefreshManager.markStale(DataSourceKey.PRODUCTS, DataSourceKey.CATEGORIES)
                val refreshed = getProductByIdForOwner(productId, actor)
                if (refreshed is Resource.Success) {
                    refreshed
                } else {
                    Resource.Success(
                        Product(
                            id = productId,
                            nama = "",
                            categoryId = "",
                            bahan = "",
                            deskripsi = "",
                            hargaDasar = 0L,
                            gambarUrl = null
                        )
                    )
                }
            }
            is Resource.Error -> Resource.Error(deleteResult.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    private fun buildProductRequest(product: Product, categoryIntId: Int): ProductRequestDto {
        return ProductRequestDto(
            name = product.nama,
            categoryId = categoryIntId,
            material = product.bahan.ifBlank { null },
            description = product.deskripsi.ifBlank { null },
            imagePath = null,
            basePrice = product.hargaDasar,
            isActive = product.aktif,
            materials = product.daftarBahan.map {
                ProductMaterialRequestDto(
                    name = it.nama,
                    extraPrice = it.tambahanHarga,
                    isDefault = it.isDefault
                )
            },
            colorIds = product.daftarWarna.mapNotNull { it.id.toIntOrNull() },
            sizes = product.daftarUkuran.mapNotNull { size ->
                size.id.toIntOrNull()?.let { sizeId ->
                    ProductSizeSelectionRequestDto(
                        sizeId = sizeId,
                        extraPrice = size.tambahanHarga
                    )
                }
            }
        )
    }
}
