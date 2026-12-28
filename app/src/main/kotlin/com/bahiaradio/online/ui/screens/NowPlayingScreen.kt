@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package com.bahiaradio.online.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
) {
    val metadata = uiState.metadata
    val view = LocalView.current
    val context = view.context
    val artPrefs = remember(context) { context.getSharedPreferences("art", 0) }
    var cover by rememberSaveable { mutableIntStateOf(artPrefs.getInt("cover", 0)) }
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

    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.TopCenter) {
        val side = minOf(maxWidth * 0.59f, (maxHeight * 0.30f).coerceIn(143.dp, 290.dp))
        val space = if (maxHeight < 620.dp) 8.dp else 14.dp
        Column(
            Modifier.widthIn(max = 620.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_bahia_logo), null, Modifier.size(36.dp), tint = BahiaAccent)
                Spacer(Modifier.width(8.dp))
                Text("Bahía Radio", fontFamily = BahiaFont, fontWeight = FontWeight.Bold,
                    fontSize = 22.sp, letterSpacing = (-1).sp, color = BahiaTextPrimary,
                    modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = onOpenSettings, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Rounded.Tune, "Ajustes") }
                Box {
                    FilledTonalIconButton(onClick = { more = true }, shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.MoreHoriz, "Más opciones")
                    }
                    DropdownMenu(expanded = more, onDismissRequest = { more = false },
                        shape = RoundedCornerShape(24.dp), containerColor = BahiaSurface) {
                        DropdownMenuItem(text = { Text("Vista inmersiva") }, leadingIcon = { Icon(Icons.Rounded.Fullscreen, null) },
                            onClick = { more = false; focus = true })
                        DropdownMenuItem(text = { Text("¿Qué suena?") }, leadingIcon = { Icon(Icons.Rounded.GraphicEq, null) },
                            onClick = { more = false; onAnnounceWhatIsPlaying() })
                        DropdownMenuItem(text = { Text("Despertador") }, leadingIcon = { Icon(Icons.Rounded.Alarm, null) },
                            onClick = { more = false; onAlarm() })
                        DropdownMenuItem(text = { Text("Reconectar") }, leadingIcon = { Icon(Icons.Rounded.Refresh, null) },
                            onClick = { more = false; onReconnect() })
                    }
                }
            }
            Spacer(Modifier.height(space))
            Box(Modifier.padding(horizontal = 16.dp)) {
                CoverDeck(cover, side, {
                    cover = it
                    artPrefs.edit().putInt("cover", it).apply()
                }, { focus = true }, metadata.artworkUrl, effects, uiState.isPlaying,
                    halo = androidx.compose.ui.graphics.lerp(BahiaAction, BahiaAccent, .22f))
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.background(Color(0xFFD5F790), CircleShape).padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Sensors, null, Modifier.size(18.dp), tint = BahiaInk)
                    Text(if (metadata.isOnline) "En vivo" else "Sin señal", color = BahiaInk,
                        style = MaterialTheme.typography.labelLarge)
                }
                Box {
                    FilledTonalButton(onClick = { signal = true }, shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.height(36.dp), contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Text(uiState.activeStream.label, style = MaterialTheme.typography.labelLarge)
                        Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(18.dp))
                    }
                    ChoiceMenu(signal, { signal = false }, StreamPreference.entries, uiState.preferences.streamPreference,
                        { it.label }, { it.description }, onStream)
                }
            }
            if (metadata.djName.isNotBlank()) {
                Text("En cabina · ${metadata.djName}", style = MaterialTheme.typography.labelLarge, color = BahiaAccent)
            }
            Spacer(Modifier.height(3.dp))
            AnimatedContent(title to artist, label = "Pista") { (song, singer) ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).semantics(mergeDescendants = true) {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                }) {
                    Text(song, style = MaterialTheme.typography.headlineLarge,
                        fontSize = if (song.length > 22) 26.sp else 33.sp,
                        letterSpacing = (-1.3).sp, textAlign = TextAlign.Start, color = BahiaTextPrimary)
                    Spacer(Modifier.height(5.dp))
                    Text(singer, style = MaterialTheme.typography.bodyLarge, fontSize = 17.sp,
                        color = BahiaTextSecondary, textAlign = TextAlign.Start)
                }
            }
            Spacer(Modifier.height(space))
            LiveWaveformBar(metadata.elapsedSeconds, metadata.durationSeconds, metadata.fetchedAtElapsedRealtimeMs,
                uiState.isPlaying && effects, BahiaAccent, Modifier.padding(horizontal = 24.dp))
            Spacer(Modifier.height(space))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(onClick = onOpenSleepTimer, shapes = IconButtonDefaults.shapes()) {
                    Icon(Icons.Rounded.Bedtime, "Temporizador", tint = if (uiState.sleepTimer.isActive) BahiaAccent else BahiaTextSecondary)
                }
                FilledTonalIconToggleButton(checked = uiState.isCurrentTrackFavorite,
                    onCheckedChange = { onToggleFavorite() }, enabled = metadata.currentTrack != null) {
                    AnimatedContent(uiState.isCurrentTrackFavorite, label = "Favorita") {
                        Icon(if (it) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            if (it) "Quitar de favoritas" else "Guardar en favoritas", Modifier.size(27.dp),
                            tint = if (it) BahiaAccent else BahiaTextPrimary)
                    }
                }
                PlayControl(uiState, onTogglePlayPause)
                FilledTonalIconButton(onClick = onShare, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Rounded.Share, "Compartir") }
                Box {
                    FilledTonalIconButton(onClick = { profiles = true }, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Rounded.Equalizer, "Perfil de sonido", tint = BahiaTextSecondary) }
                    ChoiceMenu(profiles, { profiles = false }, AudioProfile.entries, uiState.preferences.audioProfile,
                        { it.label }, { it.description }, onProfile)
                }
            }
            Column(Modifier.padding(horizontal = 20.dp).animateContentSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                listOfNotNull(uiState.statusNotice, uiState.whatIsPlayingAnnouncement,
                    uiState.sleepTimer.takeIf { it.isActive }?.let { "Temporizador · ${it.formattedBadge()}" }
                ).forEach {
                    Text(it, style = MaterialTheme.typography.labelLarge, color = BahiaAccent,
                        textAlign = TextAlign.Start, modifier = Modifier.padding(top = 10.dp))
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
                Spacer(Modifier.height(space + 3.dp))
                StationActions(onRequestSong) {
                    onOpenUrl(StationConfig.buildWhatsAppGreetingUrl(metadata.currentTrack?.displayLine))
                }
            }
        }
    }
    if (focus) {
        Dialog(onDismissRequest = { focus = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                val fallback = stationPainter(stationCovers[cover])
                AsyncImage(metadata.artworkUrl.takeIf { cover == 3 }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                    fallback = fallback, error = fallback, placeholder = fallback)
                Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(0.3f),
                    Color.Transparent, Color.Black.copy(0.95f)))).padding(22.dp)) {
                    IconButton(onClick = { focus = false }, modifier = Modifier.background(Color.Black.copy(0.42f), CircleShape)) {
                        Icon(Icons.Rounded.KeyboardArrowDown, "Minimizar", tint = Color.White)
                    }
                    Spacer(Modifier.weight(1f))
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(BahiaInk.copy(.92f)).padding(18.dp)) {
                    Text(title, color = Color.White, style = MaterialTheme.typography.headlineLarge,
                        maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Text(artist, color = Color.White, style = MaterialTheme.typography.bodyLarge, maxLines = 2)
                    Spacer(Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        PlayControl(uiState, onTogglePlayPause, compact = true)
                        LiveWaveformBar(metadata.elapsedSeconds, metadata.durationSeconds, metadata.fetchedAtElapsedRealtimeMs,
                            uiState.isPlaying && effects, Color.White, Modifier.weight(1f))
                        IconButton(onClick = onShare) { Icon(Icons.Rounded.Share, "Compartir", tint = Color.White) }
                    }
                    }
                }
            }
        }
    }
}
