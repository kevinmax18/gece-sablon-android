package com.gecesablon.app.ui.customer.order

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.GeceApp
import com.gecesablon.app.R
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.util.PriceCalculator
import com.gecesablon.app.core.util.PrintSizeRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Order
import com.gecesablon.app.data.model.PrintSize
import com.gecesablon.app.data.model.Product
import com.gecesablon.app.data.model.ProductColor
import com.gecesablon.app.data.model.ProductMaterial
import com.gecesablon.app.data.model.ProductSize
import com.gecesablon.app.data.repository.OrderRepository
import com.gecesablon.app.data.repository.PrintSizeRepository
import com.gecesablon.app.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderDraftUiState(
    val isLoadingProduct: Boolean = true,
    val product: Product? = null,
    val selectedMaterial: ProductMaterial? = null,
    val selectedColor: ProductColor? = null,
    val selectedSize: ProductSize? = null,
    val printSizes: List<PrintSize> = emptyList(),
    val isLoadingPrintSizes: Boolean = true,
    val printSizeLoadError: String? = null,
    val selectedPrintSize: PrintSize? = null,
    val quantity: Int = 1,
    val quantityInput: String = "1",
    val catatan: String = "",
    val designUri: Uri? = null,
    val designFileName: String? = null,
    val designFileSize: Long = 0L,

    // Perhitungan harga pratinjau (rumus PriceCalculator; ukuran sablon TIDAK memengaruhi harga)
    val hargaSatuan: Long = 0L,
    val totalHarga: Long = 0L,

    // Error validasi per bagian
    @StringRes val materialErrorRes: Int? = null,
    @StringRes val colorErrorRes: Int? = null,
    @StringRes val sizeErrorRes: Int? = null,
    @StringRes val printSizeErrorRes: Int? = null,
    @StringRes val quantityErrorRes: Int? = null,
    @StringRes val designOrNoteErrorRes: Int? = null,
    val generalError: String? = null,

    // Status aksi submit
    val isSubmitting: Boolean = false,
    val createdOrder: Order? = null
) {
    val isFormReady: Boolean
        get() = product != null &&
            selectedMaterial != null &&
            selectedColor != null &&
            selectedSize != null &&
            PrintSizeRules.isSelectionValid(selectedPrintSize?.id) &&
            quantity in 1..999 &&
            (designUri != null || catatan.trim().isNotBlank())
}

/**
 * ViewModel bersama untuk formulir pemesanan dan review konfirmasi pesanan (scoped ke nested graph order_flow).
 */
