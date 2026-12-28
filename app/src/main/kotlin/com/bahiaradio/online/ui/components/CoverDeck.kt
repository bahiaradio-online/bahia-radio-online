@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package com.bahiaradio.online.ui.components

import androidx.compose.animation.core.*
import androidx.compose.animation.*
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.ui.draw.shadow
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import com.bahiaradio.online.data.CoverShape

// The bundled WebP files are reused across tabs. Keep decoded pixels only for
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

internal data class Sleeve(val title: String, val image: Int, val loop: Int? = null)
internal val gallery = listOf(
    Sleeve("Pacífico", R.drawable.pacifico),
    Sleeve("Marea", R.drawable.cover2),
    Sleeve("Velocidad", R.drawable.cover3),
    Sleeve("Canción actual", R.drawable.gear3),
    Sleeve("Eclipse", R.drawable.cover1),
    Sleeve("Frecuencia", R.drawable.cover0),
    Sleeve("Oleaje", R.drawable.poster0, R.raw.loop0),
    Sleeve("Fuego", R.drawable.poster1, R.raw.loop1),
    Sleeve("Aurora", R.drawable.poster2, R.raw.loop2),
    Sleeve("Órbita", R.drawable.poster3, R.raw.loop3),
)

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
private fun SilentLoop(id: Int) {
    val app = LocalContext.current.applicationContext
    var player by remember(id) { mutableStateOf<ExoPlayer?>(null) }
    var ready by remember(id) { mutableStateOf(false) }
    LifecycleResumeEffect(id) {
        val video = ExoPlayer.Builder(app).build()
        video.volume = 0f
        video.repeatMode = Player.REPEAT_MODE_ONE
        video.addListener(object : Player.Listener {
            override fun onRenderedFirstFrame() { ready = true }
            override fun onPlayerError(error: PlaybackException) { ready = false }
        })
        video.setMediaItem(MediaItem.fromUri("android.resource://${app.packageName}/$id"))
        video.prepare()
        video.play()
        player = video
        onPauseOrDispose {
            player = null
            ready = false
            video.release()
        }
    }
    player?.let {
        PlayerSurface(it, Modifier.fillMaxSize().graphicsLayer { alpha = if (ready) 1f else 0f },
            surfaceType = SURFACE_TYPE_TEXTURE_VIEW)
    }
}

@Composable
internal fun CoverArt(index: Int, artworkUrl: String?, animate: Boolean) {
    val cover = gallery[index]
    if (cover.loop == null) {
        val fallback = stationPainter(cover.image)
        AsyncImage(artworkUrl.takeIf { index == 3 }, null, Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop, fallback = fallback, placeholder = fallback, error = fallback)
    } else {
        // Decode large video posters at display size, off the UI thread.
        AsyncImage(cover.image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
    if (animate && cover.loop != null) {
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(Modifier.requiredSize(maxOf(maxHeight, maxWidth))) { SilentLoop(cover.loop) }
        }
    }
}

@Composable
internal fun frameShape(frame: CoverShape) = when (frame) {
    CoverShape.SLEEVE -> RoundedCornerShape(34.dp)
    CoverShape.DISC -> CircleShape
    CoverShape.COOKIE -> MaterialShapes.Cookie12Sided.toShape()
}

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
    frame: CoverShape = CoverShape.SLEEVE,
    badge: @Composable () -> Unit = {},
) {
    val change: (Int) -> Unit = { onSelect((selected + it + gallery.size) % gallery.size) }
    val swipe = if (interactive) Modifier.pointerInput(selected) {
        var distance = 0f
        detectHorizontalDragGestures(
            onDragStart = { distance = 0f },
            onHorizontalDrag = { event, dx -> event.consume(); distance += dx },
            onDragEnd = { if (abs(distance) > 24.dp.toPx()) change(if (distance < 0) 1 else -1) },
        )
    } else Modifier
    val panel = RoundedCornerShape(36.dp)
    val rim = frameShape(frame)
    val size = if (interactive) Modifier.fillMaxWidth().height(side) else Modifier.size(side)
    Box(size.shadow(if (interactive) 9.dp else 0.dp, panel).clip(panel)
        .background(MaterialTheme.colorScheme.secondaryContainer).then(swipe),
        contentAlignment = Alignment.Center) {
        val sleeve = if (frame == CoverShape.SLEEVE) Modifier.fillMaxSize() else Modifier.size(side - 18.dp)
        val action = if (interactive) Modifier.clickable(role = Role.Button, onClick = onExpand)
            .semantics { contentDescription = "Ampliar reproductor" } else Modifier
        AnimatedContent(selected, transitionSpec = {
            if (motion) (fadeIn(tween(210)) + scaleIn(spring(.74f, 310f), .91f))
                .togetherWith(fadeOut(tween(140)) + scaleOut(tween(150), 1.04f))
            else EnterTransition.None togetherWith ExitTransition.None
        }, label = "Cambiar portada", modifier = Modifier.then(action)) { index ->
            Box(sleeve.clip(rim)) { CoverArt(index, artworkUrl, motion && playing && selected == index) }
        }
        if (!interactive) return@Box
        val glass = Color(0xA311182B)
        Box(Modifier.align(Alignment.TopStart).padding(12.dp)) { badge() }
        IconButton(onClick = onExpand, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
            .background(glass, CircleShape)) {
            Icon(Icons.Rounded.OpenInFull, "Ver a pantalla completa", tint = Color.White, modifier = Modifier.size(19.dp))
        }
        listOf(-1, 1).forEach { delta ->
            val previous = delta < 0
            FilledTonalIconButton(
                onClick = { change(delta) }, shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.align(if (previous) Alignment.CenterStart else Alignment.CenterEnd)
                    .padding(horizontal = 10.dp).size(48.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = glass, contentColor = Color.White),
            ) {
                Icon(if (previous) Icons.AutoMirrored.Rounded.KeyboardArrowLeft else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    if (previous) "Portada anterior" else "Portada siguiente")
            }
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 15.dp).background(glass, CircleShape)
            .semantics { contentDescription = gallery[selected].title + ", ${selected+1} de ${gallery.size}" }
            .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            gallery.indices.forEach { i ->
                val active = selected == i
                val length by animateDpAsState(if (active) 20.dp else 5.dp,
                    if (motion) spring(.58f, 490f) else snap(), label = "Página")
                Box(Modifier.width(length).height(5.dp).clip(CircleShape)
                    .background(if (active) Color(0xFFFFC453) else Color.White.copy(.74f)))
            }
        }
    }
}
