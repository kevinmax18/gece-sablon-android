package com.gecesablon.app.ui.staff

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gecesablon.app.R
import com.gecesablon.app.ui.components.EmptyState
import com.gecesablon.app.ui.components.ErrorState
import com.gecesablon.app.ui.components.GecePullToRefreshBox
import com.gecesablon.app.ui.components.LoadingState
import com.gecesablon.app.ui.components.RefreshErrorBanner
import com.gecesablon.app.ui.components.OwnerHeader
import androidx.compose.foundation.layout.aspectRatio
import com.gecesablon.app.core.util.ImageRatioRules
import com.gecesablon.app.ui.components.ProductImage
import com.gecesablon.app.ui.theme.GeceColors
import com.gecesablon.app.ui.theme.ShapeCard

/**
 * Layar kelola slide gambar halaman Welcome untuk Admin dan Owner.
 */
@Composable
fun WelcomeSlidesManageScreen(
    viewModel: WelcomeSlidesManageViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val mimeType = context.contentResolver.getType(uri)
            var sizeBytes: Long? = null
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0 && !cursor.isNull(idx)) {
                        sizeBytes = cursor.getLong(idx)
                    }
                }
            }
            viewModel.onNewSlideImageSelected(uri.toString(), mimeType, sizeBytes)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    if (uiState.slideToDelete != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            title = { Text(stringResource(R.string.welcome_slide_delete_title)) },
            text = { Text(stringResource(R.string.welcome_slide_delete_message)) },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDelete) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDeleteDialog) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (uiState.showAddDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissAddDialog,
            title = { Text(stringResource(R.string.welcome_slide_add_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProductImage(
                        imagePath = uiState.newSlideUri,
                        contentDescription = stringResource(R.string.welcome_slide_image_label),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(ImageRatioRules.WELCOME_SLIDE_ASPECT_RATIO)
                    )
                    Text(
                        text = stringResource(R.string.welcome_slide_ratio_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = GeceColors.TextMuted,
                        maxLines = 2
                    )
                    OutlinedButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.product_image_pick))
                    }
                    OutlinedTextField(
                        value = uiState.newSlideTitle,
                        onValueChange = viewModel::onNewSlideTitleChanged,
                        label = { Text(stringResource(R.string.welcome_slide_title_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.welcome_slide_active_label),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Switch(
                            checked = uiState.newSlideActive,
                            onCheckedChange = viewModel::onNewSlideActiveChanged
                        )
                    }
                    if (uiState.isSubmitting) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = stringResource(R.string.uploading_image_progress),
                            style = MaterialTheme.typography.bodySmall,
                            color = GeceColors.TextMuted
                        )
                    }
                    uiState.addDialogError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = viewModel::submitNewSlide,
                    enabled = !uiState.isSubmitting
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissAddDialog) {
                    Text(stringResource(R.string.action_cancel))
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
                title = stringResource(R.string.welcome_slides_manage_title),
                subtitle = stringResource(R.string.welcome_slides_manage_subtitle),
                showBack = true,
                onBack = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::openAddDialog,
                containerColor = GeceColors.Accent,
                contentColor = GeceColors.OnAccent
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.welcome_slide_add_title))
            }
        }
    ) { innerPadding ->
        GecePullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.observeSlides(isRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && uiState.slides.isEmpty() -> {
                    LoadingState(
                        modifier = Modifier.fillMaxSize(),
                        message = stringResource(R.string.state_loading)
                    )
                }
                uiState.loadError != null && uiState.slides.isEmpty() -> {
                    ErrorState(
                        title = stringResource(R.string.state_error_title),
                        description = uiState.loadError ?: stringResource(R.string.state_error_desc),
                        onRetry = { viewModel.observeSlides(isRefresh = false) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                uiState.slides.isEmpty() -> {
                    EmptyState(
                        title = stringResource(R.string.welcome_slides_empty_title),
                        description = stringResource(R.string.welcome_slides_empty_subtitle),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (uiState.loadError != null) {
                            item {
                                RefreshErrorBanner(
                                    message = uiState.loadError.orEmpty(),
                                    isRetrying = uiState.isRefreshing,
                                    onRetry = { viewModel.observeSlides(isRefresh = true) }
                                )
                            }
                        }
                    itemsIndexed(uiState.slides, key = { _, item -> item.id }) { index, slide ->
                        Card(
                            shape = ShapeCard,
                            colors = CardDefaults.cardColors(containerColor = GeceColors.Surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProductImage(
                                    imagePath = slide.imagePath,
                                    contentDescription = slide.judul ?: stringResource(R.string.welcome_slide_image_label),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(ImageRatioRules.WELCOME_SLIDE_ASPECT_RATIO)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = slide.judul ?: stringResource(R.string.welcome_slide_no_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (slide.aktif) {
                                                stringResource(R.string.status_active)
                                            } else {
                                                stringResource(R.string.status_inactive)
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { viewModel.moveUp(slide) },
                                            enabled = index > 0
                                        ) {
                                            Icon(Icons.Default.ArrowUpward, contentDescription = null)
                                        }
                                        IconButton(
                                            onClick = { viewModel.moveDown(slide) },
                                            enabled = index < uiState.slides.lastIndex
                                        ) {
                                            Icon(Icons.Default.ArrowDownward, contentDescription = null)
                                        }
                                        Switch(
                                            checked = slide.aktif,
                                            onCheckedChange = { viewModel.toggleActive(slide) }
                                        )
                                        IconButton(onClick = { viewModel.requestDelete(slide) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = stringResource(R.string.action_delete),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
