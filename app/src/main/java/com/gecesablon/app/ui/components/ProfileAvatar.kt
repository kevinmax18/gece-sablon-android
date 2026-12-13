package com.gecesablon.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.gecesablon.app.BuildConfig
import com.gecesablon.app.R
import com.gecesablon.app.core.util.ProfileRules

/**
 * Komponen avatar bersama berbasis Coil.
 * Menampilkan foto dari BASE_URL + "storage/" + avatarPath, atau [fallback] bila kosong/gagal.
 */
@Composable
fun ProfileAvatar(
    avatarPath: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    fallback: @Composable () -> Unit
) {
    val avatarUrl = ProfileRules.buildAvatarUrl(
        baseUrl = BuildConfig.BASE_URL,
        avatarPath = avatarPath
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (avatarUrl != null) {
            SubcomposeAsyncImage(
                model = avatarUrl,
                contentDescription = stringResource(R.string.edit_profile_avatar_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                },
                error = {
                    fallback()
                }
            )
        } else {
            fallback()
        }
    }
}
