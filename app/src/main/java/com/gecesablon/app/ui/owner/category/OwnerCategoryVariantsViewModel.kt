package com.gecesablon.app.ui.owner.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.util.CategoryColorRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.core.util.SizeRules
import com.gecesablon.app.data.model.Category
import com.gecesablon.app.data.model.CategoryColor
import com.gecesablon.app.data.model.CategorySize
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OwnerCategoryVariantsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val category: Category? = null,
    val selectedTab: Int = 0, // 0 = Warna, 1 = Ukuran
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val isActionInProgress: Boolean = false,

    // Dialog Warna
    val showColorDialog: Boolean = false,
    val editingColor: CategoryColor? = null,
    val colorNameInput: String = "",
    val colorHexInput: String = "#111111",
    val colorNameError: String? = null,
    val colorHexError: String? = null,
    val colorToDelete: CategoryColor? = null,

    // Dialog Ukuran
    val showSizeDialog: Boolean = false,
    val editingSize: CategorySize? = null,
    val sizeLabelInput: String = "",
    val sizeLebarBadanInput: String = "",
    val sizePanjangBadanInput: String = "",
    val sizeLenganPendekInput: String = "",
    val sizeLenganPanjangInput: String = "",
    val sizeLebarBawahInput: String = "",
    val sizeLabelError: String? = null,
    val sizeLebarBadanError: String? = null,
    val sizePanjangBadanError: String? = null,
    val sizeLenganPendekError: String? = null,
    val sizeLenganPanjangError: String? = null,
    val sizeLebarBawahError: String? = null,
    val sizeToDelete: CategorySize? = null
)

