package com.bahiaradio.online.ui.components

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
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
import androidx.compose.ui.zIndex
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
    halo: Color = Color(0x6687B9FC),
) {
    var opened by rememberSaveable { mutableStateOf(false) }
    val entry = remember { Animatable(if (motion && !opened) 0f else 1f) }
    LaunchedEffect(motion) {
        opened = true
        if (motion) entry.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) else entry.snapTo(1f)
    }
    val shape = RoundedCornerShape(15)
    val pulse = if (playing && motion) {
        rememberInfiniteTransition(label = "Emisión").animateFloat(
            1f, 1.035f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "Pulso",
        )
    } else null
    val swipe = if (interactive) Modifier.pointerInput(selected) {
        var distance = 0f
        detectHorizontalDragGestures(
            onDragStart = { distance = 0f },
            onHorizontalDrag = { change, delta ->
                change.consume()
                distance += delta
            },
            onDragEnd = {
                if (abs(distance) > 24.dp.toPx()) onSelect((selected + if (distance < 0) 1 else 4) % 5)
            },
        )
    } else Modifier
    Box(
        Modifier.fillMaxWidth().height(side * 1.17f)
            .drawBehind {
                drawCircle(
                    Brush.radialGradient(listOf(halo, halo.copy(alpha = 0f)), radius = size.width * 0.68f),
                    radius = size.width * 0.68f,
                )
            }.then(swipe),
        contentAlignment = Alignment.Center,
    ) {
        stationCovers.forEachIndexed { index, resource ->
            val slot = (index - selected + 7) % 5 - 2
            val position = animateFloatAsState(
                slot.toFloat(), if (motion) spring(0.83f, 190f) else snap(), label = "Portada",
            )
            val action = if (slot == 0) "Ampliar reproductor" else "Portada " +
                if (index == 3 && artworkUrl != null) "de la canción" else coverNames[index]
            val interaction = if (interactive) Modifier.clickable(
                role = Role.Button, onClickLabel = action,
                onClick = { if (slot == 0) onExpand() else onSelect(index) },
            ) else Modifier
            Box(
                Modifier.size(side).zIndex(2f - abs(slot))
                    .graphicsLayer {
                        val offset = position.value * entry.value
                        val distance = abs(offset)
                        translationX = offset * side.toPx() * 0.345f
                        translationY = side.toPx() * (distance * 0.077f - 0.045f)
                        rotationZ = offset * 10f
                        scaleX = (1f - distance * 0.165f) * if (slot == 0) pulse?.value ?: 1f else 1f
                        scaleY = scaleX
                        this.shape = shape
                        shadowElevation = (18f - distance * 5f).dp.toPx()
                        clip = true
                    }.clip(shape).then(interaction),
            ) {
                val image = stationPainter(resource)
                val description = if (interactive) action else null
                if (index == 3 && artworkUrl != null) {
                    AsyncImage(
                        artworkUrl, description, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                        error = image, placeholder = image,
                    )
                } else {
                    Image(image, description, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
                if (interactive && slot == 0) {
                    Icon(
                        Icons.Rounded.OpenInFull,
                        contentDescription = null,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)
                            .size(32.dp).background(Color.Black.copy(alpha = 0.48f), CircleShape).padding(8.dp),
                        tint = Color.White,
                    )
                }
            }
        }
    }
}
