package com.gecesablon.app.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.gecesablon.app.R
import com.gecesablon.app.core.util.DeviceSessionRules
import com.gecesablon.app.data.model.DeviceSession
import com.gecesablon.app.ui.components.AppTopBar
import com.gecesablon.app.ui.components.EmptyState
import com.gecesablon.app.ui.components.ErrorState
import com.gecesablon.app.ui.components.GecePullToRefreshBox
import com.gecesablon.app.ui.components.LoadingState
import com.gecesablon.app.ui.components.RefreshErrorBanner
import com.gecesablon.app.ui.theme.GeceColors
import com.gecesablon.app.ui.theme.ShapeBadge
import com.gecesablon.app.ui.theme.ShapeCard
import com.gecesablon.app.ui.theme.ShapeControl
import java.util.Locale

/**
 * Layar "Perangkat Masuk" bersama untuk semua peran yang login.
 * Menampilkan daftar sesi aktif, penanda perangkat saat ini, aksi cabut satu perangkat,
 * dan aksi keluar dari semua perangkat lain dengan konfirmasi.
 */
@Composable
fun ActiveSessionsScreen(
    viewModel: ActiveSessionsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val configuration = LocalConfiguration.current
    val currentLocale = ConfigurationCompat.getLocales(configuration)[0] ?: Locale.getDefault()

    val revokeSuccessMsg = stringResource(R.string.sessions_revoke_one_success)
    val revokeOthersSuccessMsg = stringResource(R.string.sessions_revoke_others_success)
    val unknownDeviceLabel = stringResource(R.string.sessions_unknown_device)
    val neverUsedLabel = stringResource(R.string.sessions_last_used_never)

    LaunchedEffect(uiState.actionSuccess) {
        val msg = uiState.actionSuccess
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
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

    uiState.sessionToRevoke?.let { session ->
        val displayName = DeviceSessionRules.resolveDeviceDisplayName(session.deviceName, unknownDeviceLabel)
        AlertDialog(
            onDismissRequest = viewModel::dismissRevokeSessionDialog,
            title = { Text(stringResource(R.string.sessions_revoke_one_dialog_title)) },
            text = { Text(stringResource(R.string.sessions_revoke_one_dialog_msg, displayName)) },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmRevokeSession(revokeSuccessMsg) }
                ) {
                    Text(
                        text = stringResource(R.string.sessions_revoke_one_confirm),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissRevokeSessionDialog) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (uiState.showRevokeOthersDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissRevokeOthersDialog,
            title = { Text(stringResource(R.string.sessions_revoke_others_dialog_title)) },
            text = { Text(stringResource(R.string.sessions_revoke_others_dialog_msg)) },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmRevokeOthers(revokeOthersSuccessMsg) }
                ) {
                    Text(
                        text = stringResource(R.string.sessions_revoke_others_confirm),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissRevokeOthersDialog) {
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
            AppTopBar(
                title = stringResource(R.string.sessions_title),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        GecePullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.loadSessions(isRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && uiState.sessions.isEmpty() -> {
                    LoadingState(modifier = Modifier.fillMaxSize())
                }
                uiState.errorMessage != null && uiState.sessions.isEmpty() -> {
                    ErrorState(
                        title = stringResource(R.string.state_error_title),
                        description = uiState.errorMessage ?: stringResource(R.string.state_error_desc),
                        onRetry = { viewModel.loadSessions(isRefresh = false) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                uiState.sessions.isEmpty() -> {
                    EmptyState(
                        title = stringResource(R.string.sessions_empty_title),
                        description = stringResource(R.string.sessions_empty_desc),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (uiState.errorMessage != null) {
                            item {
                                RefreshErrorBanner(
                                    message = uiState.errorMessage.orEmpty(),
                                    isRetrying = uiState.isRefreshing,
                                    onRetry = { viewModel.loadSessions(isRefresh = true) }
                                )
                            }
                        }

                        item {
                            Text(
                                text = stringResource(R.string.sessions_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = GeceColors.TextMuted
                            )
                        }

                        items(
                            items = uiState.sessions,
                            key = { it.id }
                        ) { session ->
                            DeviceSessionCard(
                                session = session,
                                locale = currentLocale,
                                unknownDeviceLabel = unknownDeviceLabel,
                                neverUsedLabel = neverUsedLabel,
                                isRevoking = uiState.revokingSessionId == session.id,
                                enabled = !uiState.isBusy,
                                onRevokeClick = { viewModel.requestRevokeSession(session) }
                            )
                        }

                        if (uiState.otherSessionsCount > 0) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = viewModel::requestRevokeOthers,
                                    enabled = !uiState.isBusy,
                                    shape = ShapeControl,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GeceColors.StatusCancelledBg,
                                        contentColor = GeceColors.StatusCancelledText
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (uiState.isRevokingOthers) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = GeceColors.StatusCancelledText
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Logout,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = stringResource(R.string.sessions_btn_logout_others),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2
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
private fun DeviceSessionCard(
    session: DeviceSession,
    locale: Locale,
    unknownDeviceLabel: String,
    neverUsedLabel: String,
    isRevoking: Boolean,
    enabled: Boolean,
    onRevokeClick: () -> Unit
) {
    val displayName = DeviceSessionRules.resolveDeviceDisplayName(session.deviceName, unknownDeviceLabel)
    val lastUsedFormatted = DeviceSessionRules.formatLastUsed(session.lastUsedAt, locale) ?: neverUsedLabel

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ShapeCard,
        colors = CardDefaults.cardColors(containerColor = GeceColors.Surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (session.isCurrent) GeceColors.Accent else GeceColors.Border
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (session.isCurrent) GeceColors.Accent else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (session.isCurrent) Icons.Default.Smartphone else Icons.Default.Devices,
                        contentDescription = null,
                        tint = if (session.isCurrent) GeceColors.OnAccent else GeceColors.TextMain,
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
                            text = displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GeceColors.TextMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (session.isCurrent) {
                            Box(
                                modifier = Modifier
                                    .clip(ShapeBadge)
                                    .background(GeceColors.Accent)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.sessions_badge_current),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GeceColors.OnAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = stringResource(R.string.sessions_last_used_format, lastUsedFormatted),
                        style = MaterialTheme.typography.bodySmall,
                        color = GeceColors.TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!session.isCurrent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onRevokeClick,
                        enabled = enabled,
                        shape = ShapeControl,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        if (isRevoking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = stringResource(R.string.sessions_btn_revoke_one),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
