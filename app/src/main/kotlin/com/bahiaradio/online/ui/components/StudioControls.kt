@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package com.bahiaradio.online.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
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
    val fill = tint.takeOrElse { MaterialTheme.colorScheme.secondaryContainer }
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeight).semantics(mergeDescendants = true) {
            if (contentDescription != null) this.contentDescription = contentDescription
        },
        shapes = ButtonDefaults.shapes(shape = RoundedCornerShape(28.dp), pressedShape = RoundedCornerShape(12.dp)),
        colors = ButtonDefaults.buttonColors(containerColor = fill, contentColor =
            if (tint == Color.Unspecified) MaterialTheme.colorScheme.onSecondaryContainer else contentColorFor(fill)),
        contentPadding = PaddingValues(horizontalPadding, 10.dp),
    ) {
        Row(modifier = if (contentDescription == null) Modifier else Modifier.clearAndSetSemantics {},
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically, content = content)
    }
}

@Composable
fun StudioIconButton(
    onClick: () -> Unit,
    size: Dp,
    contentDescription: String,
    tint: Color = BahiaSurfaceElevated,
    content: @Composable BoxScope.() -> Unit,
) {
    FilledTonalIconButton(
        onClick = onClick, shapes = IconButtonDefaults.shapes(),
        modifier = Modifier.size(size).semantics { this.contentDescription = contentDescription },
        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = tint),
    ) { Box(contentAlignment = Alignment.Center, content = content) }
}

@Composable
fun PlayControl(state: RadioUiState, onPlay: () -> Unit, compact: Boolean = false, width: Dp = 108.dp) {
    val active = state.isPlaying || state.isBuffering
    val label = if (active) "Pausar radio" else "Escuchar en vivo"
    val radius by animateDpAsState(if (active && !compact) 22.dp else 44.dp,
        if (state.preferences.playerEffectsEnabled) spring(.55f, 530f) else snap(), label = "Reproducción")
    Button(
        onClick = onPlay,
        modifier = (if (compact) Modifier.size(50.dp) else Modifier.width(width).height(68.dp))
            .semantics {
                contentDescription = label
                stateDescription = when {
                    state.isBuffering -> "Conectando"
                    state.isPlaying -> "Reproduciendo"
                    else -> "En pausa"
                }
            },
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (compact) Color(0xFFFFC453) else BahiaAccent,
            contentColor = if (compact) BahiaInk else MaterialTheme.colorScheme.onPrimary,
        ),
        shapes = ButtonDefaults.shapes(RoundedCornerShape(radius), RoundedCornerShape(14.dp)),
    ) {
        AnimatedContent(state.isBuffering to active, label = "Reproducción") { (waiting, playing) ->
            if (waiting) LoadingIndicator(Modifier.size(35.dp).clearAndSetSemantics {}, color = LocalContentColor.current)
            else Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null,
                Modifier.size(if (compact) 30.dp else 43.dp))
        }
    }
}

@Composable
fun RadioNavigation(selectedTab: RadioTab, uiState: RadioUiState, onSelect: (RadioTab) -> Unit,
    onPlay: () -> Unit, onRequest: () -> Unit, rail: Boolean = false) {
    val current = uiState.metadata.currentTrack
    val motion = uiState.preferences.playerEffectsEnabled
    AnimatedVisibility(visible = selectedTab != RadioTab.LIVE,
        enter = if (motion) fadeIn(tween(100)) + slideInVertically(spring(.74f, 580f)) { it / 3 } else EnterTransition.None,
        exit = if (motion) fadeOut(tween(75)) else ExitTransition.None) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp).fillMaxWidth()
            .clip(RoundedCornerShape(28.dp)).background(BahiaInk)
            .clickable(role = Role.Button, onClickLabel = "Abrir reproductor") { onSelect(RadioTab.LIVE) }.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val fallback = stationPainter(R.drawable.pacifico)
            AsyncImage(uiState.metadata.artworkUrl, null, Modifier.size(50.dp).clip(MaterialShapes.Cookie9Sided.toShape()),
                placeholder = fallback, error = fallback, fallback = fallback)
            Column(Modifier.weight(1f).semantics { contentDescription = "Abrir reproductor, ${current?.displayLine ?: StationConfig.STATION_NAME}" }) {
                Text(current?.title ?: StationConfig.STATION_NAME, color = Color.White,
                    style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(current?.artist ?: StationConfig.STATION_SLOGAN, color = Color(0xFFC3D6FA),
                    style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            PlayControl(uiState, onPlay, compact = true)
        }
    }
    if (rail) return
    val density = androidx.compose.ui.platform.LocalDensity.current
    val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 360 || density.fontScale > 1.10f
    ShortNavigationBar(windowInsets = WindowInsets(0, 0, 0, 0), containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        sections.forEach { tab ->
            if (tab == RadioTab.FAVORITES) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    FilledIconButton(onClick = onRequest, modifier = Modifier.size(52.dp),
                        shapes = IconButtonDefaults.shapes(RoundedCornerShape(18.dp), CircleShape)) {
                        Icon(Icons.Rounded.Add, "Acciones rápidas", Modifier.size(28.dp))
                    }
                }
            }
            val chosen = selectedTab.section == tab
            val bounce = animateFloatAsState(if (chosen) 1.12f else 1f,
                if (motion) spring(.48f, 750f) else snap(), label = "Pestaña")
            ShortNavigationBarItem(
                selected = chosen, onClick = { onSelect(tab) },
                label = if (compact) null else {{ Text(tab.label, fontFamily = BahiaFont, fontSize = 11.sp, maxLines = 1) }},
                icon = {
                    Icon(tab.symbol(), if (compact) tab.label else null,
                        Modifier.size(23.dp).graphicsLayer { scaleX = bounce.value; scaleY = bounce.value })
                },
            )
        }
    }
}

