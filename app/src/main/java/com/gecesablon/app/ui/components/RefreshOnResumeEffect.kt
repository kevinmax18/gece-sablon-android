package com.gecesablon.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.gecesablon.app.core.util.DataRefreshManager
import com.gecesablon.app.core.util.DataSourceKey

/**
 * Memicu [onRefresh] satu kali saat layar kembali aktif (ON_RESUME atau kembali dari backstack)
 * apabila ada sumber data pada [keys] yang ditandai kedaluwarsa oleh [DataRefreshManager].
 * Tidak memicu pemuatan ulang bila tidak ada perubahan data.
 */
@Composable
fun RefreshOnResumeEffect(
    refreshManager: DataRefreshManager,
    vararg keys: DataSourceKey,
    onRefresh: () -> Unit
) {
    val compositeKey = keys.joinToString(",") { it.name }
    var lastHandledVersion by rememberSaveable(compositeKey) {
        mutableLongStateOf(keys.sumOf { refreshManager.versionOf(it) })
    }
    val latestOnRefresh by rememberUpdatedState(onRefresh)
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, compositeKey) {
        val checkAndRefresh = {
            val currentVersion = keys.sumOf { refreshManager.versionOf(it) }
            if (currentVersion > lastHandledVersion) {
                lastHandledVersion = currentVersion
                latestOnRefresh()
            }
        }

        // Tangani kasus ketika composable sempat lepas dari komposisi saat berada di backstack
        checkAndRefresh()

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                checkAndRefresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
