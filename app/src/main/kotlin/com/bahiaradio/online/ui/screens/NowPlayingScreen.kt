package com.bahiaradio.online.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bahiaradio.online.R
import com.bahiaradio.online.data.StationConfig
import com.bahiaradio.online.ui.RadioUiState
import com.bahiaradio.online.ui.components.LiveWaveformBar
import com.bahiaradio.online.ui.components.PlayControl
import com.bahiaradio.online.ui.components.StationActions
import com.bahiaradio.online.ui.theme.*

@Composable
fun NowPlayingScreen(
    uiState: RadioUiState,
    onTogglePlayPause: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onReconnect: () -> Unit,
    onAnnounceWhatIsPlaying: () -> Unit,
    onShare: () -> Unit,
    onRequestSong: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val metadata = uiState.metadata
    val view = LocalView.current
    LaunchedEffect(uiState.announcementSeq) {
        val message = uiState.whatIsPlayingAnnouncement
        if (uiState.announcementSeq > 0 && !message.isNullOrBlank()) {
            @Suppress("DEPRECATION")
            view.announceForAccessibility(message)
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.TopCenter) {
        val compact = maxHeight < 620.dp
        val artSize = minOf(maxWidth * 0.64f, (maxHeight * 0.37f).coerceIn(152.dp, 348.dp))
        val space = if (compact) 12.dp else 20.dp
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_bahia_logo), null, Modifier.size(36.dp))
                Spacer(Modifier.width(8.dp))
                Text("Bahía Radio", fontFamily = BahiaFont, fontWeight = FontWeight.Bold,
                    fontSize = 21.sp, letterSpacing = (-0.9).sp, color = BahiaTextPrimary,
                    modifier = Modifier.weight(1f))
                IconButton(onClick = onOpenSleepTimer) {
                    Icon(Icons.Rounded.Bedtime, "Temporizador", tint = if (uiState.sleepTimer.isActive) BahiaAccentBlue else BahiaTextPrimary)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Tune, "Ajustes", tint = BahiaTextPrimary)
                }
            }
            Spacer(Modifier.height(space))
            RecordSleeve(uiState, artSize)
            Spacer(Modifier.height(space))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.background(Color(0xFFFFE6E9), CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(7.dp).background(BahiaLiveRed, CircleShape))
                    Spacer(Modifier.width(7.dp))
                    Text(if (metadata.isOnline) "En vivo" else "Sin señal",
                        color = BahiaLiveRed, style = MaterialTheme.typography.labelMedium)
                }
                TextButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.SignalCellularAlt, null, Modifier.size(18.dp))
                    Text(uiState.activeStream.label, color = BahiaTextSecondary)
                    Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(18.dp))
                }
            }
            if (metadata.djName.isNotBlank()) {
                Text("En cabina · ${metadata.djName}", style = MaterialTheme.typography.labelLarge, color = BahiaAccentBlue)
            }
            Spacer(Modifier.height(6.dp))
            AnimatedContent(metadata.currentTrack, label = "pista") { track ->
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        track?.title ?: StationConfig.STATION_NAME,
                        style = MaterialTheme.typography.headlineLarge,
                        fontSize = if ((track?.title?.length ?: 0) > 22) 24.sp else 30.sp,
                        letterSpacing = (-1).sp, textAlign = TextAlign.Center, color = BahiaTextPrimary,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        track?.artist?.ifBlank { null } ?: StationConfig.STATION_SLOGAN,
                        style = MaterialTheme.typography.bodyLarge, fontSize = 18.sp,
                        color = BahiaTextSecondary, textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(space))
            LiveWaveformBar(
                metadata.elapsedSeconds, metadata.durationSeconds, metadata.fetchedAtElapsedRealtimeMs,
                uiState.isPlaying && uiState.preferences.playerEffectsEnabled, BahiaAccentBlue,
            )
            Spacer(Modifier.height(space))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onReconnect) {
                    Icon(Icons.Rounded.Refresh, "Reconectar", tint = BahiaTextSecondary)
                }
                val saved = uiState.isCurrentTrackFavorite
                FilledTonalIconToggleButton(
                    checked = saved, onCheckedChange = { onToggleFavorite() }, enabled = metadata.currentTrack != null,
                    colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                        containerColor = Color.White, checkedContainerColor = Color(0xFFFFE6E9),
                        contentColor = BahiaTextPrimary, checkedContentColor = BahiaLiveRed,
                    ),
                ) {
                    AnimatedContent(saved, label = "favorita") {
                        Icon(if (it) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            if (it) "Quitar de favoritas" else "Guardar en favoritas")
                    }
                }
                PlayControl(uiState, onTogglePlayPause)
                FilledTonalIconButton(onClick = onShare, colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Color.White)) {
                    Icon(Icons.Rounded.Share, "Compartir", tint = BahiaTextPrimary)
                }
                IconButton(onClick = onAnnounceWhatIsPlaying) {
                    Icon(Icons.Rounded.GraphicEq, "¿Qué suena?", tint = BahiaTextSecondary)
                }
            }
            listOfNotNull(
                uiState.statusNotice, uiState.whatIsPlayingAnnouncement,
                uiState.sleepTimer.takeIf { it.isActive }?.let { "Temporizador · ${it.formattedBadge()}" },
            ).forEach {
                Text(it, style = MaterialTheme.typography.labelLarge, color = BahiaAccentBlue,
                    textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
            }
            metadata.nextTrack?.let { next ->
                Row(
                    Modifier.padding(top = space),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, null, Modifier.size(22.dp), tint = BahiaAccentBlue)
                    Text("A continuación", color = BahiaTextPrimary, style = MaterialTheme.typography.labelMedium)
                    Text(next.displayLine, style = MaterialTheme.typography.labelMedium, color = BahiaTextSecondary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(30.dp))
            StationActions(onRequestSong) {
                onOpenUrl(StationConfig.buildWhatsAppGreetingUrl(metadata.currentTrack?.displayLine))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RecordSleeve(state: RadioUiState, size: Dp) {
    val animate = state.preferences.playerEffectsEnabled
    val spin = remember { Animatable(0f) }
    LaunchedEffect(state.isPlaying, animate) {
        if (state.isPlaying && animate) {
            spin.animateTo(spin.value + 360f, infiniteRepeatable(tween(7200, easing = LinearEasing)))
        }
    }
    val reveal = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, tween(740, easing = FastOutSlowInEasing)) }
    val shape = RoundedCornerShape(7)
    Box(Modifier.size(size * 1.33f, size), contentAlignment = Alignment.CenterStart) {
        Canvas(
            Modifier.size(size * 0.94f)
                .graphicsLayer {
                    translationX = size.toPx() * (0.03f + 0.36f * reveal.value)
                    rotationZ = spin.value
                }
                .shadow(8.dp, CircleShape),
        ) {
            val radius = this.size.minDimension / 2
            val black = Color(0xFF090A10)
            val reflection = Color(0xFF383944)
            drawCircle(Brush.sweepGradient(listOf(black, reflection, black, black, reflection, black, black)))
            for (ring in 18..49) {
                drawCircle(Color.White.copy(alpha = 0.14f), radius * ring / 50, style = Stroke(0.45.dp.toPx()))
            }
            drawCircle(Color(0xFFFF9469), radius * 0.28f)
        }
        val fallback = painterResource(R.drawable.bahia)
        AnimatedContent(
            targetState = state.metadata.artworkUrl,
            modifier = Modifier.size(size)
                .shadow(18.dp, shape, spotColor = lerp(BahiaDeepOcean, state.dynamicColors.primaryGlow, 0.65f))
                .clip(shape),
            label = "portada",
        ) { url ->
            AsyncImage(
                model = url, contentDescription = null, modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop, placeholder = fallback, fallback = fallback, error = fallback,
            )
        }
        Icon(
            painterResource(R.drawable.ic_bahia_logo), null, tint = Color.White,
            modifier = Modifier.align(Alignment.BottomStart).padding(size * 0.06f).size(size * 0.12f),
        )
    }
}
