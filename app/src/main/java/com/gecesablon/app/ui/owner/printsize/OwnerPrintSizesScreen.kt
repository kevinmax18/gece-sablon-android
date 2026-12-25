package com.gecesablon.app.ui.owner.printsize

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gecesablon.app.R
import com.gecesablon.app.data.model.PrintSize
import com.gecesablon.app.ui.components.EmptyState
import com.gecesablon.app.ui.components.ErrorState
import com.gecesablon.app.ui.components.GecePullToRefreshBox
import com.gecesablon.app.ui.components.LoadingState
import com.gecesablon.app.ui.components.OwnerHeader
import com.gecesablon.app.ui.components.RefreshErrorBanner
import com.gecesablon.app.ui.theme.GeceColors
import com.gecesablon.app.ui.theme.ShapeBadge
import com.gecesablon.app.ui.theme.ShapeCard
import com.gecesablon.app.ui.theme.ShapeControl

/**
 * Layar Kelola Ukuran Sablon khusus OWNER.
 * Menggunakan OwnerHeader dan komponen bersama (EmptyState, ErrorState, LoadingState, GecePullToRefreshBox).
 */
@Composable
fun OwnerPrintSizesScreen(
    viewModel: OwnerPrintSizesViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val successText = uiState.successMessageRes?.let { stringResource(it) }

    LaunchedEffect(uiState.errorMessage, successText) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
        successText?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    if (uiState.showFormDialog) {
        val isEdit = uiState.editingItem != null
        AlertDialog(
            onDismissRequest = { if (!uiState.isActionInProgress) viewModel.dismissFormDialog() },
            title = {
                Text(
                    text = stringResource(
                        if (isEdit) R.string.owner_print_sizes_dialog_edit_title
                        else R.string.owner_print_sizes_dialog_add_title
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.owner_print_sizes_name_label),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = uiState.formNama,
                            onValueChange = viewModel::onFormNamaChanged,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.owner_print_sizes_name_placeholder),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            isError = uiState.formNamaErrorRes != null,
                            singleLine = true,
                            shape = ShapeControl,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        uiState.formNamaErrorRes?.let { errRes ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(errRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Column {
                        Text(
                            text = stringResource(R.string.owner_print_sizes_desc_label),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = uiState.formKeterangan,
                            onValueChange = viewModel::onFormKeteranganChanged,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.owner_print_sizes_desc_placeholder),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            isError = uiState.formKeteranganErrorRes != null,
                            maxLines = 2,
                            shape = ShapeControl,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        uiState.formKeteranganErrorRes?.let { errRes ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(errRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.owner_print_sizes_active_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = uiState.formAktif,
                            onCheckedChange = viewModel::onFormAktifChanged,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GeceColors.OnAccent,
                                checkedTrackColor = GeceColors.Accent
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::submitForm,
                    enabled = !uiState.isActionInProgress,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GeceColors.HighlightContainer,
                        contentColor = GeceColors.OnHighlight
                    ),
                    shape = ShapeControl
                ) {
                    if (uiState.isActionInProgress) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = GeceColors.OnHighlight,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(R.string.owner_print_sizes_save))
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissFormDialog,
                    enabled = !uiState.isActionInProgress
                ) {
                    Text(
                        stringResource(R.string.owner_print_sizes_cancel),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = ShapeCard
        )
    }

    uiState.itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { if (!uiState.isActionInProgress) viewModel.dismissDeleteDialog() },
            title = {
                Text(
                    text = stringResource(R.string.owner_print_sizes_delete_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.owner_print_sizes_delete_msg, item.nama),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmDelete,
                    enabled = !uiState.isActionInProgress,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = ShapeControl
                ) {
                    if (uiState.isActionInProgress) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onError,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(R.string.owner_print_sizes_delete_confirm))
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissDeleteDialog,
                    enabled = !uiState.isActionInProgress
                ) {
                    Text(
                        stringResource(R.string.owner_print_sizes_cancel),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = ShapeCard
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GeceColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            OwnerHeader(
                title = stringResource(R.string.owner_print_sizes_title),
                subtitle = stringResource(R.string.owner_print_sizes_subtitle),
                roleBadge = stringResource(R.string.owner_print_sizes_badge_role),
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.owner_print_sizes_list_count, uiState.items.size),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = viewModel::openAddDialog,
                    enabled = !uiState.isActionInProgress,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GeceColors.HighlightContainer,
                        contentColor = GeceColors.OnHighlight
                    ),
                    shape = ShapeControl,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.owner_print_sizes_btn_add),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            GecePullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.loadPrintSizes(isRefresh = true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    uiState.isLoading && uiState.items.isEmpty() -> {
                        LoadingState(modifier = Modifier.fillMaxSize())
                    }
                    uiState.errorMessage != null && uiState.items.isEmpty() -> {
                        ErrorState(
                            modifier = Modifier.fillMaxSize(),
                            title = stringResource(R.string.state_error_title),
                            description = uiState.errorMessage ?: stringResource(R.string.state_error_desc),
                            onRetry = { viewModel.loadPrintSizes(isRefresh = false) }
                        )
                    }
                    uiState.items.isEmpty() -> {
                        EmptyState(
                            title = stringResource(R.string.owner_print_sizes_empty_title),
                            description = stringResource(R.string.owner_print_sizes_empty_desc),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.errorMessage != null) {
                                item {
                                    RefreshErrorBanner(
                                        message = uiState.errorMessage.orEmpty(),
                                        isRetrying = uiState.isRefreshing,
                                        onRetry = { viewModel.loadPrintSizes(isRefresh = true) }
                                    )
                                }
                            }
                            itemsIndexed(uiState.items, key = { _, item -> item.id }) { index, item ->
                                PrintSizeItemCard(
                                    item = item,
                                    canMoveUp = index > 0 && !uiState.isActionInProgress,
                                    canMoveDown = index < uiState.items.lastIndex && !uiState.isActionInProgress,
                                    isActionInProgress = uiState.isActionInProgress,
                                    onMoveUp = { viewModel.moveItem(item.id, -1) },
                                    onMoveDown = { viewModel.moveItem(item.id, 1) },
                                    onToggleActive = { viewModel.toggleActive(item) },
                                    onEdit = { viewModel.openEditDialog(item) },
                                    onDelete = { viewModel.openDeleteDialog(item) }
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
private fun PrintSizeItemCard(
    item: PrintSize,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isActionInProgress: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleActive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ShapeCard,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(ShapeControl)
                        .background(GeceColors.Background)
                        .border(1.dp, MaterialTheme.colorScheme.outline, ShapeControl),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FormatSize,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.nama,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier
                                .clip(ShapeBadge)
                                .background(
                                    if (item.aktif) GeceColors.StatusSuccessBg
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    if (item.aktif) R.string.status_active else R.string.status_inactive
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (item.aktif) GeceColors.StatusSuccessText
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (item.keterangan.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.keterangan,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = canMoveUp,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = stringResource(R.string.owner_print_sizes_cd_move_up),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = canMoveDown,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = stringResource(R.string.owner_print_sizes_cd_move_down),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = item.aktif,
                        onCheckedChange = { onToggleActive() },
                        enabled = !isActionInProgress,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GeceColors.OnAccent,
                            checkedTrackColor = GeceColors.Accent
                        )
                    )
                    IconButton(
                        onClick = onEdit,
                        enabled = !isActionInProgress,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.owner_print_sizes_cd_edit),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        enabled = !isActionInProgress,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.owner_print_sizes_cd_delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
