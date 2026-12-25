package com.gecesablon.app.ui.owner.printsize

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.R
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.util.PrintSizeRules
import com.gecesablon.app.core.util.PrintSizeValidationError
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.PrintSize
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.repository.PrintSizeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OwnerPrintSizesUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isActionInProgress: Boolean = false,
    val items: List<PrintSize> = emptyList(),
    val errorMessage: String? = null,
    @StringRes val successMessageRes: Int? = null,

    // Dialog tambah / ubah
    val showFormDialog: Boolean = false,
    val editingItem: PrintSize? = null,
    val formNama: String = "",
    val formKeterangan: String = "",
    val formAktif: Boolean = true,
    @StringRes val formNamaErrorRes: Int? = null,
    @StringRes val formKeteranganErrorRes: Int? = null,

    // Dialog konfirmasi hapus
    val itemToDelete: PrintSize? = null
)

class OwnerPrintSizesViewModel(
    private val printSizeRepository: PrintSizeRepository,
    private val sessionStore: SessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerPrintSizesUiState())
    val uiState: StateFlow<OwnerPrintSizesUiState> = _uiState.asStateFlow()

    init {
        loadPrintSizes()
    }

    private suspend fun getOwnerSession(): Session? {
        val session = sessionStore.session.firstOrNull() ?: return null
        return if (session.role == Role.OWNER) session else null
    }

    fun loadPrintSizes(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh && it.items.isEmpty(),
                    isRefreshing = isRefresh,
                    errorMessage = null
                )
            }
            val actor = getOwnerSession()
            if (actor == null) {
                _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, errorMessage = "Akses ditolak.")
                }
                return@launch
            }
            when (val res = printSizeRepository.getOwnerPrintSizes(actor)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            items = PrintSizeRules.sortOrdered(res.data),
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = res.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun openAddDialog() {
        _uiState.update {
            it.copy(
                showFormDialog = true,
                editingItem = null,
                formNama = "",
                formKeterangan = "",
                formAktif = true,
                formNamaErrorRes = null,
                formKeteranganErrorRes = null
            )
        }
    }

    fun openEditDialog(item: PrintSize) {
        _uiState.update {
            it.copy(
                showFormDialog = true,
                editingItem = item,
                formNama = item.nama,
                formKeterangan = item.keterangan,
                formAktif = item.aktif,
                formNamaErrorRes = null,
                formKeteranganErrorRes = null
            )
        }
    }

    fun dismissFormDialog() {
        _uiState.update { it.copy(showFormDialog = false, editingItem = null) }
    }

    fun onFormNamaChanged(value: String) {
        _uiState.update { it.copy(formNama = value.take(60), formNamaErrorRes = null) }
    }

    fun onFormKeteranganChanged(value: String) {
        _uiState.update { it.copy(formKeterangan = value.take(160), formKeteranganErrorRes = null) }
    }

    fun onFormAktifChanged(value: Boolean) {
        _uiState.update { it.copy(formAktif = value) }
    }

    fun submitForm() {
        val current = _uiState.value
        val nameErr = when (PrintSizeRules.validateName(current.formNama)) {
            PrintSizeValidationError.NAME_REQUIRED -> R.string.owner_print_sizes_err_name_required
            PrintSizeValidationError.NAME_TOO_SHORT -> R.string.owner_print_sizes_err_name_short
            PrintSizeValidationError.NAME_TOO_LONG -> R.string.owner_print_sizes_err_name_long
            else -> null
        }
        val descErr = if (PrintSizeRules.validateDescription(current.formKeterangan) != null) {
            R.string.owner_print_sizes_err_desc_long
        } else null

        if (nameErr != null || descErr != null) {
            _uiState.update { it.copy(formNamaErrorRes = nameErr, formKeteranganErrorRes = descErr) }
            return
        }

        viewModelScope.launch {
            val actor = getOwnerSession() ?: return@launch
            _uiState.update { it.copy(isActionInProgress = true, errorMessage = null) }
            val editing = current.editingItem
            val result = if (editing == null) {
                printSizeRepository.createPrintSize(
                    actor = actor,
                    nama = current.formNama,
                    keterangan = current.formKeterangan,
                    aktif = current.formAktif
                )
            } else {
                printSizeRepository.updatePrintSize(
                    actor = actor,
                    id = editing.id,
                    nama = current.formNama,
                    keterangan = current.formKeterangan,
                    aktif = current.formAktif
                )
            }
            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            showFormDialog = false,
                            editingItem = null,
                            successMessageRes = R.string.owner_print_sizes_saved
                        )
                    }
                    loadPrintSizes(isRefresh = true)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            errorMessage = result.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun toggleActive(item: PrintSize) {
        viewModelScope.launch {
            val actor = getOwnerSession() ?: return@launch
            _uiState.update { it.copy(isActionInProgress = true, errorMessage = null) }
            val result = printSizeRepository.updatePrintSize(
                actor = actor,
                id = item.id,
                nama = item.nama,
                keterangan = item.keterangan,
                aktif = !item.aktif
            )
            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            successMessageRes = R.string.owner_print_sizes_saved
                        )
                    }
                    loadPrintSizes(isRefresh = true)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            errorMessage = result.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun moveItem(itemId: String, direction: Int) {
        val currentList = _uiState.value.items.toMutableList()
        val index = currentList.indexOfFirst { it.id == itemId }
        val targetIndex = index + direction
        if (index == -1 || targetIndex !in currentList.indices) return

        val moved = currentList.removeAt(index)
        currentList.add(targetIndex, moved)
        val reorderedIds = currentList.map { it.id }

        viewModelScope.launch {
            val actor = getOwnerSession() ?: return@launch
            _uiState.update { it.copy(isActionInProgress = true, errorMessage = null) }
            when (val res = printSizeRepository.reorderPrintSizes(actor, reorderedIds)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            items = PrintSizeRules.sortOrdered(res.data),
                            successMessageRes = R.string.owner_print_sizes_reordered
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

    fun openDeleteDialog(item: PrintSize) {
        _uiState.update { it.copy(itemToDelete = item) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(itemToDelete = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.itemToDelete ?: return
        viewModelScope.launch {
            val actor = getOwnerSession() ?: return@launch
            _uiState.update { it.copy(isActionInProgress = true, errorMessage = null) }
            when (val res = printSizeRepository.deletePrintSize(actor, target.id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            itemToDelete = null,
                            successMessageRes = R.string.owner_print_sizes_deleted
                        )
                    }
                    loadPrintSizes(isRefresh = true)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            itemToDelete = null,
                            errorMessage = res.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessageRes = null) }
    }

    companion object {
        fun factory(
            printSizeRepository: PrintSizeRepository,
            sessionStore: SessionStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OwnerPrintSizesViewModel(
                    printSizeRepository = printSizeRepository,
                    sessionStore = sessionStore
                ) as T
            }
        }
    }
}
