package com.gecesablon.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import com.gecesablon.app.R
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.ui.theme.GeceColors
import kotlinx.coroutines.launch

/**
 * Meminta izin POST_NOTIFICATIONS pada Android 13+ dengan dialog penjelasan singkat
 * setelah pengguna login dan berada di layar Beranda.
 * Bila ditolak, aplikasi tetap berjalan normal dan notifikasi dalam aplikasi tetap tersedia.
 */
@Composable
fun NotificationPermissionRequester(
    sessionStore: SessionStore,
    enabled: Boolean
) {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val promptShown by sessionStore.notificationPromptShown.collectAsState(initial = true)
    var showRationaleDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        // Baik diizinkan maupun ditolak, aplikasi tetap berjalan normal
    }

    LaunchedEffect(enabled, promptShown) {
        if (!enabled || promptShown) return@LaunchedEffect
        val alreadyGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!alreadyGranted) {
            showRationaleDialog = true
        } else {
            sessionStore.setNotificationPromptShown(true)
        }
    }

    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = {
                showRationaleDialog = false
                scope.launch { sessionStore.setNotificationPromptShown(true) }
            },
            containerColor = GeceColors.Surface,
            title = {
                Text(
                    text = stringResource(R.string.notification_permission_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = GeceColors.TextMain
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.notification_permission_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GeceColors.TextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRationaleDialog = false
                        scope.launch { sessionStore.setNotificationPromptShown(true) }
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GeceColors.PrimaryInk,
                        contentColor = GeceColors.Surface
                    )
                ) {
                    Text(text = stringResource(R.string.notification_permission_allow))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRationaleDialog = false
                        scope.launch { sessionStore.setNotificationPromptShown(true) }
                    }
                ) {
                    Text(
                        text = stringResource(R.string.notification_permission_later),
                        color = GeceColors.TextMuted
                    )
                }
            }
        )
    }
}
