package com.bahiaradio.online.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bahiaradio.online.R
import com.bahiaradio.online.data.StationConfig
import com.bahiaradio.online.ui.RadioTab
import com.bahiaradio.online.ui.RadioUiState
import com.bahiaradio.online.ui.theme.*

@Composable
fun StudioButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    contentDescription: String? = null,
    horizontalPadding: Dp = 18.dp,
    minHeight: Dp = 50.dp,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier.heightIn(min = minHeight)
            .clip(RoundedCornerShape(18.dp))
            .background(tint.takeOrElse { BahiaSurfaceElevated })
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                if (contentDescription != null) this.contentDescription = contentDescription
            }
            .padding(horizontal = horizontalPadding, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun StudioIconButton(
    onClick: () -> Unit,
    size: Dp,
    contentDescription: String,
    tint: Color = BahiaSurfaceElevated,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        Modifier.size(size).clip(CircleShape).background(tint)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun PlayControl(state: RadioUiState, onPlay: () -> Unit, compact: Boolean = false) {
    val active = state.isPlaying || state.isBuffering
    val label = if (active) "Pausar radio" else "Escuchar en vivo"
    val size = if (compact) 48.dp else 78.dp
    Box(
        Modifier.size(size)
            .shadow(if (compact) 0.dp else 14.dp, CircleShape, spotColor = BahiaAccent)
            .background(if (compact) Color.White else BahiaTextPrimary, CircleShape)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onPlay)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        val ink = if (compact) BahiaInk else BahiaBackground
        AnimatedContent(state.isBuffering to active, label = "reproducción") { (waiting, playing) ->
            if (waiting) {
                CircularProgressIndicator(Modifier.size(size * 0.42f), color = ink, strokeWidth = 3.dp)
            } else {
                Icon(
                    if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    null, Modifier.size(size * 0.57f), tint = ink,
                )
            }
        }
    }
}

@Composable
fun RadioNavigation(selectedTab: RadioTab, uiState: RadioUiState, onSelect: (RadioTab) -> Unit, onPlay: () -> Unit, onRequest: () -> Unit) {
    val current = uiState.metadata.currentTrack
    val motion = uiState.preferences.playerEffectsEnabled
    AnimatedVisibility(
        visible = selectedTab != RadioTab.LIVE,
        enter = if (motion) fadeIn(tween(100)) + slideInVertically(spring(0.76f, 580f)) { it / 3 }
            else EnterTransition.None,
        exit = if (motion) fadeOut(tween(75)) else ExitTransition.None,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp).fillMaxWidth().clip(RoundedCornerShape(22.dp))
                .background(BahiaInk).clickable { onSelect(RadioTab.LIVE) }.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val fallback = stationPainter(R.drawable.cover0)
            AsyncImage(
                uiState.metadata.artworkUrl, null,
                Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)),
                placeholder = fallback, error = fallback, fallback = fallback,
            )
            Column(Modifier.weight(1f)) {
                Text(current?.title ?: StationConfig.STATION_NAME, color = Color.White,
                    style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(current?.artist ?: StationConfig.STATION_SLOGAN, color = Color(0xFFC3CAE2),
                    style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            PlayControl(uiState, onPlay, compact = true)
        }
    }
    Row(
        Modifier.padding(horizontal = 12.dp, vertical = 10.dp).fillMaxWidth()
            .shadow(12.dp, CircleShape, spotColor = Color(0xFF7D8796))
            .background(BahiaSurface, CircleShape).padding(7.dp).selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioTab.entries.forEach { tab ->
            if (tab == RadioTab.FAVORITES) {
                IconButton(onClick = onRequest, modifier = Modifier.size(48.dp).background(BahiaTextPrimary, CircleShape)) {
                    Icon(Icons.Rounded.Add, "Pedir canción", tint = BahiaBackground)
                }
            }
            val selected = selectedTab == tab
            val bounce = animateFloatAsState(
                targetValue = if (selected) 1.13f else 1f,
                animationSpec = if (motion) spring(dampingRatio = 0.46f, stiffness = 780f) else snap(),
                label = "Pestaña activa",
            )
            val color by animateColorAsState(if (selected) BahiaAccent else BahiaTextSecondary, if (motion) tween(95) else snap())
            val bg by animateColorAsState(if (selected) BahiaSurfaceElevated else Color.Transparent, if (motion) tween(95) else snap())
            Column(
                Modifier.weight(1f).clip(CircleShape).background(bg)
                    .selectable(selected, role = Role.Tab, onClick = { onSelect(tab) }).padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val symbol = when (tab) {
                    RadioTab.LIVE -> Icons.Rounded.Sensors
                    RadioTab.STATION -> Icons.Rounded.History
                    RadioTab.FAVORITES -> Icons.Rounded.FavoriteBorder
                    RadioTab.SCHEDULE -> Icons.Rounded.CalendarMonth
                }
                Icon(symbol, null, Modifier.size(21.dp).graphicsLayer {
                    scaleX = bounce.value
                    scaleY = bounce.value
                    translationY = (1f - bounce.value) * 9.dp.toPx()
                }, tint = color)
                Text(tab.label, color = color, style = MaterialTheme.typography.labelMedium,
                    fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun StationActions(onRequestSong: () -> Unit, onGreeting: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ActionCard("Pide tu canción", R.drawable.gear0, onRequestSong)
        ActionCard("Envía un saludo", R.drawable.gear1, onGreeting)
    }
}

@Composable
private fun RowScope.ActionCard(label: String, art: Int, onClick: () -> Unit) {
    Box(
        Modifier.weight(1f).height(122.dp).clip(RoundedCornerShape(24.dp))
            .background(BahiaTextPrimary).clickable(role = Role.Button, onClick = onClick),
    ) {
        Image(stationPainter(art), null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.87f)))))
        Icon(Icons.Rounded.ArrowOutward, null, Modifier.padding(12.dp).size(20.dp), tint = Color.White)
        Text(label, Modifier.align(Alignment.BottomStart).padding(13.dp),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun <T> ChoiceMenu(
    expanded: Boolean,
    dismiss: () -> Unit,
    options: List<T>,
    current: T,
    title: (T) -> String,
    description: (T) -> String,
    select: (T) -> Unit,
) {
    DropdownMenu(
        expanded, dismiss, modifier = Modifier.width(284.dp),
        shape = RoundedCornerShape(24.dp), containerColor = BahiaSurface,
    ) {
        options.forEach { item ->
            DropdownMenuItem(
                text = {
                    Column(Modifier.padding(vertical = 8.dp)) {
                        Text(title(item), style = MaterialTheme.typography.titleMedium,
                            color = if (current == item) BahiaAccent else BahiaTextPrimary)
                        Text(description(item), style = MaterialTheme.typography.bodyMedium, color = BahiaTextSecondary)
                    }
                },
                trailingIcon = { if (current == item) Icon(Icons.Rounded.Check, "Seleccionado", tint = BahiaAccent) },
                onClick = { select(item); dismiss() },
            )
        }
    }
}
