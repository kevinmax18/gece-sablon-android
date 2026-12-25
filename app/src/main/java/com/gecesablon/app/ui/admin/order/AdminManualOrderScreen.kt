package com.gecesablon.app.ui.admin.order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gecesablon.app.R
import com.gecesablon.app.core.util.PriceCalculator
import com.gecesablon.app.data.model.Order
import com.gecesablon.app.ui.components.GeceButton
import com.gecesablon.app.ui.components.rememberLocalizedColorName
import com.gecesablon.app.ui.theme.GeceColors
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminManualOrderScreen(
    viewModel: AdminManualOrderViewModel,
    onNavigateBack: () -> Unit,
    onOrderCreated: (Order) -> Unit,
    onOpenAllColors: ((productId: String, selectedColorId: String?) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.createdOrder) {
        uiState.createdOrder?.let {
            onOrderCreated(it)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    val rupiahFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
        }
    }

    var productExpanded by remember { mutableStateOf(false) }
    val selectedProduct = uiState.availableProducts.find { it.id == uiState.selectedProductId }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.admin_manual_order_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.admin_manual_order_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = GeceColors.TextMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GeceColors.Background)
            )
        },
        containerColor = GeceColors.Background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Bagian 1: Data Pelanggan Walk-In
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = GeceColors.Surface),
                border = BorderStroke(1.dp, GeceColors.Border)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "1. Data Pelanggan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = uiState.namaPelanggan,
                        onValueChange = viewModel::onNamaChanged,
                        label = { Text(stringResource(R.string.admin_manual_order_cust_name_label)) },
                        placeholder = { Text(stringResource(R.string.admin_manual_order_cust_name_hint)) },
                        isError = uiState.namaError != null,
                        supportingText = uiState.namaError?.let { { Text(it) } },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.noHpPelanggan,
                        onValueChange = { viewModel.onHpChanged(com.gecesablon.app.ui.components.PhoneInputFilter.filter(it)) },
                        label = { Text(stringResource(R.string.admin_manual_order_phone_label)) },
                        placeholder = { Text(stringResource(R.string.admin_manual_order_phone_hint)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = uiState.hpError != null,
                        supportingText = uiState.hpError?.let { { Text(it) } },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Bagian 2: Spesifikasi Produk & DTF
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = GeceColors.Surface),
                border = BorderStroke(1.dp, GeceColors.Border)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "2. Spesifikasi Produk & Sablon",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Dropdown Produk
                    ExposedDropdownMenuBox(
                        expanded = productExpanded,
                        onExpandedChange = { productExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedProduct?.nama ?: "Pilih produk...",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.admin_manual_order_product_label)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productExpanded) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = productExpanded,
                            onDismissRequest = { productExpanded = false }
                        ) {
                            uiState.availableProducts.forEach { prod ->
                                DropdownMenuItem(
                                    text = { Text("${prod.nama} (${rupiahFormat.format(prod.hargaDasar)})") },
                                    onClick = {
                                        viewModel.onProductSelected(prod.id)
                                        productExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Pilihan Bahan (hanya pemilih jika > 1 pilihan; 1 pilihan cukup info)
                    if (selectedProduct != null && selectedProduct.daftarBahan.size == 1) {
                        val singleMaterial = selectedProduct.daftarBahan.first()
                        Text(
                            text = stringResource(R.string.order_form_material_prefix, singleMaterial.nama),
                            style = MaterialTheme.typography.bodySmall,
                            color = GeceColors.TextMuted
                        )
                    } else if (selectedProduct != null && selectedProduct.daftarBahan.size > 1) {
                        Text(
                            text = stringResource(R.string.admin_manual_order_material_label),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = GeceColors.TextMuted
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectedProduct.daftarBahan.forEach { material ->
                                val isSelected = uiState.selectedMaterialName.equals(material.nama, ignoreCase = true)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.onMaterialSelected(material.nama) },
                                    label = {
                                        Text(
                                            if (material.tambahanHarga > 0L) {
                                                "${material.nama} (+${rupiahFormat.format(material.tambahanHarga)})"
                                            } else {
                                                material.nama
                                            }
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GeceColors.Accent,
                                        selectedLabelColor = GeceColors.OnAccent
                                    )
                                )
                            }
                        }
                    }

                    // Pilihan Warna
                    if (selectedProduct != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.admin_manual_order_color_label),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = GeceColors.TextMuted,
                                modifier = Modifier.weight(1f)
                            )
                            if (onOpenAllColors != null && selectedProduct.daftarWarna.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        val selectedColorId = selectedProduct.daftarWarna.firstOrNull {
                                            it.nama.equals(uiState.selectedColorName, ignoreCase = true)
                                        }?.id
                                        onOpenAllColors(selectedProduct.id, selectedColorId)
                                    }
                                ) {
                                    Text(
                                        text = stringResource(R.string.all_colors_btn_open),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectedProduct.daftarWarna.forEach { color ->
                                val isSelected = uiState.selectedColorName.equals(color.nama, ignoreCase = true)
                                val displayName = rememberLocalizedColorName(color.nama)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.onColorSelected(color.nama) },
                                    label = { Text(displayName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GeceColors.Accent,
                                        selectedLabelColor = GeceColors.OnAccent
                                    )
                                )
                            }
                        }

                        // Pilihan Ukuran
                        Text(
                            text = stringResource(R.string.admin_manual_order_size_label),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = GeceColors.TextMuted
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectedProduct.daftarUkuran.forEach { size ->
                                val isSelected = uiState.selectedSizeLabel.equals(size.label, ignoreCase = true)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.onSizeSelected(size.label) },
                                    label = {
                                        Text(
                                            if (size.tambahanHarga > 0L) {
                                                "${size.label} (+${rupiahFormat.format(size.tambahanHarga)})"
                                            } else {
                                                size.label
                                            }
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GeceColors.Accent,
                                        selectedLabelColor = GeceColors.OnAccent
                                    )
                                )
                            }
                        }
                    }

                    // Pilihan Ukuran Sablon (wajib, tanpa pilihan bawaan, hanya informasi)
                    Text(
                        text = stringResource(R.string.admin_manual_order_print_size_label),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = GeceColors.TextMuted
                    )
                    when {
                        uiState.isLoadingPrintSizes -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text(
                                    text = stringResource(R.string.admin_manual_order_print_size_loading),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GeceColors.TextMuted
                                )
                            }
                        }
                        uiState.printSizeLoadError != null -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = uiState.printSizeLoadError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = viewModel::loadPrintSizes) {
                                    Text(stringResource(R.string.order_form_print_size_retry))
                                }
                            }
                        }
                        uiState.availablePrintSizes.isEmpty() -> {
                            Text(
                                text = stringResource(R.string.admin_manual_order_print_size_empty),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        else -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                uiState.availablePrintSizes.forEach { printSize ->
                                    val isSelected = uiState.selectedPrintSizeId == printSize.id
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) GeceColors.Accent else GeceColors.Surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) GeceColors.Accent else GeceColors.Border
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.onPrintSizeSelected(printSize.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { viewModel.onPrintSizeSelected(printSize.id) },
                                                colors = RadioButtonDefaults.colors(
                                                    selectedColor = if (isSelected) GeceColors.OnAccent else GeceColors.Accent,
                                                    unselectedColor = GeceColors.TextMuted
                                                )
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = printSize.nama,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) GeceColors.OnAccent else MaterialTheme.colorScheme.onSurface
                                                )
                                                if (printSize.keterangan.isNotBlank()) {
                                                    Text(
                                                        text = printSize.keterangan,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isSelected) GeceColors.OnAccent.copy(alpha = 0.85f) else GeceColors.TextMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    uiState.printSizeError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    // Jumlah Pcs Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.admin_manual_order_qty_label),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.onQuantityChanged(uiState.quantity - 1) },
                                enabled = uiState.quantity > 1
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Kurang")
                            }
                            Text(
                                text = "${uiState.quantity}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            IconButton(
                                onClick = { viewModel.onQuantityChanged(uiState.quantity + 1) },
                                enabled = uiState.quantity < 999
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Tambah")
                            }
                        }
                    }
                }
            }

            // Bagian 3: Catatan & Desain
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = GeceColors.Surface),
                border = BorderStroke(1.dp, GeceColors.Border)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "3. Instruksi Cetak & Desain",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = uiState.catatan,
                        onValueChange = viewModel::onCatatanChanged,
                        label = { Text(stringResource(R.string.admin_manual_order_notes_label)) },
                        placeholder = { Text(stringResource(R.string.admin_manual_order_notes_hint)) },
                        maxLines = 3,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.uriDesain ?: "",
                        onValueChange = viewModel::onUriDesainChanged,
                        label = { Text(stringResource(R.string.admin_manual_order_design_url_label)) },
                        placeholder = { Text(stringResource(R.string.admin_manual_order_design_url_hint)) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Ringkasan Estimasi Biaya
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = GeceColors.StatusPendingBg.copy(alpha = 0.25f)),
                border = BorderStroke(1.dp, GeceColors.StatusPendingBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.admin_manual_order_summary_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.admin_manual_order_unit_price,
                                rupiahFormat.format(uiState.calculatedUnitPrice)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = GeceColors.TextMuted,
                            maxLines = 2,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "x ${uiState.quantity} pcs",
                            style = MaterialTheme.typography.bodySmall,
                            color = GeceColors.TextMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.admin_manual_order_total_price,
                            rupiahFormat.format(uiState.calculatedTotalPrice)
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            GeceButton(
                text = stringResource(R.string.admin_manual_order_btn_submit),
                onClick = viewModel::submitOrder,
                loading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
