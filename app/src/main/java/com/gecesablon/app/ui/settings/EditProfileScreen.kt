package com.gecesablon.app.ui.settings

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.gecesablon.app.BuildConfig
import com.gecesablon.app.R
import com.gecesablon.app.core.util.AvatarFileError
import com.gecesablon.app.core.util.ProfileNameError
import com.gecesablon.app.core.util.ProfileRules
import com.gecesablon.app.ui.components.AppTopBar
import com.gecesablon.app.ui.components.ErrorState
import com.gecesablon.app.ui.components.LoadingState
import com.gecesablon.app.ui.theme.GeceColors
import com.gecesablon.app.ui.theme.ShapeControl

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    viewModel: EditProfileViewModel,
    onNavigateBack: () -> Unit,
    onProfileUpdated: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val saveSuccessMsg = stringResource(R.string.edit_profile_save_success)
    val avatarSuccessMsg = stringResource(R.string.edit_profile_avatar_success)
    val invalidTypeMsg = stringResource(R.string.edit_profile_avatar_invalid_type)
    val tooLargeMsg = stringResource(R.string.edit_profile_avatar_too_large)
    val readErrorMsg = stringResource(R.string.edit_profile_avatar_read_error)

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            onProfileUpdated()
            snackbarHostState.showSnackbar(saveSuccessMsg)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(uiState.avatarSuccess) {
        if (uiState.avatarSuccess) {
            onProfileUpdated()
            snackbarHostState.showSnackbar(avatarSuccessMsg)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(uiState.actionError) {
        val err = uiState.actionError
        if (!err.isNullOrBlank()) {
            snackbarHostState.showSnackbar(err)
            viewModel.clearFeedback()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)
        var sizeBytes = -1L
        var fileName = "avatar.jpg"

        resolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    sizeBytes = cursor.getLong(sizeIdx)
                }
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                    fileName = cursor.getString(nameIdx)
                }
            }
        }

        val bytes = try {
            resolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (_: Exception) {
            null
        }

        if (bytes == null) {
            viewModel.setClientError(readErrorMsg)
            return@rememberLauncherForActivityResult
        }

        val effectiveSize = if (sizeBytes > 0L) sizeBytes else bytes.size.toLong()
        when (ProfileRules.validateAvatarFile(mimeType, effectiveSize)) {
            AvatarFileError.INVALID_TYPE -> {
                viewModel.setClientError(invalidTypeMsg)
                return@rememberLauncherForActivityResult
            }
            AvatarFileError.TOO_LARGE -> {
                viewModel.setClientError(tooLargeMsg)
                return@rememberLauncherForActivityResult
            }
            null -> Unit
        }

        viewModel.uploadAvatar(
            bytes = bytes,
            fileName = fileName,
            mimeType = mimeType ?: "image/jpeg"
        )
    }

    if (uiState.showDeleteAvatarDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeleteAvatarDialog() },
            title = { Text(stringResource(R.string.edit_profile_delete_avatar_title)) },
            text = { Text(stringResource(R.string.edit_profile_delete_avatar_message)) },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmDeleteAvatar() }) {
                    Text(
                        text = stringResource(R.string.edit_profile_delete_avatar_confirm),
                        color = GeceColors.StatusCancelledText
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDeleteAvatarDialog() }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.edit_profile_title),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = GeceColors.Background
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            uiState.loadError != null -> {
                ErrorState(
                    description = uiState.loadError ?: stringResource(R.string.state_error_desc),
                    onRetry = { viewModel.loadProfile() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            else -> {
                val avatarUrl = ProfileRules.buildAvatarUrl(
                    baseUrl = BuildConfig.BASE_URL,
                    avatarPath = uiState.avatarPath
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Foto Profil
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(GeceColors.Surface)
                                .border(1.5.dp, GeceColors.Border, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarUrl != null) {
                                SubcomposeAsyncImage(
                                    model = avatarUrl,
                                    contentDescription = stringResource(R.string.edit_profile_avatar_cd),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                    loading = {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    },
                                    error = {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = GeceColors.TextMuted,
                                            modifier = Modifier.size(48.dp)
                                        )
                                    }
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = stringResource(R.string.edit_profile_avatar_cd),
                                    tint = GeceColors.TextMuted,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                                enabled = !uiState.isBusy,
                                shape = ShapeControl
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = if (uiState.isUploadingAvatar) {
                                        stringResource(R.string.edit_profile_uploading_avatar)
                                    } else {
                                        stringResource(R.string.edit_profile_change_avatar)
                                    }
                                )
                            }

                            if (!uiState.avatarPath.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { viewModel.requestDeleteAvatar() },
                                    enabled = !uiState.isBusy,
                                    shape = ShapeControl,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = GeceColors.StatusCancelledText
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(stringResource(R.string.edit_profile_delete_avatar))
                                }
                            }
                        }
                    }

                    // Nama
                    val nameErrorText = when (uiState.nameError) {
                        ProfileNameError.EMPTY -> stringResource(R.string.edit_profile_name_empty)
                        ProfileNameError.TOO_SHORT -> stringResource(R.string.edit_profile_name_too_short)
                        ProfileNameError.TOO_LONG -> stringResource(R.string.edit_profile_name_too_long)
                        null -> null
                    }
                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = { viewModel.onNameChange(it) },
                        label = { Text(stringResource(R.string.edit_profile_name_label)) },
                        isError = nameErrorText != null,
                        supportingText = nameErrorText?.let { err -> { Text(err) } },
                        singleLine = true,
                        enabled = !uiState.isBusy,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // No HP
                    OutlinedTextField(
                        value = uiState.phone,
                        onValueChange = { viewModel.onPhoneChange(it) },
                        label = { Text(stringResource(R.string.edit_profile_phone_label)) },
                        isError = uiState.phoneError != null,
                        supportingText = uiState.phoneError?.let { err -> { Text(err) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        enabled = !uiState.isBusy,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Email (hanya baca)
                    OutlinedTextField(
                        value = uiState.email,
                        onValueChange = {},
                        label = { Text(stringResource(R.string.edit_profile_email_label)) },
                        readOnly = true,
                        enabled = false,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { viewModel.saveProfile() },
                        enabled = !uiState.isBusy,
                        shape = ShapeControl,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                        }
                        Text(stringResource(R.string.edit_profile_save_button))
                    }
                }
            }
        }
    }
}
