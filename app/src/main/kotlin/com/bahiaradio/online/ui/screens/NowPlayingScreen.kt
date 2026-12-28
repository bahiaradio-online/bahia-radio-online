@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package com.bahiaradio.online.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bahiaradio.online.R
import com.bahiaradio.online.data.*
import com.bahiaradio.online.ui.RadioUiState
import com.bahiaradio.online.ui.components.*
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
    onStream: (StreamPreference) -> Unit,
    onProfile: (AudioProfile) -> Unit,
    onAlarm: () -> Unit,
    onStyle: (RadioStyle) -> Unit,
    onSchedule: () -> Unit = {},
    onExpanded: (Boolean) -> Unit = {},
) {
    val metadata = uiState.metadata
    val view = LocalView.current
    val style = uiState.preferences.style
    val cover = style.cover.takeIf { it in gallery.indices } ?: 0
    var focus by rememberSaveable { mutableStateOf(false) }
    var more by remember { mutableStateOf(false) }
    var signal by remember { mutableStateOf(false) }
    var profiles by remember { mutableStateOf(false) }
    val effects = uiState.preferences.playerEffectsEnabled
    val title = metadata.currentTrack?.title ?: StationConfig.STATION_NAME
    val artist = metadata.currentTrack?.artist?.ifBlank { null } ?: StationConfig.STATION_SLOGAN

    LaunchedEffect(uiState.announcementSeq) {
        val message = uiState.whatIsPlayingAnnouncement
        if (uiState.announcementSeq > 0 && !message.isNullOrBlank()) {
            @Suppress("DEPRECATION")
            view.announceForAccessibility(message)
        }
    }

    androidx.activity.compose.BackHandler(focus) { focus = false }
    LaunchedEffect(focus) { onExpanded(focus) }
    val scroll = rememberScrollState()
    SharedTransitionLayout(Modifier.fillMaxSize()) {
        AnimatedContent(focus, transitionSpec = {
            if (effects) fadeIn(tween(200)) togetherWith fadeOut(tween(140))
            else EnterTransition.None togetherWith ExitTransition.None
        }, label = "Vista inmersiva") { expanded ->
            val shared = if (effects) Modifier.sharedElement(
                rememberSharedContentState("portada"), animatedVisibilityScope = this,
                boundsTransform = { _, _ -> spring(.85f, 440f) }) else Modifier
            if (expanded) {
                Box(Modifier.fillMaxSize().background(Color.Black).semantics { paneTitle = "Reproductor a pantalla completa" }) {
                    Box(shared.fillMaxSize()) { CoverArt(cover, metadata.artworkUrl) }
                    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(0.3f),
                        Color.Transparent, Color.Black.copy(0.95f)))).statusBarsPadding().padding(16.dp)) {
                        IconButton(onClick = { focus = false }, modifier = Modifier.background(Color.Black.copy(0.42f), CircleShape)) {
                            Icon(Icons.Rounded.KeyboardArrowDown, "Salir de pantalla completa", tint = Color.White)
                        }
                        Spacer(Modifier.weight(1f))
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(BahiaInk.copy(.92f)).verticalScroll(rememberScrollState()).padding(18.dp)) {
                            Text(title, color = Color.White, style = MaterialTheme.typography.headlineLarge,
                                maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Text(artist, color = Color.White, style = MaterialTheme.typography.bodyLarge, maxLines = 2)
                            Spacer(Modifier.height(22.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                                PlayControl(uiState, onTogglePlayPause, compact = true)
                                LiveWaveformBar(metadata.elapsedSeconds, metadata.durationSeconds, metadata.fetchedAtElapsedRealtimeMs,
                                    uiState.isPlaying && effects, Color.White, Modifier.weight(1f))
                                IconButton(onClick = onShare) { Icon(Icons.Rounded.Share, "Compartir Bahía Radio en vivo", tint = Color.White) }
                            }
                        }
                    }
                }
            } else BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.TopCenter) {
                val wide = maxWidth >= 642.dp
                val artWidth = if (wide) maxWidth * .49f else minOf(maxWidth, 600.dp)
                val panelWidth = if (wide) maxWidth - artWidth else artWidth
                val side = if (wide) minOf(artWidth - 44.dp, (maxHeight - 105.dp).coerceAtLeast(210.dp))
                    else minOf(artWidth - 44.dp, (maxHeight * .40f).coerceIn(212.dp, 410.dp))
                val space = if (maxHeight < 620.dp) 14.dp else 22.dp
                Column(Modifier.width(if (wide) maxWidth else artWidth).verticalScroll(scroll)
                    .padding(top = 12.dp, bottom = 24.dp)) {
                    Row(Modifier.padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ic_bahia_logo), null, Modifier.size(42.dp))
                        Spacer(Modifier.width(11.dp))
                        Text(if (this@BoxWithConstraints.maxWidth < 355.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.2f) "Bahía" else "Bahía Radio", fontFamily = BahiaFont, fontWeight = FontWeight.Bold,
                            fontSize = 22.sp, letterSpacing = (-1).sp, color = BahiaTextPrimary,
                            modifier = Modifier.weight(1f))
                        IconButton(onClick = onAnnounceWhatIsPlaying, shapes = IconButtonDefaults.shapes()) {
                            Icon(Icons.Rounded.GraphicEq, "Anunciar qué está sonando", tint = BahiaAccent)
                        }
                        FilledTonalIconButton(onClick = onOpenSettings, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Rounded.Tune, "Ajustes y personalización") }
                        Spacer(Modifier.width(6.dp))
                        Box {
                            FilledTonalIconButton(onClick = { more = true }, shapes = IconButtonDefaults.shapes()) {
                                Icon(Icons.Rounded.MoreHoriz, "Más opciones de la radio")
                            }
                            DropdownMenu(expanded = more, onDismissRequest = { more = false },
                                shape = RoundedCornerShape(24.dp), containerColor = BahiaSurface) {
                                DropdownMenuItem(text = { Text("Vista inmersiva") }, leadingIcon = { Icon(Icons.Rounded.Fullscreen, null) },
                                    onClick = { more = false; focus = true })
                                DropdownMenuItem(text = { Text("Programación") }, leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
                                    onClick = { more = false; onSchedule() })
                                DropdownMenuItem(text = { Text("Despertador") }, leadingIcon = { Icon(Icons.Rounded.Alarm, null) },
                                    onClick = { more = false; onAlarm() })
                                DropdownMenuItem(text = { Text("Reconectar") }, leadingIcon = { Icon(Icons.Rounded.Refresh, null) },
                                    onClick = { more = false; onReconnect() })
                            }
                        }
                    }
                    Spacer(Modifier.height(space))
                    val artwork: @Composable () -> Unit = {
                        Box(Modifier.padding(horizontal = 22.dp)) {
                            CoverDeck(cover, side, { onStyle(style.copy(cover = it)) }, { focus = true },
                                metadata.artworkUrl, effects,
                                frame = style.shape, artworkModifier = shared) {
                                FilledTonalButton(onClick = { signal = true }, shapes = ButtonDefaults.shapes(),
                                    modifier = Modifier.widthIn(max = (artWidth - 136.dp).coerceAtMost(310.dp))
                                        .semantics {
                                            contentDescription = "Cambiar señal de audio"
                                            stateDescription = (if (metadata.isOnline) "En vivo" else "Sin señal") +
                                                ", " + uiState.activeStream.label
                                        },
                                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xCC0E172B), contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 14.dp)) {
                                    Row(Modifier.clearAndSetSemantics {}, verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Sensors, null, Modifier.size(18.dp), tint = Color(0xFFFFC453))
                                        Spacer(Modifier.width(7.dp))
                                        if (!metadata.isOnline || artWidth >= 380.dp &&
                                            androidx.compose.ui.platform.LocalDensity.current.fontScale <= 1.1f) {
                                            Text(if (metadata.isOnline) "En vivo · " else "Sin señal", style = MaterialTheme.typography.labelLarge)
                                        }
                                        if (metadata.isOnline) Text(uiState.activeStream.label, style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(17.dp))
                                    }
                                }
                                ChoiceMenu(signal, { signal = false }, StreamPreference.entries, uiState.preferences.streamPreference,
                                    { it.label }, { it.description }, onStream)
                            }
                        }
                    }
                    val playback: @Composable () -> Unit = {
                        Column(Modifier.width(panelWidth), horizontalAlignment = Alignment.CenterHorizontally) {
                            if (metadata.djName.isNotBlank()) {
                                Text("En cabina · ${metadata.djName}", style = MaterialTheme.typography.labelLarge, color = BahiaAccent)
                            }
                            Spacer(Modifier.height(3.dp))
                            AnimatedContent(title to artist, label = "Pista") { (song, singer) ->
                                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).semantics(mergeDescendants = true) {
                                    heading()
                                    liveRegion = LiveRegionMode.Polite
                                }, horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(song, style = MaterialTheme.typography.headlineLarge,
                                        fontSize = if (song.length > 22) 27.sp else 32.sp,
                                        letterSpacing = (-1.3).sp, textAlign = TextAlign.Center, color = BahiaTextPrimary)
                                    Spacer(Modifier.height(5.dp))
                                    Text(singer, style = MaterialTheme.typography.bodyLarge, fontSize = 18.sp,
                                        color = BahiaTextSecondary, textAlign = TextAlign.Center)
                                }
                            }
                            Spacer(Modifier.height(space))
                            LiveWaveformBar(metadata.elapsedSeconds, metadata.durationSeconds, metadata.fetchedAtElapsedRealtimeMs,
                                uiState.isPlaying && effects, BahiaAccent, Modifier.padding(horizontal = 34.dp))
                            Spacer(Modifier.height(space))
                            val controlsWidth = minOf(panelWidth - if (panelWidth < 360.dp) 12.dp else 32.dp, 420.dp)
                            val playWidth = (controlsWidth - 220.dp).coerceIn(64.dp, 108.dp)
                            HorizontalFloatingToolbar(
                                expanded = true,
                                modifier = Modifier.semantics { isTraversalGroup = true },
                                expandedShadowElevation = 3.dp,
                                colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                                    toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                contentPadding = PaddingValues(8.dp),
                            ) {
                                Row(Modifier.width(controlsWidth - 16.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = onOpenSleepTimer, shapes = IconButtonDefaults.shapes(),
                                        modifier = Modifier.semantics {
                                            stateDescription = if (uiState.sleepTimer.isActive) "Activo" else "Desactivado"
                                        }) {
                                        Icon(Icons.Rounded.Bedtime, "Temporizador de apagado",
                                            tint = if (uiState.sleepTimer.isActive) BahiaAccent else BahiaTextSecondary)
                                    }
                                    val saved = uiState.isCurrentTrackFavorite
                                    val track = metadata.currentTrack
                                    IconToggleButton(checked = saved,
                                        onCheckedChange = { onToggleFavorite() }, enabled = track != null,
                                        modifier = Modifier.semantics {
                                            contentDescription = when {
                                                track == null -> "Guardar en favoritas"
                                                saved -> "Quitar ${track.title} de favoritas"
                                                else -> "Guardar ${track.title} en favoritas"
                                            }
                                            stateDescription = when {
                                                track == null -> "Esperando datos de la canción"
                                                saved -> "Guardada"
                                                else -> "Sin guardar"
                                            }
                                        }) {
                                        AnimatedContent(saved, label = "Favorita") {
                                            Icon(if (it) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                null, Modifier.size(27.dp), tint = if (it) BahiaAccent else LocalContentColor.current)
                                        }
                                    }
                                    PlayControl(uiState, onTogglePlayPause, width = playWidth)
                                    IconButton(onClick = onShare, shapes = IconButtonDefaults.shapes()) {
                                        Icon(Icons.Rounded.Share, "Compartir Bahía Radio en vivo")
                                    }
                                    Box {
                                        IconButton(onClick = { profiles = true }, shapes = IconButtonDefaults.shapes(),
                                            modifier = Modifier.semantics { stateDescription = uiState.preferences.audioProfile.label }) {
                                            Icon(Icons.Rounded.Equalizer, "Cambiar perfil de sonido", tint = BahiaTextSecondary)
                                        }
                                        ChoiceMenu(profiles, { profiles = false }, AudioProfile.entries, uiState.preferences.audioProfile,
                                            { it.label }, { it.description }, onProfile)
                                    }
                                }
                            }
                            Column(Modifier.padding(horizontal = 20.dp).animateContentSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                                listOfNotNull(uiState.statusNotice, uiState.whatIsPlayingAnnouncement,
                                    uiState.sleepTimer.takeIf { it.isActive }?.let { "Temporizador · ${it.formattedBadge()}" }
                                ).forEach {
                                    Text(it, style = MaterialTheme.typography.labelLarge, color = BahiaAccent,
                                        textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
                                }
                                metadata.nextTrack?.let { next ->
                                    Row(Modifier.padding(top = space), verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.AutoMirrored.Rounded.QueueMusic, null, Modifier.size(20.dp), tint = BahiaAccent)
                                        Text("Después", color = BahiaTextPrimary, style = MaterialTheme.typography.labelMedium)
                                        Text(next.displayLine, style = MaterialTheme.typography.labelMedium, color = BahiaTextSecondary,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Spacer(Modifier.height(space + 4.dp))
                                LiveShortcuts(onRequestSong, {
                                    onOpenUrl(StationConfig.buildWhatsAppGreetingUrl(metadata.currentTrack?.displayLine))
                                }, onSchedule, onShare)
                            }
                        }
                    }
                    if (wide) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.width(artWidth)) { artwork() }
                            playback()
                        }
                    } else {
                        artwork()
                        Spacer(Modifier.height(space))
                        playback()
                    }
                }
            }
        }
    }
}
