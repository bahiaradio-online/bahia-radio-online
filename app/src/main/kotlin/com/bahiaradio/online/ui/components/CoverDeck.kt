@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package com.bahiaradio.online.ui.components

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.core.*
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.sin
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bahiaradio.online.R
import kotlin.math.abs

// The seven bundled WebP files are reused across tabs. Keep decoded pixels only for
// the lifetime of this composition. Remote artwork stays in Coil's bounded cache.
private val LocalStationImages = staticCompositionLocalOf<MutableMap<Int, ImageBitmap>?> { null }

@Composable
fun StationImages(content: @Composable () -> Unit) {
    val images = remember { mutableMapOf<Int, ImageBitmap>() }
    CompositionLocalProvider(LocalStationImages provides images, content = content)
}

@Composable
internal fun stationPainter(id: Int): BitmapPainter {
    val images = LocalStationImages.current
    val resources = LocalResources.current
    return remember(id, images, resources) {
        val image = images?.getOrPut(id) { ImageBitmap.imageResource(resources, id) }
            ?: ImageBitmap.imageResource(resources, id)
        BitmapPainter(image)
    }
}

val stationCovers = listOf(
    R.drawable.cover0, R.drawable.cover2, R.drawable.cover3, R.drawable.gear3, R.drawable.cover1,
)
private val coverNames = listOf("Frecuencia", "Marea", "Velocidad", "Concierto", "Eclipse")

@Composable
fun CoverDeck(
    selected: Int,
    side: Dp,
    onSelect: (Int) -> Unit,
    onExpand: () -> Unit,
    artworkUrl: String? = null,
    motion: Boolean = true,
    playing: Boolean = false,
    interactive: Boolean = true,
    halo: Color = BahiaBlue,
) {
    val width = if (interactive) Modifier.fillMaxWidth() else Modifier.width(side * 2.1f)
    val ink = Color(0xFFD4FA84)
    val rim = MaterialShapes.Cookie12Sided.toShape()
    val phase = if (motion && playing) rememberInfiniteTransition(label = "Señal").animateFloat(
        0f, 6.283185f, infiniteRepeatable(tween(4800, easing = LinearEasing)), label = "Onda",
    ) else null
    val change: (Int) -> Unit = { onSelect((selected + it + stationCovers.size) % stationCovers.size) }
    val swipe = if (interactive) Modifier.pointerInput(selected) {
        var distance = 0f
        detectHorizontalDragGestures(
            onDragStart = { distance = 0f },
            onHorizontalDrag = { event, dx -> event.consume(); distance += dx },
            onDragEnd = { if (abs(distance) > 24.dp.toPx()) change(if (distance < 0) 1 else -1) },
        )
    } else Modifier
    Box(width.height(side + 46.dp).clip(RoundedCornerShape(36.dp))
        .background(Brush.linearGradient(listOf(halo, BahiaBlue))).then(swipe),
        contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val angle = phase?.value ?: 0f
            val path = Path()
            repeat(9) { line ->
                path.reset()
                for (i in 0..100) {
                    val t = i / 100f
                    val y = size.height * (.46f + .115f * sin(8f * t + angle + line * .18f) + .032f * (line - 4))
                    if (i == 0) path.moveTo(0f, y) else path.lineTo(t * size.width, y)
                }
                drawPath(path, Color(0xFF92CBFF).copy(.58f), style = Stroke(1.5.dp.toPx()))
            }
            drawCircle(ink, 5.dp.toPx(), Offset(size.width * .12f, size.height * .2f))
            drawCircle(ink, 3.dp.toPx(), Offset(size.width * .85f, size.height * .74f))
        }
        val action = if (interactive) Modifier.clickable(role = Role.Button, onClick = onExpand)
            .semantics { contentDescription = "Ampliar reproductor" } else Modifier
        AnimatedContent(selected, transitionSpec = {
            if (motion) (fadeIn(tween(155)) + scaleIn(spring(.63f, 380f), .76f))
                .togetherWith(fadeOut(tween(125)) + scaleOut(tween(155), .85f))
            else EnterTransition.None togetherWith ExitTransition.None
        }, label = "Cambiar portada", modifier = Modifier.padding(bottom = 10.dp)) { index ->
            Box(Modifier.size(side).clip(rim).background(ink).then(action).padding(5.dp).clip(rim)) {
                val art = stationPainter(stationCovers[index])
                val label = if (interactive) coverNames[index] else null
                if (index == 3 && artworkUrl != null) {
                    AsyncImage(artworkUrl, "Portada de la canción", Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop, error = art, placeholder = art)
                } else Image(art, label, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                if (interactive) Icon(Icons.Rounded.OpenInFull, null,
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp).size(30.dp)
                        .background(Color.Black.copy(.54f), CircleShape).padding(7.dp), tint = Color.White)
            }
        }
        if (interactive) {
            listOf(-1, 1).forEach { delta ->
                val previous = delta < 0
                FilledTonalIconButton(
                    onClick = { change(delta) }, shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.align(if (previous) Alignment.CenterStart else Alignment.CenterEnd)
                        .padding(horizontal = 6.dp).size(48.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color(0xFF103380), contentColor = Color.White),
                ) {
                    Icon(if (previous) Icons.AutoMirrored.Rounded.KeyboardArrowLeft else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        if (previous) "Portada anterior" else "Portada siguiente")
                }
            }
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                stationCovers.indices.forEach { i ->
                    val active = selected == i
                    val length by animateDpAsState(if (active) 21.dp else 6.dp,
                        if (motion) spring(.58f, 490f) else snap(), label = "Página")
                    Box(Modifier.width(length).height(6.dp).clip(CircleShape)
                        .background(if (active) ink else Color.White.copy(.52f)))
                }
            }
        }
    }
}

private val BahiaBlue = Color(0xFF08318F)
