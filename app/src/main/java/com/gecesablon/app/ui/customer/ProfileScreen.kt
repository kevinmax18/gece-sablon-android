package com.gecesablon.app.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.gecesablon.app.R
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.ui.account.AccountViewModel
import com.gecesablon.app.ui.components.AppTopBar
import com.gecesablon.app.ui.components.ErrorState
import com.gecesablon.app.ui.components.GecePullToRefreshBox
import com.gecesablon.app.ui.components.LoadingState
import com.gecesablon.app.ui.components.ProfileAvatar
import com.gecesablon.app.ui.components.RefreshErrorBanner
import com.gecesablon.app.ui.theme.GeceColors

/**
 * Layar Profil Pelanggan.
 * Menampilkan nama dari sesi, placeholder "—" untuk kontak (Tahap 8),
 * baris Tentang Aplikasi, dan tombol Keluar dengan dialog konfirmasi.
 *
 * @param viewModel       AccountViewModel bersama.
 * @param onNavigateBack  Kembali ke Beranda.
 * @param onNavigateToChangePassword Buka layar Ubah Kata Sandi.
 * @param onNavigateToAbout Buka layar Tentang Aplikasi.
 * @param onLogout        Dipanggil setelah sesi dihapus; navigasi ke Welcome.
 */
@Composable
fun ProfileScreen(
    viewModel: AccountViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToActiveSessions: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val emptyPasswordError = stringResource(R.string.delete_account_password_required)
    var deletePasswordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile(isRefresh = false)
    }

    LaunchedEffect(uiState.logoutDone) {
        if (uiState.logoutDone) {
            viewModel.onLogoutNavigated()
            onLogout()
        }
    }

    LaunchedEffect(uiState.accountDeletedDone) {
        if (uiState.accountDeletedDone) {
            viewModel.onAccountDeletedNavigated()
            onLogout()
        }
    }

    // Dialog konfirmasi logout
    if (uiState.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissLogoutDialog,
            title = { Text(stringResource(R.string.profile_logout_dialog_title)) },
            text = { Text(stringResource(R.string.profile_logout_dialog_message)) },
            confirmButton = {
                TextButton(onClick = viewModel::logout) {
                    Text(
                        text = stringResource(R.string.profile_logout_dialog_confirm),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissLogoutDialog) {
                    Text(stringResource(R.string.profile_logout_dialog_cancel))
                }
            }
        )
    }

    // Dialog konfirmasi hapus akun (khusus pelanggan)
    if (uiState.showDeleteAccountDialog && uiState.role == Role.CUSTOMER) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteAccountDialog,
            title = {
                Text(
                    text = stringResource(R.string.delete_account_dialog_title),
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.delete_account_dialog_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = uiState.deleteAccountPassword,
                        onValueChange = viewModel::onDeleteAccountPasswordChange,
                        label = { Text(stringResource(R.string.delete_account_password_label)) },
                        placeholder = { Text(stringResource(R.string.delete_account_password_placeholder)) },
                        singleLine = true,
                        enabled = !uiState.isDeletingAccount,
                        isError = uiState.deleteAccountError != null,
                        supportingText = uiState.deleteAccountError?.let { err ->
                            {
                                Text(
                                    text = err,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        visualTransformation = if (deletePasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { deletePasswordVisible = !deletePasswordVisible }) {
                                Icon(
                                    imageVector = if (deletePasswordVisible) {
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                    contentDescription = null
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmDeleteAccount(emptyPasswordError) },
                    enabled = !uiState.isDeletingAccount,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    if (uiState.isDeletingAccount) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.delete_account_dialog_confirm),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissDeleteAccountDialog,
                    enabled = !uiState.isDeletingAccount
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GeceColors.Background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.title_profile),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        GecePullToRefreshBox(
            isRefreshing = uiState.isProfileRefreshing,
            onRefresh = { viewModel.loadProfile(isRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isProfileLoading && !uiState.hasLoadedProfile -> {
                    LoadingState()
                }
                uiState.profileError != null && !uiState.hasLoadedProfile -> {
                    ErrorState(
                        title = stringResource(R.string.profile_load_error_title),
                        description = uiState.profileError.orEmpty(),
                        onRetry = { viewModel.loadProfile(isRefresh = false) }
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        if (uiState.profileError != null) {
                            RefreshErrorBanner(
                                message = uiState.profileError.orEmpty(),
                                isRetrying = uiState.isProfileRefreshing,
                                onRetry = { viewModel.loadProfile(isRefresh = true) },
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }

                        // Avatar + Nama + Peran
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                ProfileAvatar(
                                    avatarPath = uiState.avatarPath,
                                    size = 56.dp
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(GeceColors.Accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = GeceColors.OnAccent,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uiState.name.ifBlank { stringResource(R.string.profile_name_placeholder) },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    val roleLabel = when (uiState.role) {
                                        Role.OWNER -> stringResource(R.string.account_badge_owner)
                                        Role.ADMIN -> stringResource(R.string.owner_admin_role_badge)
                                        Role.CUSTOMER, null -> stringResource(R.string.profile_role_customer)
                                    }
                                    Text(
                                        text = roleLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Info kontak dari GET /api/me ("—" hanya bila benar-benar null)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                ProfileInfoRow(
                                    icon = { Icon(Icons.Default.Phone, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                                    label = stringResource(R.string.profile_label_phone),
                                    value = uiState.phone ?: stringResource(R.string.profile_placeholder_contact)
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                ProfileInfoRow(
                                    icon = { Icon(Icons.Default.Email, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                                    label = stringResource(R.string.profile_label_email),
                                    value = uiState.email ?: stringResource(R.string.profile_placeholder_contact)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Menu
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                // Edit Profil
                                ProfileMenuRow(
                                    icon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                                    label = stringResource(R.string.edit_profile_title),
                                    onClick = onNavigateToEditProfile
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                // Ubah Kata Sandi
                                ProfileMenuRow(
                                    icon = { Icon(Icons.Default.LockReset, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                                    label = stringResource(R.string.account_menu_change_password),
                                    onClick = onNavigateToChangePassword
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                // Perangkat Masuk
                                ProfileMenuRow(
                                    icon = { Icon(Icons.Default.Devices, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                                    label = stringResource(R.string.sessions_title),
                                    onClick = onNavigateToActiveSessions
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                // Pengaturan (Bahasa & Tema)
                                ProfileMenuRow(
                                    icon = { Icon(Icons.Default.Settings, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                                    label = stringResource(R.string.menu_settings),
                                    onClick = onNavigateToSettings
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                // Tentang Aplikasi
                                ProfileMenuRow(
                                    icon = { Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                                    label = stringResource(R.string.menu_about_app),
                                    onClick = onNavigateToAbout
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                // Keluar
                                ProfileMenuRow(
                                    icon = { Icon(Icons.Default.Logout, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)) },
                                    label = stringResource(R.string.menu_logout),
                                    labelColor = MaterialTheme.colorScheme.error,
                                    onClick = viewModel::showLogoutDialog
                                )
                                // Hapus Akun (hanya tampil untuk pelanggan)
                                if (uiState.role == Role.CUSTOMER) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                    ProfileMenuRow(
                                        icon = { Icon(Icons.Default.DeleteForever, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)) },
                                        label = stringResource(R.string.delete_account_menu_label),
                                        labelColor = MaterialTheme.colorScheme.error,
                                        onClick = viewModel::showDeleteAccountDialog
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

@Composable
private fun ProfileInfoRow(
    icon: @Composable () -> Unit,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        icon()
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: @Composable () -> Unit,
    label: String,
    labelColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onBackground,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            icon()
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = labelColor
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

