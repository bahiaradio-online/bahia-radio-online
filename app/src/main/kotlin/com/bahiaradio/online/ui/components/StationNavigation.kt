@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package com.bahiaradio.online.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bahiaradio.online.R
import com.bahiaradio.online.ui.RadioTab
import com.bahiaradio.online.ui.RadioUiState
import com.bahiaradio.online.ui.theme.*

internal val sections = listOf(RadioTab.LIVE, RadioTab.STATION, RadioTab.FAVORITES, RadioTab.HOME)
internal fun RadioTab.symbol() = when (this) {
    RadioTab.LIVE -> Icons.Rounded.Sensors
    RadioTab.STATION -> Icons.Rounded.Explore
    RadioTab.FAVORITES -> Icons.Rounded.LibraryMusic
    RadioTab.HOME -> Icons.Rounded.Tune
    RadioTab.ARTISTS -> Icons.Rounded.Mic
    RadioTab.SCHEDULE -> Icons.Rounded.CalendarMonth
    RadioTab.REQUESTS -> Icons.Rounded.MusicNote
    RadioTab.HEARD -> Icons.Rounded.Headphones
}

@Composable
fun StationRail(tab: RadioTab, select: (RadioTab) -> Unit, actions: () -> Unit) {
    NavigationRail(modifier = Modifier.width(98.dp), containerColor = MaterialTheme.colorScheme.surfaceContainer,
        windowInsets = WindowInsets(0, 0, 0, 0)) {
        Column(Modifier.statusBarsPadding().verticalScroll(rememberScrollState()).padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FilledIconButton(onClick = actions, modifier = Modifier.size(54.dp),
                shapes = IconButtonDefaults.shapes(RoundedCornerShape(18.dp), CircleShape)) {
                Icon(Icons.Rounded.Add, "Acciones rápidas")
            }
            sections.forEach { item ->
                NavigationRailItem(tab.section == item, { select(item) },
                    icon = { Icon(item.symbol(), null) }, label = { Text(item.label, textAlign = TextAlign.Center) })
            }
        }
    }
}