class OwnerCategoryVariantsViewModel(
    private val categoryRepository: CategoryRepository,
    private val sessionStore: SessionStore,
    private val categoryId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerCategoryVariantsUiState())
    val uiState: StateFlow<OwnerCategoryVariantsUiState> = _uiState.asStateFlow()

    init {
        loadCategory()
    }

    private suspend fun getOwnerSession(): Session? {
        val session = sessionStore.session.firstOrNull()
        return if (session != null && session.role == Role.OWNER) session else null
    }

    fun loadCategory(isRefresh: Boolean = false) {
        val hasData = _uiState.value.category != null
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh || !hasData,
                    isRefreshing = isRefresh && hasData,
                    errorMessage = null
                )
            }
            when (val res = categoryRepository.getCategoryById(categoryId)) {
                is Resource.Success -> {
                    val sortedSizes = res.data.sizes.sortedBy { SizeRules.sortOrder(it.label) }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            category = res.data.copy(sizes = sortedSizes),
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = res.message)
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    // =========================================================================
    // Warna Kategori
    // =========================================================================

    fun openAddColorDialog() {
        _uiState.update {
            it.copy(
                showColorDialog = true,
                editingColor = null,
                colorNameInput = "",
                colorHexInput = "#111111",
                colorNameError = null,
                colorHexError = null
            )
        }
    }

    fun openEditColorDialog(color: CategoryColor) {
        _uiState.update {
            it.copy(
                showColorDialog = true,
                editingColor = color,
                colorNameInput = color.nama,
                colorHexInput = color.hex,
                colorNameError = null,
                colorHexError = null
            )
        }
    }

    fun dismissColorDialog() {
        _uiState.update { it.copy(showColorDialog = false, editingColor = null) }
    }

    fun onColorNameChanged(value: String) {
        _uiState.update { it.copy(colorNameInput = value, colorNameError = null) }
    }

    fun onColorHexChanged(value: String) {
        _uiState.update { it.copy(colorHexInput = value, colorHexError = null) }
    }

    fun onPresetColorSelected(nama: String, hex: String) {
        _uiState.update {
            it.copy(
                colorNameInput = nama,
                colorHexInput = hex,
                colorNameError = null,
                colorHexError = null
            )
        }
    }

    fun submitColorForm(invalidNameMsg: String, duplicateNameMsg: String, invalidHexMsg: String) {
        val state = _uiState.value
        val name = state.colorNameInput.trim()
        val hexNorm = CategoryColorRules.normalizeHex(state.colorHexInput)
        val existingNames = state.category?.colors
            ?.filter { it.id != state.editingColor?.id }
            ?.map { it.nama }
            .orEmpty()

        val nameErr = when {
            !CategoryColorRules.isValidName(name) -> invalidNameMsg
            !CategoryColorRules.isUniqueName(name, existingNames) -> duplicateNameMsg
            else -> null
        }
        val hexErr = if (hexNorm == null) invalidHexMsg else null

        if (nameErr != null || hexErr != null) {
            _uiState.update { it.copy(colorNameError = nameErr, colorHexError = hexErr) }
            return
        }

        viewModelScope.launch {
            val session = getOwnerSession() ?: return@launch
            _uiState.update { it.copy(isActionInProgress = true) }
            val editing = state.editingColor
            val res = if (editing != null) {
                categoryRepository.ubahWarna(session, categoryId, editing.id, name, hexNorm!!)
            } else {
                categoryRepository.tambahWarna(session, categoryId, name, hexNorm!!)
            }
            when (res) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isActionInProgress = false, showColorDialog = false) }
                    loadCategory()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isActionInProgress = false, colorNameError = res.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun openDeleteColorDialog(color: CategoryColor) {
        _uiState.update { it.copy(colorToDelete = color) }
    }

    fun dismissDeleteColorDialog() {
        _uiState.update { it.copy(colorToDelete = null) }
    }

    fun confirmDeleteColor() {
        val target = _uiState.value.colorToDelete ?: return
        viewModelScope.launch {
            val session = getOwnerSession() ?: return@launch
            _uiState.update { it.copy(isActionInProgress = true) }
            when (val res = categoryRepository.hapusWarna(session, categoryId, target.id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isActionInProgress = false, colorToDelete = null) }
                    loadCategory()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isActionInProgress = false, colorToDelete = null, actionMessage = res.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    // =========================================================================
    // Ukuran Kategori
    // =========================================================================

    fun availableLabelsForAdd(): List<String> {
        val used = _uiState.value.category?.sizes?.map { SizeRules.normalizeLabel(it.label) }?.toSet().orEmpty()
        return SizeRules.ALLOWED_LABELS.filter { it !in used }
    }

    fun availableLabelsForEdit(currentLabel: String): List<String> {
        val normCurrent = SizeRules.normalizeLabel(currentLabel)
        val used = _uiState.value.category?.sizes?.map { SizeRules.normalizeLabel(it.label) }?.toSet().orEmpty()
        return SizeRules.ALLOWED_LABELS.filter { it == normCurrent || it !in used }
    }

    fun openAddSizeDialog() {
        val firstAvailable = availableLabelsForAdd().firstOrNull() ?: return
        _uiState.update {
            it.copy(
                showSizeDialog = true,
                editingSize = null,
                sizeLabelInput = firstAvailable,
                sizeLebarBadanInput = "",
                sizePanjangBadanInput = "",
                sizeLenganPendekInput = "",
                sizeLenganPanjangInput = "",
                sizeLebarBawahInput = "",
                sizeLabelError = null,
                sizeLebarBadanError = null,
                sizePanjangBadanError = null,
                sizeLenganPendekError = null,
                sizeLenganPanjangError = null,
                sizeLebarBawahError = null
            )
        }
    }

    fun openEditSizeDialog(size: CategorySize) {
        _uiState.update {
            it.copy(
                showSizeDialog = true,
                editingSize = size,
                sizeLabelInput = size.label,
                sizeLebarBadanInput = size.lebarBadan?.toString() ?: "",
                sizePanjangBadanInput = size.panjangBadan?.toString() ?: "",
                sizeLenganPendekInput = size.lenganPendek?.toString() ?: "",
                sizeLenganPanjangInput = size.lenganPanjang?.toString() ?: "",
                sizeLebarBawahInput = size.lebarBawah?.toString() ?: "",
                sizeLabelError = null,
                sizeLebarBadanError = null,
                sizePanjangBadanError = null,
                sizeLenganPendekError = null,
                sizeLenganPanjangError = null,
                sizeLebarBawahError = null
            )
        }
    }

    fun dismissSizeDialog() {
        _uiState.update { it.copy(showSizeDialog = false, editingSize = null) }
    }

    fun onSizeLabelSelected(label: String) {
        _uiState.update { it.copy(sizeLabelInput = label, sizeLabelError = null) }
    }

    fun onSizeLebarBadanChanged(v: String) {
        _uiState.update { it.copy(sizeLebarBadanInput = v.filter { ch -> ch.isDigit() }, sizeLebarBadanError = null) }
    }

    fun onSizePanjangBadanChanged(v: String) {
        _uiState.update { it.copy(sizePanjangBadanInput = v.filter { ch -> ch.isDigit() }, sizePanjangBadanError = null) }
    }

    fun onSizeLenganPendekChanged(v: String) {
        _uiState.update { it.copy(sizeLenganPendekInput = v.filter { ch -> ch.isDigit() }, sizeLenganPendekError = null) }
    }

    fun onSizeLenganPanjangChanged(v: String) {
        _uiState.update { it.copy(sizeLenganPanjangInput = v.filter { ch -> ch.isDigit() }, sizeLenganPanjangError = null) }
    }

    fun onSizeLebarBawahChanged(v: String) {
        _uiState.update { it.copy(sizeLebarBawahInput = v.filter { ch -> ch.isDigit() }, sizeLebarBawahError = null) }
    }

    fun submitSizeForm(requiredErrMsg: String, rangeErrMsg: String) {
        val state = _uiState.value
        val lb = state.sizeLebarBadanInput.toIntOrNull()
        val pb = state.sizePanjangBadanInput.toIntOrNull()
        val lp = state.sizeLenganPendekInput.takeIf { it.isNotBlank() }?.toIntOrNull()
        val lpj = state.sizeLenganPanjangInput.takeIf { it.isNotBlank() }?.toIntOrNull()
        val lbb = state.sizeLebarBawahInput.takeIf { it.isNotBlank() }?.toIntOrNull()

        val lbErr = when {
            lb == null -> requiredErrMsg
            !SizeRules.isValidMeasurement(lb) -> rangeErrMsg
            else -> null
        }
        val pbErr = when {
            pb == null -> requiredErrMsg
            !SizeRules.isValidMeasurement(pb) -> rangeErrMsg
            else -> null
        }
        val lpErr = if (state.sizeLenganPendekInput.isNotBlank() && (lp == null || !SizeRules.isValidMeasurement(lp))) rangeErrMsg else null
        val lpjErr = if (state.sizeLenganPanjangInput.isNotBlank() && (lpj == null || !SizeRules.isValidMeasurement(lpj))) rangeErrMsg else null
        val lbbErr = if (state.sizeLebarBawahInput.isNotBlank() && (lbb == null || !SizeRules.isValidMeasurement(lbb))) rangeErrMsg else null

        if (lbErr != null || pbErr != null || lpErr != null || lpjErr != null || lbbErr != null) {
            _uiState.update {
                it.copy(
                    sizeLebarBadanError = lbErr,
                    sizePanjangBadanError = pbErr,
                    sizeLenganPendekError = lpErr,
                    sizeLenganPanjangError = lpjErr,
                    sizeLebarBawahError = lbbErr
                )
            }
            return
        }

        viewModelScope.launch {
            val session = getOwnerSession() ?: return@launch
            _uiState.update { it.copy(isActionInProgress = true) }
            val editing = state.editingSize
            val res = if (editing != null) {
                categoryRepository.ubahUkuran(
                    actor = session,
                    categoryId = categoryId,
                    sizeId = editing.id,
                    label = state.sizeLabelInput,
                    lebarBadan = lb!!,
                    panjangBadan = pb!!,
                    lenganPendek = lp,
                    lenganPanjang = lpj,
                    lebarBawah = lbb
                )
            } else {
                categoryRepository.tambahUkuran(
                    actor = session,
                    categoryId = categoryId,
                    label = state.sizeLabelInput,
                    lebarBadan = lb!!,
                    panjangBadan = pb!!,
                    lenganPendek = lp,
                    lenganPanjang = lpj,
                    lebarBawah = lbb
                )
            }
            when (res) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isActionInProgress = false, showSizeDialog = false) }
                    loadCategory()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isActionInProgress = false, sizeLabelError = res.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun openDeleteSizeDialog(size: CategorySize) {
        _uiState.update { it.copy(sizeToDelete = size) }
    }

    fun dismissDeleteSizeDialog() {
        _uiState.update { it.copy(sizeToDelete = null) }
    }

    fun confirmDeleteSize() {
        val target = _uiState.value.sizeToDelete ?: return
        viewModelScope.launch {
            val session = getOwnerSession() ?: return@launch
            _uiState.update { it.copy(isActionInProgress = true) }
            when (val res = categoryRepository.hapusUkuran(session, categoryId, target.id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isActionInProgress = false, sizeToDelete = null) }
                    loadCategory()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isActionInProgress = false, sizeToDelete = null, actionMessage = res.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    companion object {
        fun factory(
            categoryRepository: CategoryRepository,
            sessionStore: SessionStore,
            categoryId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OwnerCategoryVariantsViewModel(categoryRepository, sessionStore, categoryId) as T
            }
        }
    }
}
