package com.gecesablon.app.ui.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.network.ApiErrorStringResolver
import com.gecesablon.app.core.util.ImageUploadRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.WelcomeSlide
import com.gecesablon.app.data.repository.WelcomeSlideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WelcomeSlidesManageUiState(
    val slides: List<WelcomeSlide> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSubmitting: Boolean = false,
    val loadError: String? = null,
    val errorMessage: String? = null,
    val slideToDelete: WelcomeSlide? = null,
    val showAddDialog: Boolean = false,
    val newSlideUri: String? = null,
    val newSlideTitle: String = "",
    val newSlideActive: Boolean = true,
    val addDialogError: String? = null
)

class WelcomeSlidesManageViewModel(
    private val repository: WelcomeSlideRepository,
    private val sessionStore: SessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeSlidesManageUiState())
    val uiState: StateFlow<WelcomeSlidesManageUiState> = _uiState.asStateFlow()

    init {
        observeSlides()
    }

    fun observeSlides(isRefresh: Boolean = false) {
        val hasData = _uiState.value.slides.isNotEmpty()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh || !hasData,
                    isRefreshing = isRefresh && hasData,
                    loadError = null
                )
            }
            val session = sessionStore.session.firstOrNull()
            if (session == null || (session.role != Role.ADMIN && session.role != Role.OWNER)) {
                _uiState.update { it.copy(isLoading = false, isRefreshing = false, loadError = "Akses ditolak.") }
                return@launch
            }
            repository.getAllSlidesFlow(session).collect { res ->
                when (res) {
                    is Resource.Loading -> {
                        if (!_uiState.value.isRefreshing) {
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }
                    is Resource.Success -> _uiState.update {
                        it.copy(slides = res.data, isLoading = false, isRefreshing = false, loadError = null)
                    }
                    is Resource.Error -> _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, loadError = res.message)
                    }
                }
            }
        }
    }

    fun openAddDialog() {
        _uiState.update {
            it.copy(
                showAddDialog = true,
                newSlideUri = null,
                newSlideTitle = "",
                newSlideActive = true,
                addDialogError = null
            )
        }
    }

    fun dismissAddDialog() {
        _uiState.update { it.copy(showAddDialog = false, addDialogError = null) }
    }

    fun onNewSlideImageSelected(uriString: String, mimeType: String?, sizeBytes: Long?) {
        val validationError = ImageUploadRules.validate(mimeType, sizeBytes)
        if (validationError != null) {
            _uiState.update {
                it.copy(addDialogError = ApiErrorStringResolver.resolveImageValidation(validationError))
            }
            return
        }
        _uiState.update { it.copy(newSlideUri = uriString, addDialogError = null) }
    }

    fun onNewSlideTitleChanged(title: String) {
        _uiState.update { it.copy(newSlideTitle = title.take(60), addDialogError = null) }
    }

    fun onNewSlideActiveChanged(active: Boolean) {
        _uiState.update { it.copy(newSlideActive = active) }
    }

    fun submitNewSlide() {
        val state = _uiState.value
        val uri = state.newSlideUri
        if (uri.isNullOrBlank()) {
            _uiState.update { it.copy(addDialogError = "Pilih gambar slide terlebih dahulu.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, addDialogError = null) }
            val session = sessionStore.session.firstOrNull() ?: return@launch
            when (val res = repository.addSlide(session, uri, state.newSlideTitle, state.newSlideActive)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, showAddDialog = false) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, addDialogError = res.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun toggleActive(slide: WelcomeSlide) {
        viewModelScope.launch {
            val session = sessionStore.session.firstOrNull() ?: return@launch
            when (val res = repository.updateSlide(session, slide.id, slide.judul, !slide.aktif)) {
                is Resource.Error -> _uiState.update { it.copy(errorMessage = res.message) }
                else -> Unit
            }
        }
    }

    fun moveUp(slide: WelcomeSlide) {
        val list = _uiState.value.slides.toMutableList()
        val idx = list.indexOfFirst { it.id == slide.id }
        if (idx <= 0) return
        list.add(idx - 1, list.removeAt(idx))
        reorder(list.map { it.id })
    }

    fun moveDown(slide: WelcomeSlide) {
        val list = _uiState.value.slides.toMutableList()
        val idx = list.indexOfFirst { it.id == slide.id }
        if (idx == -1 || idx >= list.lastIndex) return
        list.add(idx + 1, list.removeAt(idx))
        reorder(list.map { it.id })
    }

    private fun reorder(ids: List<String>) {
        viewModelScope.launch {
            val session = sessionStore.session.firstOrNull() ?: return@launch
            when (val res = repository.reorderSlides(session, ids)) {
                is Resource.Error -> _uiState.update { it.copy(errorMessage = res.message) }
                else -> Unit
            }
        }
    }

    fun requestDelete(slide: WelcomeSlide) {
        _uiState.update { it.copy(slideToDelete = slide) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(slideToDelete = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.slideToDelete ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(slideToDelete = null, isSubmitting = true) }
            val session = sessionStore.session.firstOrNull() ?: return@launch
            when (val res = repository.deleteSlide(session, target.id)) {
                is Resource.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                else -> _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    companion object {
        fun factory(
            repository: WelcomeSlideRepository,
            sessionStore: SessionStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WelcomeSlidesManageViewModel(repository, sessionStore) as T
            }
        }
    }
}