@Composable
fun QuickActions(close: () -> Unit, request: () -> Unit, greeting: () -> Unit, share: () -> Unit, motion: Boolean) {
    val actions = listOf(
        Triple("Compartir la radio", Icons.Rounded.Share, share),
        Triple("Enviar un saludo", Icons.Rounded.Mic, greeting),
        Triple("Pedir canción", Icons.Rounded.LibraryMusic, request),
    )
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        var opened by remember { mutableStateOf(!motion) }
        LaunchedEffect(Unit) { opened = true }
        Box(Modifier.fillMaxSize().semantics { paneTitle = "Acciones rápidas" }, contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.matchParentSize().clickable(interactionSource = null, indication = null, onClick = close).clearAndSetSemantics {})
            FloatingActionButtonMenu(expanded = opened, horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp).navigationBarsPadding(),
                button = {
                    ToggleFloatingActionButton(checked = opened, onCheckedChange = { close() },
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, "Cerrar acciones rápidas")
                    }
                }) {
                actions.forEach { (text, icon, run) ->
                    FloatingActionButtonMenuItem(onClick = { close(); run() },
                        text = { Text(text) }, icon = { Icon(icon, null) })
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(motion: Boolean, listen: () -> Unit, explore: () -> Unit) {
    val scale = remember { Animatable(if (motion) .62f else 1f) }
    LaunchedEffect(motion) { if (motion) scale.animateTo(1f, spring(.55f, 250f)) else scale.snapTo(1f) }
    BoxWithConstraints(Modifier.fillMaxSize().background(BahiaBackground).safeDrawingPadding(),
        contentAlignment = Alignment.Center) {
        val height = (maxHeight * .46f).coerceIn(150.dp, 415.dp)
        Column(Modifier.widthIn(max = 490.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(height + 32.dp), contentAlignment = Alignment.BottomCenter) {
                Image(stationPainter(R.drawable.pacifico), null,
                    Modifier.align(Alignment.TopCenter).fillMaxWidth().height(height)
                        .clip(RoundedCornerShape(48.dp, 48.dp, 132.dp, 132.dp)), contentScale = ContentScale.Crop)
                Image(painterResource(R.drawable.ic_bahia_logo), null, Modifier.size(96.dp)
                    .graphicsLayer { scaleX = scale.value; scaleY = scale.value; rotationZ = -16 * (1 - scale.value) }
                    .background(BahiaBackground, RoundedCornerShape(34.dp)).padding(8.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("Bahía Radio", style = MaterialTheme.typography.headlineLarge, fontSize = 38.sp,
                textAlign = TextAlign.Center, color = BahiaTextPrimary, modifier = Modifier.semantics { heading() })
            Text("Siempre contigo", style = MaterialTheme.typography.titleMedium, color = BahiaTextSecondary)
            Spacer(Modifier.height(32.dp))
            Button(listen, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp), shapes = ButtonDefaults.shapes()) {
                Icon(Icons.Rounded.PlayArrow, null, Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Text("Escuchar ahora", style = MaterialTheme.typography.titleLarge)
            }
            TextButton(explore, Modifier.padding(top = 8.dp)) { Text("Explorar la emisora") }
        }
    }
}


@Composable
fun MyStation(state: RadioUiState, select: (RadioTab) -> Unit, settings: () -> Unit, alarm: () -> Unit,
              timer: () -> Unit, about: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
        .padding(horizontal = 22.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Mi Bahía", style = MaterialTheme.typography.headlineLarge, color = BahiaTextPrimary,
            modifier = Modifier.semantics { heading() })
        Card(onClick = settings, shape = RoundedCornerShape(34.dp),
            colors = CardDefaults.cardColors(containerColor = scheme.primaryContainer, contentColor = scheme.onPrimaryContainer)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(84.dp).clip(frameShape(state.preferences.style.shape))) {
                    CoverArt(state.preferences.style.cover, state.metadata.artworkUrl)
                }
                Column(Modifier.weight(1f)) {
                    Text("Ajustes", style = MaterialTheme.typography.titleLarge)
                    Text("Diseño, sonido y avisos", style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Rounded.Tune, null)
            }
        }
        Text("En este dispositivo", style = MaterialTheme.typography.titleLarge, color = BahiaTextPrimary,
            modifier = Modifier.semantics { heading() })
        Column(Modifier.clip(RoundedCornerShape(28.dp)), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            listOf(
                Triple(RadioTab.FAVORITES, "Favoritas", state.favorites.size),
                Triple(RadioTab.SCHEDULE, "Recordatorios", state.programReminders.size),
                Triple(RadioTab.HEARD, "Escuchadas en esta sesión", state.catalog.heard.size),
                Triple(RadioTab.REQUESTS, "Pedidos de esta sesión", state.catalog.requests.size)
            ).forEach { (tab, label, count) ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(scheme.surfaceContainer)
                    .clickable(role = Role.Button) { select(tab) }.padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(tab.symbol(), null, tint = BahiaAccent)
                    Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = BahiaTextPrimary)
                    Text(count.toString(), style = MaterialTheme.typography.titleMedium, color = BahiaAccent)
                }
            }
        }
        ButtonGroup(overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) }, modifier = Modifier.fillMaxWidth()) {
            clickableItem(timer, "Temporizador", { Icon(Icons.Rounded.Bedtime, null) }, weight = 1f)
            clickableItem(alarm, "Alarma", { Icon(Icons.Rounded.Alarm, null) }, weight = 1f)
        }
        TextButton(about) { Text("Acerca de Bahía Radio") }
    }
}

@Composable
fun SectionPicker(tab: RadioTab, select: (RadioTab) -> Unit) {
    val destinations = if (tab.section == RadioTab.STATION)
        listOf(RadioTab.STATION to "Historial", RadioTab.ARTISTS to "Artistas", RadioTab.SCHEDULE to "Agenda")
    else listOf(RadioTab.FAVORITES to "Favoritas", RadioTab.REQUESTS to "Pedidos", RadioTab.HEARD to "Escuchadas")
    val small = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.12f ||
        androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 360
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            destinations.forEachIndexed { index, (item, label) ->
                ToggleButton(checked = tab == item, onCheckedChange = { select(item) }, modifier = Modifier.weight(1f),
                    shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        1 -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        else -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    }, contentPadding = PaddingValues(2.dp)) {
                    if (small) Icon(if (index == 0) {
                        if (item == RadioTab.STATION) Icons.Rounded.History else Icons.Rounded.Favorite
                    } else item.symbol(), label)
                    else Text(label, fontSize = 13.sp)
                }
            }
        }
        if (small) Text(destinations.first { it.first == tab }.second, style = MaterialTheme.typography.titleMedium,
            color = BahiaTextPrimary, modifier = Modifier.padding(top = 10.dp).semantics { heading() })
    }
}
