package com.gecesablon.app.ui.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Category
import com.gecesablon.app.data.model.Product
import com.gecesablon.app.data.repository.CategoryRepository
import com.gecesablon.app.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State untuk layar Beranda Pelanggan.
 */
data class HomeCustomerUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val categories: List<Category> = emptyList(),
    val featuredProducts: List<Product> = emptyList(),
    val errorMessage: String? = null
)

/**
 * ViewModel untuk layar Beranda Pelanggan (HomeCustomerScreen).
 */
class HomeCustomerViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeCustomerUiState(isLoading = true))
    val uiState: StateFlow<HomeCustomerUiState> = _uiState.asStateFlow()

    init {
        observeCategories()
        loadFeaturedProducts(isRefresh = false)
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.getCategoriesWithActiveProductsFlow().collect { result ->
                if (result is Resource.Success) {
                    _uiState.update { it.copy(categories = result.data) }
                }
            }
        }
    }

    fun refresh(isPullRefresh: Boolean = true) {
        val hasData = _uiState.value.featuredProducts.isNotEmpty() || _uiState.value.categories.isNotEmpty()
        _uiState.update {
            it.copy(
                isLoading = !hasData || !isPullRefresh,
                isRefreshing = hasData && isPullRefresh,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            val catRes = categoryRepository.getCategoriesWithActiveProducts()
            val prodRes = productRepository.getProducts()
            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    isRefreshing = false,
                    categories = (catRes as? Resource.Success)?.data ?: current.categories,
                    featuredProducts = (prodRes as? Resource.Success)?.data ?: current.featuredProducts,
                    errorMessage = (prodRes as? Resource.Error)?.message
                )
            }
        }
    }

    fun loadFeaturedProducts(isRefresh: Boolean = false) {
        if (isRefresh) {
            refresh(isPullRefresh = true)
            return
        }
        val hasData = _uiState.value.featuredProducts.isNotEmpty()
        _uiState.update {
            it.copy(
                isLoading = !hasData,
                isRefreshing = hasData,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            productRepository.getActiveProductsStream().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                featuredProducts = result.data,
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
                    is Resource.Loading -> { /* no-op */ }
                }
            }
        }
    }

    companion object {
        fun factory(
            productRepository: ProductRepository,
            categoryRepository: CategoryRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeCustomerViewModel(productRepository, categoryRepository) as T
                }
            }
    }
}
