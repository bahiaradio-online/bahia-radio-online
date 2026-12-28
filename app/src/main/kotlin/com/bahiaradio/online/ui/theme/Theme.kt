package com.bahiaradio.online.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val BahiaLightColorScheme = lightColorScheme(
    primary = BahiaAccentBlue,
    onPrimary = BahiaSurface,
    secondary = BahiaTealGlow,
    onSecondary = BahiaSurface,
    background = BahiaBackground,
    onBackground = BahiaTextPrimary,
    surface = BahiaSurface,
    onSurface = BahiaTextPrimary,
    surfaceVariant = BahiaSurfaceElevated,
    onSurfaceVariant = BahiaTextSecondary,
    outline = BahiaDivider,
    error = BahiaLiveRed,
)

@Composable
fun BahiaRadioTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = BahiaLightColorScheme,
        typography = BahiaTypography,
        content = content,
    )
}
