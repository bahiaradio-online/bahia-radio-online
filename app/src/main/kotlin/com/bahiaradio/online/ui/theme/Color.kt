package com.bahiaradio.online.ui.theme

import androidx.compose.ui.graphics.Color

val BahiaBackground = Color(0xFFF8F9FD)
val BahiaSurface = Color(0xFFFFFFFF)
val BahiaSurfaceElevated = Color(0xFFEBEFFF)
val BahiaAccentBlue = Color(0xFF3856ED)
val BahiaDeepOcean = Color(0xFF0D2E66)
val BahiaTealGlow = Color(0xFF424E90)
val BahiaLiveRed = Color(0xFFD02246)
val BahiaTextPrimary = Color(0xFF11172C)
val BahiaTextSecondary = Color(0xFF59637C)
val BahiaTextMuted = Color(0xFF626B83)
val BahiaDivider = Color(0xFFE3E6F0)

data class DynamicBackdropColors(
    val primaryGlow: Color = BahiaDeepOcean,
    val secondaryGlow: Color = BahiaTealGlow,
    val accent: Color = BahiaAccentBlue,
)
