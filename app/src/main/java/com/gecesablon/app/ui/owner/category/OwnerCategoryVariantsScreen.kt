package com.gecesablon.app.ui.owner.category

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.gecesablon.app.R
import com.gecesablon.app.core.util.CategoryColorRules
import com.gecesablon.app.core.util.PresetColors
import com.gecesablon.app.data.model.CategoryColor
import com.gecesablon.app.data.model.CategorySize
import com.gecesablon.app.ui.components.EmptyState
import com.gecesablon.app.ui.components.ErrorState
import com.gecesablon.app.ui.components.GecePullToRefreshBox
import com.gecesablon.app.ui.components.LoadingState
import com.gecesablon.app.ui.components.RefreshErrorBanner
import com.gecesablon.app.ui.components.OwnerHeader
import com.gecesablon.app.ui.theme.GeceColors
import com.gecesablon.app.ui.theme.ShapeCard
import com.gecesablon.app.ui.theme.ShapeControl

@Composable
fun OwnerCategoryVariantsScreen(
    viewModel: OwnerCategoryVariantsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val invalidNameMsg = stringResource(R.string.error_validation_generic)
    val duplicateNameMsg = stringResource(R.string.owner_product_color_duplicate_msg, uiState.colorNameInput.trim())
    val invalidHexMsg = stringResource(R.string.owner_product_color_hex_error)
    val requiredSizeErr = stringResource(R.string.owner_cat_size_required_error)
    val rangeSizeErr = stringResource(R.string.owner_cat_size_measurement_error)

    if (uiState.showColorDialog) {
        ColorFormDialog(
            uiState = uiState,
            onDismiss = viewModel::dismissColorDialog,
            onNameChange = viewModel::onColorNameChanged,
            onHexChange = viewModel::onColorHexChanged,
            onPresetClick = viewModel::onPresetColorSelected,
            onSubmit = { viewModel.submitColorForm(invalidNameMsg, duplicateNameMsg, invalidHexMsg) }
        )
    }

    uiState.colorToDelete?.let { color ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteColorDialog,
            title = { Text(stringResource(R.string.owner_cat_color_delete_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.owner_cat_color_delete_msg, color.nama)) },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmDeleteColor,
                    enabled = !uiState.isActionInProgress,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDeleteColorDialog) {
                    Text(stringResource(R.string.owner_categories_dialog_cancel))
                }
            }
        )
    }

    if (uiState.showSizeDialog) {
        val labels = if (uiState.editingSize != null) {
            viewModel.availableLabelsForEdit(uiState.editingSize!!.label)
        } else {
            viewModel.availableLabelsForAdd()
        }
        SizeFormDialog(
            uiState = uiState,
            availableLabels = labels,
            onDismiss = viewModel::dismissSizeDialog,
            onLabelSelect = viewModel::onSizeLabelSelected,
            onLebarBadanChange = viewModel::onSizeLebarBadanChanged,
            onPanjangBadanChange = viewModel::onSizePanjangBadanChanged,
            onLenganPendekChange = viewModel::onSizeLenganPendekChanged,
            onLenganPanjangChange = viewModel::onSizeLenganPanjangChanged,
            onLebarBawahChange = viewModel::onSizeLebarBawahChanged,
            onSubmit = { viewModel.submitSizeForm(requiredSizeErr, rangeSizeErr) }
        )
    }

    uiState.sizeToDelete?.let { size ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteSizeDialog,
            title = { Text(stringResource(R.string.owner_cat_size_delete_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.owner_cat_size_delete_msg, size.label)) },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmDeleteSize,
                    enabled = !uiState.isActionInProgress,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDeleteSizeDialog) {
                    Text(stringResource(R.string.owner_categories_dialog_cancel))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GeceColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            OwnerHeader(
                title = uiState.category?.nama ?: stringResource(R.string.owner_cat_variants_title),
                subtitle = stringResource(R.string.owner_cat_variants_title),
                roleBadge = stringResource(R.string.owner_categories_badge_role),
                showBack = true,
                onBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = uiState.selectedTab) {
                Tab(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    text = { Text(stringResource(R.string.owner_cat_variants_tab_colors)) }
                )
                Tab(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = { Text(stringResource(R.string.owner_cat_variants_tab_sizes)) }
                )
            }

            GecePullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.loadCategory(isRefresh = true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    uiState.isLoading && uiState.category == null -> LoadingState(modifier = Modifier.fillMaxSize())
                    uiState.errorMessage != null && uiState.category == null -> {
                        ErrorState(
                            modifier = Modifier.fillMaxSize(),
                            title = stringResource(R.string.state_error_title),
                            description = uiState.errorMessage ?: stringResource(R.string.state_error_desc),
                            onRetry = { viewModel.loadCategory(isRefresh = false) }
                        )
                    }
                    else -> {
                        val category = uiState.category
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (uiState.errorMessage != null) {
                                RefreshErrorBanner(
                                    message = uiState.errorMessage.orEmpty(),
                                    isRetrying = uiState.isRefreshing,
                                    onRetry = { viewModel.loadCategory(isRefresh = true) },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                            if (uiState.selectedTab == 0) {
                                ColorsTabContent(
                                    colors = category?.colors.orEmpty(),
                                    onAddClick = viewModel::openAddColorDialog,
                                    onEditClick = viewModel::openEditColorDialog,
                                    onDeleteClick = viewModel::openDeleteColorDialog
                                )
                            } else {
                                val canAddMoreSizes = viewModel.availableLabelsForAdd().isNotEmpty()
                                SizesTabContent(
                                    sizes = category?.sizes.orEmpty(),
                                    canAddMore = canAddMoreSizes,
                                    onAddClick = viewModel::openAddSizeDialog,
                                    onEditClick = viewModel::openEditSizeDialog,
                                    onDeleteClick = viewModel::openDeleteSizeDialog
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorsTabContent(
    colors: List<CategoryColor>,
    onAddClick: () -> Unit,
    onEditClick: (CategoryColor) -> Unit,
    onDeleteClick: (CategoryColor) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GeceColors.HighlightContainer,
                    contentColor = GeceColors.OnHighlight
                ),
                shape = ShapeControl
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.owner_cat_color_add))
            }
        }

        if (colors.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.owner_cat_colors_empty),
                description = "",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(colors, key = { it.id }) { color ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ShapeCard,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val fallbackSwatch = MaterialTheme.colorScheme.outline
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(parseColorSafe(color.hex, fallbackSwatch))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = color.nama,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = color.hex,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onEditClick(color) }) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                            }
                            IconButton(onClick = { onDeleteClick(color) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SizesTabContent(
    sizes: List<CategorySize>,
    canAddMore: Boolean,
    onAddClick: () -> Unit,
    onEditClick: (CategorySize) -> Unit,
    onDeleteClick: (CategorySize) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!canAddMore) {
                Text(
                    text = stringResource(R.string.owner_cat_size_all_used),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            Button(
                onClick = onAddClick,
                enabled = canAddMore,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GeceColors.HighlightContainer,
                    contentColor = GeceColors.OnHighlight
                ),
                shape = ShapeControl
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.owner_cat_size_add))
            }
        }

        if (sizes.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.owner_cat_sizes_empty),
                description = "",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sizes, key = { it.id }) { size ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ShapeCard,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = size.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val lb = size.lebarBadan?.let { "$it cm" } ?: "-"
                                val pb = size.panjangBadan?.let { "$it cm" } ?: "-"
                                Text(
                                    text = "${stringResource(R.string.size_guide_col_lebar_badan)}: $lb • ${stringResource(R.string.size_guide_col_panjang_badan)}: $pb",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val extras = buildList {
                                    size.lenganPendek?.let { add("${stringResource(R.string.size_guide_col_lengan_pendek)}: $it cm") }
                                    size.lenganPanjang?.let { add("${stringResource(R.string.size_guide_col_lengan_panjang)}: $it cm") }
                                    size.lebarBawah?.let { add("${stringResource(R.string.size_guide_col_lebar_bawah)}: $it cm") }
                                }
                                if (extras.isNotEmpty()) {
                                    Text(
                                        text = extras.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = { onEditClick(size) }) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                            }
                            IconButton(onClick = { onDeleteClick(size) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorFormDialog(
    uiState: OwnerCategoryVariantsUiState,
    onDismiss: () -> Unit,
    onNameChange: (String) -> Unit,
    onHexChange: (String) -> Unit,
    onPresetClick: (String, String) -> Unit,
    onSubmit: () -> Unit
) {
    val isEdit = uiState.editingColor != null
    val previewHex = CategoryColorRules.normalizeHex(uiState.colorHexInput) ?: "#111111"

    AlertDialog(
        onDismissRequest = { if (!uiState.isActionInProgress) onDismiss() },
        title = {
            Text(
                text = stringResource(if (isEdit) R.string.owner_cat_color_edit else R.string.owner_cat_color_add),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.owner_product_color_preset_label),
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PresetColors.list) { preset ->
                        val fallbackSwatch = MaterialTheme.colorScheme.outline
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseColorSafe(preset.hex, fallbackSwatch))
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable { onPresetClick(preset.nama, preset.hex) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = uiState.colorNameInput,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.owner_cat_color_name_label)) },
                    isError = uiState.colorNameError != null,
                    supportingText = uiState.colorNameError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.colorHexInput,
                        onValueChange = onHexChange,
                        label = { Text(stringResource(R.string.owner_cat_color_hex_label)) },
                        isError = uiState.colorHexError != null,
                        supportingText = uiState.colorHexError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    val fallbackSwatch = MaterialTheme.colorScheme.outline
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(parseColorSafe(previewHex, fallbackSwatch))
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onSubmit, enabled = !uiState.isActionInProgress) {
                if (uiState.isActionInProgress) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.action_save))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !uiState.isActionInProgress) {
                Text(stringResource(R.string.owner_categories_dialog_cancel))
            }
        }
    )
}

