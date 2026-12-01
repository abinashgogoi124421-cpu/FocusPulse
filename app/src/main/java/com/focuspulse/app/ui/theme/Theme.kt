package com.focuspulse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkScheme = darkColorScheme(
    primary = Primary,
    secondary = Secondary,
    tertiary = Accent,
    background = Bg,
    surface = Surface,
    surfaceVariant = SurfaceHigh,
    onPrimary = Bg,
    onSecondary = Bg,
    onBackground = OnBg,
    onSurface = OnBg,
    error = Warn
)

@Composable
fun FocusPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        typography = AppTypography,
        content = content
    )
}
