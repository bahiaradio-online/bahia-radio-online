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
        val side = minOf(maxWidth * 0.44f, (maxHeight * 0.31f).coerceIn(135.dp, 295.dp))
        val space = if (maxHeight < 620.dp) 8.dp else 16.dp
        Column(
            Modifier.widthIn(max = 620.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_bahia_logo), null, Modifier.size(34.dp), tint = BahiaTextPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Bahía Radio", fontFamily = BahiaFont, fontWeight = FontWeight.Bold,
                    fontSize = 22.sp, letterSpacing = (-1).sp, color = BahiaTextPrimary,
                    modifier = Modifier.weight(1f))
                IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Tune, "Ajustes") }
                Box {
                    IconButton(onClick = { more = true }, modifier = Modifier.background(BahiaSurface, CircleShape)) {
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
            // Adapt the intensity to live artwork while keeping the station's blue hue.
            val haloAlpha = if (cover == 3 && metadata.artworkUrl != null) {
                0.25f + uiState.dynamicColors.accent.luminance() * 0.3f
            } else 0.4f
            CoverDeck(cover, side, {
                cover = it
                artPrefs.edit().putInt("cover", it).apply()
            }, { focus = true }, metadata.artworkUrl, effects, uiState.isPlaying,
                halo = BahiaAccent.copy(alpha = haloAlpha * 0.46f))
            Spacer(Modifier.height(space))
            Row(
                Modifier.clip(CircleShape).background(BahiaSurface).padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(8.dp).background(if (metadata.isOnline) BahiaSignal else BahiaTextMuted, CircleShape))
                Spacer(Modifier.width(7.dp))
                Text(if (metadata.isOnline) "En vivo" else "Sin señal", color = BahiaTextPrimary, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(12.dp))
                VerticalDivider(Modifier.height(14.dp), color = BahiaDivider)
                Box {
                    TextButton(onClick = { signal = true }) {
                        Text(uiState.activeStream.label, color = BahiaTextSecondary, style = MaterialTheme.typography.labelMedium)
                        Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(17.dp))
                    }
                    ChoiceMenu(signal, { signal = false }, StreamPreference.entries, uiState.preferences.streamPreference,
                        { it.label }, { it.description }, onStream)
                }
            }
            if (metadata.djName.isNotBlank()) {
                Text("En cabina · ${metadata.djName}", style = MaterialTheme.typography.labelLarge, color = BahiaAccent)
            }
            Spacer(Modifier.height(10.dp))
            AnimatedContent(title to artist, label = "Pista") { (song, singer) ->
                Column(Modifier.padding(horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(song, style = MaterialTheme.typography.headlineLarge,
                        fontSize = if (song.length > 22) 24.sp else 31.sp,
                        letterSpacing = (-1.3).sp, textAlign = TextAlign.Center, color = BahiaTextPrimary,
                        modifier = Modifier.semantics { heading() })
                    Spacer(Modifier.height(5.dp))
                    Text(singer, style = MaterialTheme.typography.bodyLarge, fontSize = 17.sp,
                        color = BahiaTextSecondary, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(space))
            LiveWaveformBar(metadata.elapsedSeconds, metadata.durationSeconds, metadata.fetchedAtElapsedRealtimeMs,
                uiState.isPlaying && effects, BahiaTextPrimary, Modifier.padding(horizontal = 36.dp))
            Spacer(Modifier.height(space))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onOpenSleepTimer) {
                    Icon(Icons.Rounded.Bedtime, "Temporizador", tint = if (uiState.sleepTimer.isActive) BahiaAccent else BahiaTextSecondary)
                }
                IconToggleButton(checked = uiState.isCurrentTrackFavorite,
                    onCheckedChange = { onToggleFavorite() }, enabled = metadata.currentTrack != null) {
                    AnimatedContent(uiState.isCurrentTrackFavorite, label = "Favorita") {
                        Icon(if (it) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            if (it) "Quitar de favoritas" else "Guardar en favoritas", Modifier.size(27.dp),
                            tint = if (it) BahiaAccent else BahiaTextPrimary)
                    }
                }
                PlayControl(uiState, onTogglePlayPause)
                IconButton(onClick = onShare) { Icon(Icons.Rounded.Share, "Compartir") }
                Box {
                    IconButton(onClick = { profiles = true }) { Icon(Icons.Rounded.Equalizer, "Perfil de sonido", tint = BahiaTextSecondary) }
                    ChoiceMenu(profiles, { profiles = false }, AudioProfile.entries, uiState.preferences.audioProfile,
                        { it.label }, { it.description }, onProfile)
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
                Spacer(Modifier.height(space + 10.dp))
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
