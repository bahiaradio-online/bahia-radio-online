package com.bahiaradio.online.ui.components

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
import androidx.compose.ui.res.painterResource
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
            .shadow(if (compact) 0.dp else 14.dp, CircleShape, spotColor = BahiaAccentBlue)
            .background(if (compact) Color.White else BahiaAccentBlue, CircleShape)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onPlay)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        val ink = if (compact) BahiaTextPrimary else Color.White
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
fun RadioNavigation(uiState: RadioUiState, onSelect: (RadioTab) -> Unit, onPlay: () -> Unit) {
    val current = uiState.metadata.currentTrack
    AnimatedVisibility(uiState.selectedTab != RadioTab.LIVE) {
        Row(
            Modifier.padding(horizontal = 12.dp).fillMaxWidth().clip(RoundedCornerShape(22.dp))
                .background(BahiaTextPrimary).clickable { onSelect(RadioTab.LIVE) }.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val fallback = painterResource(R.drawable.bahia)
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
        Modifier.fillMaxWidth().background(Color.White).selectableGroup().padding(vertical = 8.dp),
    ) {
        RadioTab.entries.forEach { tab ->
            val selected = uiState.selectedTab == tab
            val color by animateColorAsState(if (selected) BahiaAccentBlue else BahiaTextMuted)
            val bg by animateColorAsState(if (selected) BahiaSurfaceElevated else Color.Transparent)
            Column(
                Modifier.weight(1f).selectable(selected, role = Role.Tab, onClick = { onSelect(tab) }),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val symbol = when (tab) {
                    RadioTab.LIVE -> Icons.Rounded.Sensors
                    RadioTab.STATION -> Icons.Rounded.History
                    RadioTab.FAVORITES -> Icons.Rounded.FavoriteBorder
                    RadioTab.SCHEDULE -> Icons.Rounded.CalendarMonth
                }
                Icon(symbol, null, Modifier.background(bg, CircleShape).padding(horizontal = 15.dp, vertical = 5.dp), tint = color)
                Text(tab.label, color = color, style = MaterialTheme.typography.labelMedium,
                    fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun StationActions(onRequestSong: () -> Unit, onGreeting: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ActionBanner("Pide tu canción", "Explora el catálogo", R.drawable.studio0,
            Color(0xFFCED6FF), onRequestSong)
        ActionBanner("Envía un saludo", "Escríbenos por WhatsApp", R.drawable.studio1,
            Color(0xFFFFD6CA), onGreeting)
    }
}

@Composable
private fun ActionBanner(title: String, subtitle: String, artwork: Int, color: Color, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.35f), color)))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(Modifier.fillMaxWidth(0.7f).padding(start = 20.dp, top = 22.dp, bottom = 22.dp)) {
            Text(title, fontFamily = BahiaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp,
                letterSpacing = (-0.6).sp, color = BahiaTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = BahiaTextSecondary)
        }
        Image(painterResource(artwork), null,
            Modifier.align(Alignment.CenterEnd).fillMaxWidth(0.32f).height(96.dp).offset(y = 10.dp))
    }
}
