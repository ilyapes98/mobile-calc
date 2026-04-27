package com.example.task1calculator.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.task1calculator.data.theme.ThemeSettings

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FD1FF),
    onPrimary = Color(0xFF003549),
    secondaryContainer = Color(0xFF2B2B2B),
    onSecondaryContainer = Color(0xFFEAEAEA),
    tertiaryContainer = Color(0xFF1F2A33),
    onTertiaryContainer = Color(0xFFE6F2FF),
    surfaceVariant = Color(0xFF222222),
    onSurfaceVariant = Color(0xFFEAEAEA),
    background = Color(0xFF121212),
    onBackground = Color(0xFFEAEAEA),
    error = Color(0xFFFF6B6B)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF00658A),
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFE9EEF2),
    onSecondaryContainer = Color(0xFF1A1A1A),
    tertiaryContainer = Color(0xFFE7F1FF),
    onTertiaryContainer = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFF1A1A1A),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1A1A1A),
    error = Color(0xFFB3261E)
)

@Composable
fun Task1CalculatorTheme(
    settings: ThemeSettings? = null,
    useDarkTheme: Boolean = settings?.isDarkMode ?: isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val scheme = if (useDarkTheme) {
        DarkColors.copy(primary = settings?.accentColorArgb?.let { Color(it) } ?: DarkColors.primary)
    } else {
        LightColors.copy(primary = settings?.accentColorArgb?.let { Color(it) } ?: LightColors.primary)
    }
    LaunchedEffect(view, useDarkTheme, scheme.primary) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = scheme.primary.toArgb()
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = !useDarkTheme
    }
    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}

