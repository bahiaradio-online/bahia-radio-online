package com.bahiaradio.online.ui.theme

import com.bahiaradio.online.data.RadioColor
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext

private val Day = expressiveLightColorScheme().copy(
    primary = Color(0xFF164ACB), onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E3FF), onPrimaryContainer = Color(0xFF082D82),
    secondary = Color(0xFF425A80), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE7FC), onSecondaryContainer = Color(0xFF122F5F),
    tertiary = Color(0xFF476600), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD5F790), onTertiaryContainer = Color(0xFF1D3000),
    background = Color(0xFFF3F6FF), onBackground = Color(0xFF101D37),
    surface = Color(0xFFFBFCFF), onSurface = Color(0xFF101D37),
    surfaceVariant = Color(0xFFE4ECFC), onSurfaceVariant = Color(0xFF485773),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFEEF3FF),
    surfaceContainer = Color(0xFFE9F0FF), surfaceContainerHigh = Color(0xFFE1EAFD),
    surfaceContainerHighest = Color(0xFFDBE5F9),
    outline = Color(0xFF536280), outlineVariant = Color(0xFFBFCDE4),
    error = Color(0xFFB22D12), surfaceTint = BahiaAction,
)
private val Night = darkColorScheme(
    primary = Color(0xFFAAC7FF), onPrimary = Color(0xFF002765),
    primaryContainer = Color(0xFF244584), onPrimaryContainer = Color(0xFFDDE8FF),
    secondary = Color(0xFFB3C7ED), onSecondary = BahiaInk,
    secondaryContainer = Color(0xFF2D4268), onSecondaryContainer = Color(0xFFE3ECFF),
    tertiary = Color(0xFFD5F790), onTertiary = Color(0xFF1D3000),
    tertiaryContainer = Color(0xFF354E18), onTertiaryContainer = Color(0xFFD5F790),
    background = Color(0xFF0B1220), onBackground = Color(0xFFE8EEFF),
    surface = Color(0xFF141F32), onSurface = Color(0xFFE8EEFF),
    surfaceVariant = Color(0xFF22304A), onSurfaceVariant = Color(0xFFBDCAE2),
    surfaceContainerLowest = Color(0xFF060D1A), surfaceContainerLow = Color(0xFF141F32),
    surfaceContainer = Color(0xFF19263C), surfaceContainerHigh = Color(0xFF22304A),
    surfaceContainerHighest = Color(0xFF293A56),
    outline = Color(0xFFA8B9D7), outlineVariant = Color(0xFF3F506B),
    error = Color(0xFFFF926C), surfaceTint = Color(0xFFAAC7FF),
)

// Keep the station within the ocean-blue family even for very warm album artwork.
private fun oceanSeed(color: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    val hue = if (hsv[1] < .16f) 222f else hsv[0].coerceIn(196f, 230f)
    return Color.hsv(hue, .92f, .76f)
}

@Composable
fun BahiaRadioTheme(
    dark: Boolean = isSystemInDarkTheme(),
    artwork: Color? = null,
    color: RadioColor = RadioColor.AUTO,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val device = if (Build.VERSION.SDK_INT >= 31) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else null
    val seed = artwork ?: device?.primary ?: BahiaAction
    val palette = remember(dark, seed, color) {
        val base = if (dark) Night else Day
        val ocean = oceanSeed(seed)
        val primary = if (color == RadioColor.AUTO)
            lerp(base.primary, ocean, if (dark) .09f else .32f)
        else Color(if (dark) color.night else color.day)
        val paper = if (dark) Color(0xFF0B0F16) else Color(0xFFFDFDFF)
        val panel = lerp(paper, primary, if (dark) .21f else .145f)
        val golden = color == RadioColor.AUTO || color == RadioColor.OCEAN
        base.copy(
            primary = primary,
            onPrimary = if (dark) Color(0xFF071426) else Color.White,
            primaryContainer = panel, onPrimaryContainer = if (dark) base.onSurface else primary,
            secondaryContainer = lerp(paper, primary, .113f),
            tertiaryContainer = if (golden) (if (dark) Color(0xFF503810) else Color(0xFFFFE3AA)) else panel,
            onTertiaryContainer = if (golden) (if (dark) Color(0xFFFFDA92) else Color(0xFF412A00)) else base.onSurface,
            surface = lerp(paper, primary, .022f),
            surfaceVariant = lerp(paper, primary, .10f),
            surfaceContainerLow = lerp(paper, primary, .04f),
            surfaceContainer = lerp(paper, primary, .067f),
            surfaceContainerHigh = lerp(paper, primary, .097f),
            surfaceContainerHighest = panel,
            background = lerp(paper, primary, .028f),
            surfaceTint = primary,
        )
    }
    MaterialExpressiveTheme(colorScheme = palette, motionScheme = MotionScheme.expressive(), typography = BahiaTypography) {
        CompositionLocalProvider(LocalContentColor provides palette.onBackground, content = content)
    }
}