class OrderDraftViewModel(
    private val productId: String,
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val printSizeRepository: PrintSizeRepository? = null,
    private val sessionStore: SessionStore? = try { GeceApp.instance.container.sessionStore } catch (e: Exception) { null }
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDraftUiState())
    val uiState: StateFlow<OrderDraftUiState> = _uiState.asStateFlow()

    init {
        loadProduct()
        loadPrintSizes()
    }

    fun loadProduct() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingProduct = true, generalError = null) }
            when (val result = productRepository.getProductById(productId)) {
                is Resource.Success -> {
                    val product = result.data
                    val defaultMaterial = product.daftarBahan.find { it.isDefault } ?: product.daftarBahan.firstOrNull()
                    val defaultColor = product.daftarWarna.firstOrNull()
                    val defaultSize = product.daftarUkuran.firstOrNull()
                    val unitPrice = PriceCalculator.calculateUnitPrice(
                        basePrice = product.hargaDasar,
                        sizeExtra = defaultSize?.tambahanHarga ?: 0L,
                        materialExtra = defaultMaterial?.tambahanHarga ?: 0L
                    )
                    val totalPrice = PriceCalculator.calculateTotalPrice(unitPrice, _uiState.value.quantity)

                    _uiState.update {
                        it.copy(
                            isLoadingProduct = false,
                            product = product,
                            selectedMaterial = defaultMaterial,
                            selectedColor = defaultColor,
                            selectedSize = defaultSize,
                            hargaSatuan = unitPrice,
                            totalHarga = totalPrice
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingProduct = false,
                            generalError = result.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun loadPrintSizes() {
        val repo = printSizeRepository ?: run {
            _uiState.update { it.copy(isLoadingPrintSizes = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPrintSizes = true, printSizeLoadError = null) }
            when (val result = repo.getActivePrintSizes()) {
                is Resource.Success -> {
                    val sorted = PrintSizeRules.sortOrdered(result.data)
                    _uiState.update { current ->
                        // Pertahankan pilihan hanya jika masih ada di daftar; tidak ada pilihan bawaan
                        val kept = current.selectedPrintSize?.let { sel -> sorted.find { it.id == sel.id } }
                        current.copy(
                            isLoadingPrintSizes = false,
                            printSizes = sorted,
                            selectedPrintSize = kept,
                            printSizeLoadError = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingPrintSizes = false,
                            printSizeLoadError = result.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun onMaterialSelected(material: ProductMaterial) {
        _uiState.update { current ->
            val product = current.product
            val basePrice = product?.hargaDasar ?: 0L
            val sizeExtra = current.selectedSize?.tambahanHarga ?: 0L
            val unitPrice = PriceCalculator.calculateUnitPrice(
                basePrice = basePrice,
                sizeExtra = sizeExtra,
                materialExtra = material.tambahanHarga
            )
            val totalPrice = PriceCalculator.calculateTotalPrice(unitPrice, current.quantity)
            current.copy(
                selectedMaterial = material,
                materialErrorRes = null,
                hargaSatuan = unitPrice,
                totalHarga = totalPrice
            )
        }
    }

    fun onColorSelected(color: ProductColor) {
        _uiState.update {
            it.copy(selectedColor = color, colorErrorRes = null)
        }
    }

    fun onSizeSelected(size: ProductSize) {
        _uiState.update { current ->
            val product = current.product
            val basePrice = product?.hargaDasar ?: 0L
            val materialExtra = current.selectedMaterial?.tambahanHarga ?: 0L
            val unitPrice = PriceCalculator.calculateUnitPrice(
                basePrice = basePrice,
                sizeExtra = size.tambahanHarga,
                materialExtra = materialExtra
            )
            val totalPrice = PriceCalculator.calculateTotalPrice(unitPrice, current.quantity)
            current.copy(
                selectedSize = size,
                sizeErrorRes = null,
                hargaSatuan = unitPrice,
                totalHarga = totalPrice
            )
        }
    }

    fun onPrintSizeSelected(printSize: PrintSize) {
        _uiState.update {
            it.copy(
                selectedPrintSize = printSize,
                printSizeErrorRes = null
            )
        }
    }

    fun onQuantityInputChanged(input: String) {
        val filtered = input.filter { it.isDigit() }.take(3)
        val qty = filtered.toIntOrNull() ?: 0

        _uiState.update { current ->
            val product = current.product
            val basePrice = product?.hargaDasar ?: 0L
            val sizeExtra = current.selectedSize?.tambahanHarga ?: 0L
            val materialExtra = current.selectedMaterial?.tambahanHarga ?: 0L
            val unitPrice = PriceCalculator.calculateUnitPrice(
                basePrice = basePrice,
                sizeExtra = sizeExtra,
                materialExtra = materialExtra
            )
            val totalPrice = PriceCalculator.calculateTotalPrice(unitPrice, qty)

            val errorRes = if (qty !in 1..999 && filtered.isNotBlank()) {
                R.string.order_error_quantity_invalid
            } else if (filtered.isBlank()) {
                R.string.order_error_quantity_invalid
            } else {
                null
            }

            current.copy(
                quantityInput = filtered,
                quantity = qty,
                hargaSatuan = unitPrice,
                totalHarga = totalPrice,
                quantityErrorRes = errorRes
            )
        }
    }

    fun onNotesChanged(notes: String) {
        val trimmedOrCapped = notes.take(500)
        _uiState.update { current ->
            val clearsError = current.designUri != null || trimmedOrCapped.isNotBlank()
            current.copy(
                catatan = trimmedOrCapped,
                designOrNoteErrorRes = if (clearsError) null else current.designOrNoteErrorRes
            )
        }
    }

    fun onDesignSelected(uri: Uri, fileName: String, fileSize: Long) {
        _uiState.update { current ->
            current.copy(
                designUri = uri,
                designFileName = fileName,
                designFileSize = fileSize,
                designOrNoteErrorRes = null
            )
        }
    }

    fun onDesignRemoved() {
        _uiState.update { current ->
            current.copy(
                designUri = null,
                designFileName = null,
                designFileSize = 0L
            )
        }
    }

    fun setFileValidationError(@StringRes errorRes: Int) {
        _uiState.update { it.copy(designOrNoteErrorRes = errorRes) }
    }

    /**
     * Memvalidasi form sebelum beralih ke layar review konfirmasi.
     */
    fun validateForm(): Boolean {
        val current = _uiState.value
        var isValid = true

        var materialErr: Int? = null
        if (current.selectedMaterial == null) {
            materialErr = R.string.order_error_material_required
            isValid = false
        }

        var colorErr: Int? = null
        if (current.selectedColor == null) {
            colorErr = R.string.order_error_color_required
            isValid = false
        }

        var sizeErr: Int? = null
        if (current.selectedSize == null) {
            sizeErr = R.string.order_error_size_required
            isValid = false
        }

        var printSizeErr: Int? = null
        if (!PrintSizeRules.isSelectionValid(current.selectedPrintSize?.id)) {
            printSizeErr = R.string.order_error_print_size_required
            isValid = false
        }

        var qtyErr: Int? = null
        if (current.quantity !in 1..999) {
            qtyErr = R.string.order_error_quantity_invalid
            isValid = false
        }

        var designNoteErr: Int? = null
        val hasDesign = current.designUri != null
        val hasNotes = current.catatan.trim().isNotBlank()
        if (!hasDesign && !hasNotes) {
            designNoteErr = R.string.order_error_design_or_note_required
            isValid = false
        }

        _uiState.update {
            it.copy(
                materialErrorRes = materialErr,
                colorErrorRes = colorErr,
                sizeErrorRes = sizeErr,
                printSizeErrorRes = printSizeErr,
                quantityErrorRes = qtyErr,
                designOrNoteErrorRes = designNoteErr
            )
        }

        return isValid
    }

    /**
     * Mengirim pesanan akhir ke repository.
     */
    fun submitOrder(userId: String, onSuccess: (Order) -> Unit) {
        val current = _uiState.value
        if (current.isSubmitting) return

        if (!validateForm()) return

        val product = current.product ?: return
        val material = current.selectedMaterial ?: return
        val color = current.selectedColor ?: return
        val size = current.selectedSize ?: return
        val printSize = current.selectedPrintSize ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }

            val currentSession = sessionStore?.session?.firstOrNull()
            val finalUserId = currentSession?.userId?.ifBlank { null } ?: userId
            val customerName = currentSession?.name?.ifBlank { null } ?: ""

            val result = orderRepository.createOrder(
                userId = finalUserId,
                product = product,
                material = material,
                color = color,
                size = size,
                quantity = current.quantity,
                catatan = current.catatan,
                uriDesain = current.designUri?.toString(),
                namaPelanggan = customerName,
                noHpPelanggan = null,
                printSizeId = printSize.id,
                printSizeName = printSize.nama
            )

            when (result) {
                is Resource.Success -> {
                    val order = result.data
                    _uiState.update { it.copy(isSubmitting = false, createdOrder = order) }
                    onSuccess(order)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            generalError = result.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    companion object {
        fun factory(
            productId: String,
            productRepository: ProductRepository,
            orderRepository: OrderRepository,
            printSizeRepository: PrintSizeRepository? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OrderDraftViewModel(
                    productId = productId,
                    productRepository = productRepository,
                    orderRepository = orderRepository,
                    printSizeRepository = printSizeRepository
                ) as T
            }
        }
    }
}