@Composable
private fun SizeFormDialog(
    uiState: OwnerCategoryVariantsUiState,
    availableLabels: List<String>,
    onDismiss: () -> Unit,
    onLabelSelect: (String) -> Unit,
    onLebarBadanChange: (String) -> Unit,
    onPanjangBadanChange: (String) -> Unit,
    onLenganPendekChange: (String) -> Unit,
    onLenganPanjangChange: (String) -> Unit,
    onLebarBawahChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val isEdit = uiState.editingSize != null

    AlertDialog(
        onDismissRequest = { if (!uiState.isActionInProgress) onDismiss() },
        title = {
            Text(
                text = stringResource(if (isEdit) R.string.owner_cat_size_edit else R.string.owner_cat_size_add),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(R.string.owner_cat_size_label_title),
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableLabels.forEach { label ->
                        FilterChip(
                            selected = uiState.sizeLabelInput == label,
                            onClick = { onLabelSelect(label) },
                            label = { Text(label) }
                        )
                    }
                }
                uiState.sizeLabelError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.height(8.dp))
                MeasurementField(
                    value = uiState.sizeLebarBadanInput,
                    onValueChange = onLebarBadanChange,
                    label = stringResource(R.string.owner_cat_size_lebar_badan),
                    error = uiState.sizeLebarBadanError
                )
                MeasurementField(
                    value = uiState.sizePanjangBadanInput,
                    onValueChange = onPanjangBadanChange,
                    label = stringResource(R.string.owner_cat_size_panjang_badan),
                    error = uiState.sizePanjangBadanError
                )
                MeasurementField(
                    value = uiState.sizeLenganPendekInput,
                    onValueChange = onLenganPendekChange,
                    label = stringResource(R.string.owner_cat_size_lengan_pendek),
                    error = uiState.sizeLenganPendekError
                )
                MeasurementField(
                    value = uiState.sizeLenganPanjangInput,
                    onValueChange = onLenganPanjangChange,
                    label = stringResource(R.string.owner_cat_size_lengan_panjang),
                    error = uiState.sizeLenganPanjangError
                )
                MeasurementField(
                    value = uiState.sizeLebarBawahInput,
                    onValueChange = onLebarBawahChange,
                    label = stringResource(R.string.owner_cat_size_lebar_bawah),
                    error = uiState.sizeLebarBawahError
                )
            }
        },
        confirmButton = {
            Button(onClick = onSubmit, enabled = !uiState.isActionInProgress) {
                if (uiState.isActionInProgress) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.action_save))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !uiState.isActionInProgress) {
                Text(stringResource(R.string.owner_categories_dialog_cancel))
            }
        }
    )
}

@Composable
private fun MeasurementField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    )
}

private fun parseColorSafe(hex: String, fallback: Color): Color = try {
    Color(hex.toColorInt())
} catch (_: Exception) {
    fallback
}
