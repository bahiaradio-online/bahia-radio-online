package com.bahiaradio.online.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BahiaBackground @Composable get() = MaterialTheme.colorScheme.background
val BahiaSurface @Composable get() = MaterialTheme.colorScheme.surface
val BahiaSurfaceElevated @Composable get() = MaterialTheme.colorScheme.surfaceVariant
val BahiaAccent @Composable get() = MaterialTheme.colorScheme.primary
val BahiaTextPrimary @Composable get() = MaterialTheme.colorScheme.onSurface
val BahiaTextSecondary @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
val BahiaTextMuted @Composable get() = MaterialTheme.colorScheme.outline
val BahiaDivider @Composable get() = MaterialTheme.colorScheme.outlineVariant
val BahiaLiveRed @Composable get() = MaterialTheme.colorScheme.error

// Solid buttons use white lettering in either theme.
val BahiaAction = Color(0xFF164ACB)
val BahiaInk = Color(0xFF101D37)
val BahiaSignal = Color(0xFFDA321B)

data class DynamicBackdropColors(
    val primaryGlow: Color = Color(0xFF0D2E66),
    val secondaryGlow: Color = Color(0xFF14597A),
    val accent: Color = BahiaAction,
)
