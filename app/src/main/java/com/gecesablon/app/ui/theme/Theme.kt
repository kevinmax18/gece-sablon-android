package com.gecesablon.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.gecesablon.app.core.util.AppPreferencesRules
import com.gecesablon.app.data.model.ThemeMode

private val GeceLightColorScheme = lightColorScheme(
    primary = LightGeceColorPalette.primaryInk,
    onPrimary = LightGeceColorPalette.background,
    primaryContainer = LightGeceColorPalette.surface,
    onPrimaryContainer = LightGeceColorPalette.textMain,
    secondary = LightGeceColorPalette.accent,
    onSecondary = LightGeceColorPalette.onAccent,
    secondaryContainer = LightGeceColorPalette.accent,
    onSecondaryContainer = LightGeceColorPalette.onAccent,
    tertiary = LightGeceColorPalette.primaryInk,
    onTertiary = LightGeceColorPalette.background,
    background = LightGeceColorPalette.background,
    onBackground = LightGeceColorPalette.textMain,
    surface = LightGeceColorPalette.surface,
    onSurface = LightGeceColorPalette.textMain,
    surfaceVariant = LightGeceColorPalette.statusReadyBg,
    onSurfaceVariant = LightGeceColorPalette.textMuted,
    outline = LightGeceColorPalette.border,
    outlineVariant = LightGeceColorPalette.border,
    error = ErrorRed,
    onError = Color.White
)

private val GeceDarkColorScheme = darkColorScheme(
    primary = DarkGeceColorPalette.primaryInk,
    onPrimary = DarkGeceColorPalette.onAccent,
    primaryContainer = DarkGeceColorPalette.surface,
    onPrimaryContainer = DarkGeceColorPalette.textMain,
    secondary = DarkGeceColorPalette.accent,
    onSecondary = DarkGeceColorPalette.onAccent,
    secondaryContainer = DarkGeceColorPalette.accent,
    onSecondaryContainer = DarkGeceColorPalette.onAccent,
    tertiary = DarkGeceColorPalette.primaryInk,
    onTertiary = DarkGeceColorPalette.onAccent,
    background = DarkGeceColorPalette.background,
    onBackground = DarkGeceColorPalette.textMain,
    surface = DarkGeceColorPalette.surface,
    onSurface = DarkGeceColorPalette.textMain,
    surfaceVariant = DarkGeceColorPalette.statusReadyBg,
    onSurfaceVariant = DarkGeceColorPalette.textMuted,
    outline = DarkGeceColorPalette.border,
    outlineVariant = DarkGeceColorPalette.border,
    error = DarkErrorRed,
    onError = DarkOnError
)

@Composable
fun GeceSablonTheme(
    themeMode: ThemeMode = ThemeMode.SISTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = AppPreferencesRules.isDarkTheme(
        mode = themeMode,
        isSystemInDarkTheme = isSystemInDarkTheme()
    )
    val colorScheme = if (darkTheme) GeceDarkColorScheme else GeceLightColorScheme
    val gecePalette = if (darkTheme) DarkGeceColorPalette else LightGeceColorPalette

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalGeceColorPalette provides gecePalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
