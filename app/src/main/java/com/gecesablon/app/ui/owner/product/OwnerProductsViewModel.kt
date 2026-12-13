package com.gecesablon.app.ui.owner.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Category
import com.gecesablon.app.data.model.Product
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.repository.CategoryRepository
import com.gecesablon.app.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State untuk layar daftar produk Owner.
 */
data class OwnerProductsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOwner: Boolean = false,
    val allProducts: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val productToDelete: Product? = null,
    val isActionInProgress: Boolean = false
) {
    /**
     * Daftar produk yang telah disaring berdasarkan query pencarian dan kategori.
     */
    val filteredProducts: List<Product>
        get() {
            val trimmed = searchQuery.trim()
            return allProducts.filter { prod ->
                val matchCategory = selectedCategoryId == null || prod.categoryId == selectedCategoryId
                val matchQuery = trimmed.isEmpty() ||
                    prod.nama.contains(trimmed, ignoreCase = true) ||
                    prod.bahan.contains(trimmed, ignoreCase = true)
                matchCategory && matchQuery
            }
        }
}

/**
 * ViewModel untuk mengelola katalog produk pada sisi Owner:
 * memantau daftar produk, pencarian, filter kategori, sakelar aktif/nonaktif, dan penghapusan produk.
 */
class OwnerProductsViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val sessionStore: SessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerProductsUiState())
    val uiState: StateFlow<OwnerProductsUiState> = _uiState.asStateFlow()

    init {
        loadAndObserveCategories()
        loadAndObserveProducts()
    }

    private suspend fun getStaffSession(): Session? {
        val session = sessionStore.session.firstOrNull()
        return if (session != null && (session.role == Role.OWNER || session.role == Role.ADMIN)) session else null
    }

    private fun loadAndObserveCategories() {
        viewModelScope.launch {
            categoryRepository.semuaKategoriFlow().collect { res ->
                if (res is Resource.Success) {
                    _uiState.update { it.copy(categories = res.data) }
                }
            }
        }
    }

    /**
     * Memuat dan mengamati seluruh produk secara reaktif.
     */
    fun loadAndObserveProducts(isRefresh: Boolean = false) {
        val hasData = _uiState.value.allProducts.isNotEmpty()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh || !hasData,
                    isRefreshing = isRefresh && hasData,
                    errorMessage = null
                )
            }
            val session = getStaffSession()
            if (session == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = "Akses ditolak. Fitur ini hanya untuk staf."
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(isOwner = session.role == Role.OWNER) }

            productRepository.semuaProdukFlow(session).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                allProducts = result.data,
                                errorMessage = null
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                errorMessage = result.message
                            )
                        }
                    }
                    is Resource.Loading -> Unit
                }
            }
        }
    }

    fun refresh() {
        val hasData = _uiState.value.allProducts.isNotEmpty()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !hasData,
                    isRefreshing = hasData,
                    errorMessage = null
                )
            }
            val session = getStaffSession()
            if (session == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = "Akses ditolak. Fitur ini hanya untuk staf."
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(isOwner = session.role == Role.OWNER) }
            val catRes = categoryRepository.getCategories()
            val prodRes = productRepository.semuaProduk(session)
            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    isRefreshing = false,
                    categories = (catRes as? Resource.Success)?.data ?: current.categories,
                    allProducts = (prodRes as? Resource.Success)?.data ?: current.allProducts,
                    errorMessage = (prodRes as? Resource.Error)?.message
                )
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelected(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun toggleProductStatus(product: Product) {
        toggleProductActive(product, !product.aktif)
    }

    fun toggleProductActive(product: Product, newActive: Boolean) {
        viewModelScope.launch {
            val session = getStaffSession() ?: return@launch
            _uiState.update { it.copy(isActionInProgress = true) }
            when (val res = productRepository.setAktif(session, product.id, newActive)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            successMessage = if (newActive) "Produk berhasil diaktifkan" else "Produk berhasil dinonaktifkan"
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            errorMessage = res.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun requestDeleteProduct(product: Product) {
        showDeleteConfirmation(product)
    }

    fun showDeleteConfirmation(product: Product) {
        _uiState.update { it.copy(productToDelete = product) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(productToDelete = null) }
    }

    fun executeDeleteProduct() {
        deleteConfirmedProduct()
    }

    fun deleteConfirmedProduct() {
        val target = _uiState.value.productToDelete ?: return
        viewModelScope.launch {
            val session = getStaffSession() ?: return@launch
            if (session.role != Role.OWNER) return@launch
            _uiState.update { it.copy(isActionInProgress = true, productToDelete = null) }
            when (val res = productRepository.hapus(session, target.id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            successMessage = "Produk '${target.nama}' berhasil dihapus."
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            errorMessage = res.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun clearFeedback() {
        clearMessages()
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun factory(
            productRepository: ProductRepository,
            categoryRepository: CategoryRepository,
            sessionStore: SessionStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                OwnerProductsViewModel(productRepository, categoryRepository, sessionStore) as T
        }
    }
}
