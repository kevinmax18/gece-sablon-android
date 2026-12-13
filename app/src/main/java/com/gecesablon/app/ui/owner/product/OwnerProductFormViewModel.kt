package com.gecesablon.app.ui.owner.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.network.ApiErrorStringResolver
import com.gecesablon.app.core.util.ImageUploadRules
import com.gecesablon.app.core.util.ProductRules
import com.gecesablon.app.core.util.ProductSelectionRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.core.util.SizeRules
import com.gecesablon.app.data.model.Category
import com.gecesablon.app.data.model.Product
import com.gecesablon.app.data.model.ProductColor
import com.gecesablon.app.data.model.ProductMaterial
import com.gecesablon.app.data.model.ProductSize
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
import java.util.UUID
import com.gecesablon.app.ui.theme.ShapePill

/**
 * Item baris variasi bahan pada formulir.
 */
data class MaterialRowItem(
    val id: String = UUID.randomUUID().toString(),
    val nama: String = "",
    val tambahanHargaInput: String = "0",
    val isDefault: Boolean = false
)

/**
 * Item pilihan warna kategori pada formulir produk.
 */
data class ColorSelectionItem(
    val id: String,
    val nama: String,
    val hex: String,
    val isSelected: Boolean = true
)

/**
 * Item pilihan ukuran kategori dengan tambahan harga pada formulir produk.
 */
data class SizeSelectionItem(
    val id: String = "",
    val label: String,
    val isSelected: Boolean = false,
    val tambahanHargaInput: String = "0"
)

/**
 * State untuk layar Tambah / Ubah Produk Owner.
 */
data class OwnerProductFormUiState(
    val isEditMode: Boolean = false,
    val isOwner: Boolean = false,
    val productId: String = "",
    val nama: String = "",
    val categoryId: String? = null,
    val categories: List<Category> = emptyList(),
    val bahan: String = "",
    val deskripsi: String = "",
    val hargaDasarInput: String = "",
    val aktif: Boolean = true,
    val gambarUrl: String? = null,
    val pendingImageUri: String? = null,
    val removeImageRequested: Boolean = false,
    val imageError: String? = null,
    val materialRows: List<MaterialRowItem> = emptyList(),
    val colorSelections: List<ColorSelectionItem> = emptyList(),
    val sizeSelections: List<SizeSelectionItem> = emptyList(),
    val isCategoryVariantsLoading: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val showDeleteDialog: Boolean = false,
    val namaError: String? = null,
    val kategoriError: String? = null,
    val bahanError: String? = null,
    val daftarBahanError: String? = null,
    val deskripsiError: String? = null,
    val hargaDasarError: String? = null,
    val warnaError: String? = null,
    val ukuranError: String? = null
)

/**
 * ViewModel untuk formulir Tambah dan Ubah Produk Owner.
 */
class OwnerProductFormViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val sessionStore: SessionStore,
    private val productId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        OwnerProductFormUiState(
            isEditMode = !productId.isNullOrBlank(),
            productId = productId ?: "",
            isLoading = true,
            materialRows = listOf(MaterialRowItem(nama = "Cotton Combed 30s", tambahanHargaInput = "0", isDefault = true))
        )
    )
    val uiState: StateFlow<OwnerProductFormUiState> = _uiState.asStateFlow()

    init {
        loadCategoriesAndInitialData()
    }

    private suspend fun getStaffSession(): Session? {
        val session = sessionStore.session.firstOrNull()
        return if (session != null && (session.role == Role.OWNER || session.role == Role.ADMIN)) session else null
    }

    private fun loadCategoriesAndInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val session = getStaffSession()
            _uiState.update { it.copy(isOwner = session?.role == Role.OWNER) }

            // 1. Muat kategori aktif
            val catRes = categoryRepository.getCategories()
            val loadedCats = if (catRes is Resource.Success) catRes.data else emptyList()

            _uiState.update { current ->
                current.copy(
                    categories = loadedCats,
                    categoryId = current.categoryId ?: loadedCats.firstOrNull()?.id
                )
            }

            // 2. Jika mode edit, muat data produk
            if (_uiState.value.isEditMode && !productId.isNullOrBlank()) {
                loadProductDetail(productId)
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        materialRows = listOf(MaterialRowItem(nama = "Cotton Combed 30s", tambahanHargaInput = "0", isDefault = true))
                    )
                }
                _uiState.value.categoryId?.let { loadCategoryVariants(it) }
            }
        }
    }

    private fun loadProductDetail(id: String) {
        viewModelScope.launch {
            val session = getStaffSession()
            if (session == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Akses ditolak. Fitur ini hanya untuk staf.")
                }
                return@launch
            }

            when (val res = productRepository.getProductByIdForOwner(id, session)) {
                is Resource.Success -> {
                    val p = res.data
                    val loadedMaterials = p.daftarBahan.map {
                        MaterialRowItem(
                            id = it.id,
                            nama = it.nama,
                            tambahanHargaInput = it.tambahanHarga.toString(),
                            isDefault = it.isDefault
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            nama = p.nama,
                            categoryId = p.categoryId,
                            bahan = p.bahan,
                            deskripsi = p.deskripsi,
                            hargaDasarInput = p.hargaDasar.toString(),
                            aktif = p.aktif,
                            gambarUrl = p.gambarUrl,
                            materialRows = if (loadedMaterials.isNotEmpty()) loadedMaterials else listOf(MaterialRowItem(isDefault = true))
                        )
                    }
                    if (p.categoryId.isNotBlank()) {
                        loadCategoryVariants(
                            categoryId = p.categoryId,
                            preselectedColors = p.daftarWarna,
                            preselectedSizes = p.daftarUkuran
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.message)
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    // Handlers input form
    fun onNamaChanged(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null) }
    }

    fun onCategoryIdSelected(value: String) {
        val changed = _uiState.value.categoryId != value
        _uiState.update { it.copy(categoryId = value, kategoriError = null, warnaError = null, ukuranError = null) }
        if (changed) {
            loadCategoryVariants(value)
        }
    }

    fun reloadCurrentCategoryVariants() {
        _uiState.value.categoryId?.let { catId ->
            loadCategoryVariants(catId)
        }
    }

    private fun loadCategoryVariants(
        categoryId: String,
        preselectedColors: List<ProductColor>? = null,
        preselectedSizes: List<ProductSize>? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCategoryVariantsLoading = true) }
            when (val res = categoryRepository.getCategoryById(categoryId)) {
                is Resource.Success -> {
                    val cat = res.data
                    val colors = cat.colors.map { catColor ->
                        val selected = if (preselectedColors == null) {
                            true
                        } else {
                            preselectedColors.any {
                                (it.id.isNotBlank() && it.id == catColor.id) ||
                                    it.nama.equals(catColor.nama, ignoreCase = true)
                            }
                        }
                        ColorSelectionItem(
                            id = catColor.id,
                            nama = catColor.nama,
                            hex = catColor.hex,
                            isSelected = selected
                        )
                    }
                    val sizes = cat.sizes
                        .sortedBy { SizeRules.sortOrder(it.label) }
                        .map { catSize ->
                            val existing = preselectedSizes?.find {
                                (it.id.isNotBlank() && it.id == catSize.id) ||
                                    it.label.equals(catSize.label, ignoreCase = true)
                            }
                            SizeSelectionItem(
                                id = catSize.id,
                                label = catSize.label,
                                isSelected = if (preselectedSizes == null) true else existing != null,
                                tambahanHargaInput = (existing?.tambahanHarga ?: 0L).toString()
                            )
                        }
                    _uiState.update {
                        it.copy(
                            isCategoryVariantsLoading = false,
                            colorSelections = colors,
                            sizeSelections = sizes,
                            warnaError = null,
                            ukuranError = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isCategoryVariantsLoading = false,
                            errorMessage = res.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun onBahanChanged(value: String) {
        _uiState.update { it.copy(bahan = value, bahanError = null) }
    }

    fun onDeskripsiChanged(value: String) {
        _uiState.update { it.copy(deskripsi = value, deskripsiError = null) }
    }

    fun onHargaDasarChanged(value: String) {
        val clean = value.filter { it.isDigit() }
        _uiState.update { it.copy(hargaDasarInput = clean, hargaDasarError = null) }
    }

    fun onAktifChanged(value: Boolean) {
        _uiState.update { it.copy(aktif = value) }
    }

    // Pilihan Bahan
    fun addMaterialRow() {
        _uiState.update {
            val shouldBeDefault = it.materialRows.isEmpty() || it.materialRows.none { m -> m.isDefault }
            it.copy(
                materialRows = it.materialRows + MaterialRowItem(nama = "", tambahanHargaInput = "0", isDefault = shouldBeDefault),
                daftarBahanError = null
            )
        }
    }

    fun updateMaterialRow(index: Int, nama: String, tambahanHargaInput: String) {
        val cleanPrice = tambahanHargaInput.filter { it.isDigit() }
        _uiState.update { state ->
            val updated = state.materialRows.toMutableList()
            if (index in updated.indices) {
                updated[index] = updated[index].copy(nama = nama, tambahanHargaInput = cleanPrice)
            }
            state.copy(materialRows = updated, daftarBahanError = null)
        }
    }

    fun setMaterialDefault(index: Int) {
        _uiState.update { state ->
            val updated = state.materialRows.mapIndexed { idx, item ->
                item.copy(isDefault = (idx == index))
            }
            state.copy(materialRows = updated, daftarBahanError = null)
        }
    }

    fun removeMaterialRow(index: Int) {
        _uiState.update { state ->
            if (state.materialRows.size <= 1) {
                state.copy(daftarBahanError = "Minimal 1 pilihan bahan harus dipertahankan.")
            } else {
                val updated = state.materialRows.toMutableList()
                val removedItem = if (index in updated.indices) updated.removeAt(index) else null
                // Jika yang dihapus adalah default, jadikan baris pertama sebagai default baru
                if (removedItem?.isDefault == true && updated.isNotEmpty()) {
                    updated[0] = updated[0].copy(isDefault = true)
                }
                state.copy(
                    materialRows = updated,
                    daftarBahanError = null
                )
            }
        }
    }


    fun toggleColorSelection(colorId: String, isChecked: Boolean) {
        _uiState.update { state ->
            val updated = state.colorSelections.map {
                if (it.id == colorId) it.copy(isSelected = isChecked) else it
            }
            state.copy(colorSelections = updated, warnaError = null)
        }
    }

    fun selectAllColors(selected: Boolean) {
        _uiState.update { state ->
            state.copy(
                colorSelections = state.colorSelections.map { it.copy(isSelected = selected) },
                warnaError = null
            )
        }
    }

    // Variasi Ukuran
    fun toggleSizeSelection(sizeId: String, isChecked: Boolean) {
        _uiState.update { state ->
            val updated = state.sizeSelections.map { sizeItem ->
                if (sizeItem.id == sizeId) sizeItem.copy(isSelected = isChecked) else sizeItem
            }
            state.copy(sizeSelections = updated, ukuranError = null)
        }
    }

    fun selectAllSizes(selected: Boolean) {
        _uiState.update { state ->
            state.copy(
                sizeSelections = state.sizeSelections.map { it.copy(isSelected = selected) },
                ukuranError = null
            )
        }
    }

    fun updateSizeExtraPrice(sizeId: String, priceInput: String) {
        val clean = priceInput.filter { it.isDigit() }
        _uiState.update { state ->
            val updated = state.sizeSelections.map { sizeItem ->
                if (sizeItem.id == sizeId) sizeItem.copy(tambahanHargaInput = clean) else sizeItem
            }
            state.copy(sizeSelections = updated, ukuranError = null)
        }
    }

    // Simpan Form (Tambah / Ubah)
    fun saveProduct(onSuccess: (() -> Unit)? = null) {
        val state = _uiState.value
        val parsedHargaDasar = state.hargaDasarInput.toLongOrNull() ?: 0L

        val productMaterials = state.materialRows.map {
            ProductMaterial(
                id = it.id,
                nama = it.nama.trim(),
                tambahanHarga = it.tambahanHargaInput.toLongOrNull() ?: 0L,
                isDefault = it.isDefault
            )
        }

        val productColors = state.colorSelections
            .filter { it.isSelected }
            .map { ProductColor(id = it.id, nama = it.nama, hex = it.hex) }

        val productSizes = state.sizeSelections
            .filter { it.isSelected }
            .map {
                ProductSize(
                    id = it.id,
                    label = it.label.trim(),
                    tambahanHarga = it.tambahanHargaInput.toLongOrNull() ?: 0L
                )
            }

        val validation = ProductRules.validateProductFields(
            nama = state.nama,
            categoryId = state.categoryId,
            bahan = state.bahan,
            deskripsi = state.deskripsi,
            hargaDasar = parsedHargaDasar,
            daftarBahan = productMaterials,
            daftarWarna = productColors,
            daftarUkuran = productSizes
        )

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    namaError = validation.namaError,
                    kategoriError = validation.kategoriError,
                    bahanError = validation.bahanError,
                    daftarBahanError = validation.daftarBahanError,
                    deskripsiError = validation.deskripsiError,
                    hargaDasarError = validation.hargaDasarError,
                    warnaError = validation.warnaError,
                    ukuranError = validation.ukuranError,
                    errorMessage = validation.generalError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val session = getStaffSession()
            if (session == null) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = "Akses ditolak. Fitur ini hanya untuk staf.")
                }
                return@launch
            }

            val productToSave = Product(
                id = if (state.isEditMode) state.productId else "",
                nama = state.nama.trim(),
                categoryId = state.categoryId!!,
                bahan = state.bahan.trim(),
                deskripsi = state.deskripsi.trim(),
                hargaDasar = parsedHargaDasar,
                gambarUrl = null,
                daftarBahan = productMaterials,
                daftarWarna = productColors,
                daftarUkuran = productSizes,
                aktif = state.aktif
            )

            val result = if (state.isEditMode) {
                productRepository.ubah(session, productToSave)
            } else {
                productRepository.tambah(session, productToSave)
            }

            when (result) {
                is Resource.Success -> {
                    val savedProduct = result.data
                    var finalError: String? = null
                    if (state.pendingImageUri != null) {
                        val imgRes = productRepository.uploadGambar(session, savedProduct.id, state.pendingImageUri)
                        if (imgRes is Resource.Error) {
                            finalError = imgRes.message
                        }
                    } else if (state.removeImageRequested && state.isEditMode) {
                        val imgRes = productRepository.hapusGambar(session, savedProduct.id)
                        if (imgRes is Resource.Error) {
                            finalError = imgRes.message
                        }
                    }
                    if (finalError != null) {
                        _uiState.update {
                            it.copy(
                                isEditMode = true,
                                productId = savedProduct.id,
                                gambarUrl = savedProduct.gambarUrl ?: it.gambarUrl,
                                isSubmitting = false,
                                errorMessage = finalError
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
                        onSuccess?.invoke()
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun onImageSelected(uriString: String, mimeType: String?, sizeBytes: Long?) {
        val validationError = ImageUploadRules.validate(mimeType, sizeBytes)
        if (validationError != null) {
            _uiState.update {
                it.copy(imageError = ApiErrorStringResolver.resolveImageValidation(validationError))
            }
            return
        }
        _uiState.update {
            it.copy(
                pendingImageUri = uriString,
                removeImageRequested = false,
                imageError = null
            )
        }
    }

    fun onRemoveImage() {
        _uiState.update {
            it.copy(
                pendingImageUri = null,
                gambarUrl = null,
                removeImageRequested = true,
                imageError = null
            )
        }
    }

    // Dialog & Hapus Produk
    fun showDeleteConfirmation() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun confirmDelete(onDeleted: (() -> Unit)? = null) {
        val state = _uiState.value
        if (!state.isEditMode || state.productId.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, showDeleteDialog = false, errorMessage = null) }
            val session = getStaffSession()
            if (session == null || session.role != Role.OWNER) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = "Akses ditolak. Fitur ini hanya untuk Owner.")
                }
                return@launch
            }

            when (val res = productRepository.hapus(session, state.productId)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
                    onDeleted?.invoke()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    companion object {
        fun defaultSizeSelections(): List<SizeSelectionItem> {
            return ProductRules.ALLOWED_SIZE_LABELS.map { label ->
                SizeSelectionItem(
                    label = label,
                    isSelected = label in listOf("S", "M", "L", "XL"),
                    tambahanHargaInput = if (label == "XXL") "5000" else if (label == "XXXL") "10000" else "0"
                )
            }
        }

        fun factory(
            productRepository: ProductRepository,
            categoryRepository: CategoryRepository,
            sessionStore: SessionStore,
            productId: String?
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OwnerProductFormViewModel(
                    productRepository = productRepository,
                    categoryRepository = categoryRepository,
                    sessionStore = sessionStore,
                    productId = productId
                ) as T
            }
        }
    }
}