@Composable
fun StationActions(onRequestSong: () -> Unit, onGreeting: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        listOf("Pide tu canción", "Envía un saludo").forEachIndexed { index, label ->
            val request = index == 0
            val scheme = MaterialTheme.colorScheme
            Card(onClick = if (request) onRequestSong else onGreeting,
                modifier = Modifier.weight(1f).semantics {
                    role = Role.Button
                    contentDescription = if (request) "Pide tu canción. Abrir buscador" else "Envía un saludo por WhatsApp"
                },
                shape = if (request) RoundedCornerShape(32.dp, 16.dp, 32.dp, 16.dp)
                    else RoundedCornerShape(16.dp, 32.dp, 16.dp, 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (request) scheme.primaryContainer else scheme.tertiaryContainer,
                    contentColor = if (request) scheme.onPrimaryContainer else scheme.onTertiaryContainer,
                )) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SignalBadge(if (request) Icons.Rounded.LibraryMusic else Icons.Rounded.Mic, request, Modifier.size(36.dp))
                        Icon(Icons.Rounded.ArrowOutward, null, Modifier.size(19.dp))
                    }
                    Text(label, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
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
                modifier = Modifier.semantics { selected = current == item; role = Role.RadioButton },
                text = {
                    Column(Modifier.padding(vertical = 8.dp)) {
                        Text(title(item), style = MaterialTheme.typography.titleMedium,
                            color = if (current == item) BahiaAccent else BahiaTextPrimary)
                        Text(description(item), style = MaterialTheme.typography.bodyMedium, color = BahiaTextSecondary)
                    }
                },
                trailingIcon = { if (current == item) Icon(Icons.Rounded.Check, null, tint = BahiaAccent) },
                onClick = { select(item); dismiss() },
            )
        }
    }
}

@Composable
fun LiveShortcuts(onRequest: () -> Unit, onGreeting: () -> Unit, onSchedule: () -> Unit, onShare: () -> Unit) {
    var menu by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box {
            SplitButtonLayout(
                leadingButton = {
                    SplitButtonDefaults.LeadingButton(onClick = onRequest, modifier = Modifier.heightIn(min = 52.dp)) {
                        Icon(Icons.Rounded.LibraryMusic, null, Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pide tu canción")
                    }
                },
                trailingButton = {
                    SplitButtonDefaults.TrailingButton(checked = menu, onCheckedChange = { menu = it },
                        modifier = Modifier.heightIn(min = 52.dp)) {
                        Icon(Icons.Rounded.KeyboardArrowDown, "Más formas de participar")
                    }
                })
            DropdownMenu(menu, onDismissRequest = { menu = false }, shape = RoundedCornerShape(22.dp)) {
                DropdownMenuItem(text = { Text("Enviar saludo por WhatsApp") },
                    leadingIcon = { Icon(Icons.Rounded.Mic, null) }, onClick = { menu = false; onGreeting() })
                DropdownMenuItem(text = { Text("Compartir la radio") },
                    leadingIcon = { Icon(Icons.Rounded.Share, null) }, onClick = { menu = false; onShare() })
            }
        }
        FilledTonalButton(onSchedule, modifier = Modifier.heightIn(min = 52.dp), shapes = ButtonDefaults.shapes(),
            contentPadding = PaddingValues(horizontal = 16.dp)) {
            Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(19.dp))
            Spacer(Modifier.width(7.dp))
            Text("Agenda")
        }
    }
}
