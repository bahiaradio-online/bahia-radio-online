package com.bahiaradio.online.ui.theme

import androidx.compose.ui.graphics.Color

val BahiaBackground = Color(0xFFF5F7FA)
val BahiaSurface = Color(0xFFFFFFFF)
val BahiaSurfaceElevated = Color(0xFFE9EFF7)
val BahiaAccent = Color(0xFF145CEA)
val BahiaDeepOcean = Color(0xFF0D2E66)
val BahiaTealGlow = Color(0xFF424E90)
val BahiaLiveRed = Color(0xFFDA321B)
val BahiaTextPrimary = Color(0xFF101216)
val BahiaTextSecondary = Color(0xFF525B68)
val BahiaTextMuted = Color(0xFF626D7B)
val BahiaDivider = Color(0xFFE0E5EB)

data class DynamicBackdropColors(
    val primaryGlow: Color = BahiaDeepOcean,
    val secondaryGlow: Color = BahiaTealGlow,
    val accent: Color = BahiaAccent,
)
