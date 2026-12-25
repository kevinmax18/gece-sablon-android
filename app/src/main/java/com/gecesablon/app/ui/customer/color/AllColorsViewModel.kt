package com.gecesablon.app.ui.customer.color

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.ProductColor
import com.gecesablon.app.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AllColorsUiState(
    val isLoading: Boolean = true,
    val colors: List<ProductColor> = emptyList(),
    val selectedColorId: String? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null
)

class AllColorsViewModel(
    private val productId: String,
    initialSelectedColorId: String?,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AllColorsUiState(selectedColorId = initialSelectedColorId)
    )
    val uiState: StateFlow<AllColorsUiState> = _uiState.asStateFlow()

    init {
        loadColors()
    }

    fun loadColors() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = productRepository.getProductById(productId)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            colors = res.data.daftarWarna,
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = res.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    companion object {
        fun factory(
            productId: String,
            initialSelectedColorId: String?,
            productRepository: ProductRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AllColorsViewModel(
                    productId = productId,
                    initialSelectedColorId = initialSelectedColorId,
                    productRepository = productRepository
                ) as T
            }
        }
    }
}
