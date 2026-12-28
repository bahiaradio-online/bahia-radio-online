package com.bahiaradio.online.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = BahiaAction, onPrimary = Color.White,
    secondary = Color(0xFF14597A), onSecondary = Color.White,
    background = Color(0xFFF5F7FA), onBackground = BahiaInk,
    surface = Color.White, onSurface = BahiaInk,
    surfaceVariant = Color(0xFFE9EFF7), onSurfaceVariant = Color(0xFF525B68),
    surfaceContainer = Color.White, surfaceContainerHigh = Color.White,
    outline = Color(0xFF626D7B), outlineVariant = Color(0xFFE0E5EB),
    error = BahiaSignal,
)

private val Dark = darkColorScheme(
    primary = Color(0xFF86B7FF), onPrimary = BahiaInk,
    secondary = Color(0xFF99C5EA), onSecondary = BahiaInk,
    background = BahiaInk, onBackground = Color(0xFFF5F7FA),
    surface = Color(0xFF1C2027), onSurface = Color(0xFFF5F7FA),
    surfaceVariant = Color(0xFF293443), onSurfaceVariant = Color(0xFFC1CBD9),
    surfaceContainer = Color(0xFF1C2027), surfaceContainerHigh = Color(0xFF252D38),
    outline = Color(0xFFA3AEBF), outlineVariant = Color(0xFF38414D),
    error = Color(0xFFFF926C),
)

@Composable
fun BahiaRadioTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val palette = if (dark) Dark else Light
    MaterialTheme(colorScheme = palette, typography = BahiaTypography) {
        CompositionLocalProvider(LocalContentColor provides palette.onBackground, content = content)
    }
}
