package com.bahiaradio.online.ui.screens

import com.bahiaradio.online.ui.theme.BahiaSurface
import com.bahiaradio.online.ui.theme.BahiaAction
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bahiaradio.online.alarm.RadioAlarmScheduler
import com.bahiaradio.online.data.FavoriteSong
import com.bahiaradio.online.data.HistoryTrack
import com.bahiaradio.online.data.ScheduleDay
import com.bahiaradio.online.data.ScheduleSlot
import com.bahiaradio.online.data.StationConfig
import com.bahiaradio.online.ui.RadioUiState
import com.bahiaradio.online.ui.components.CoverDeck
import com.bahiaradio.online.ui.RadioTab
import com.bahiaradio.online.ui.components.StationActions
import com.bahiaradio.online.ui.components.StudioButton
import com.bahiaradio.online.ui.theme.BahiaAccent
import com.bahiaradio.online.ui.theme.BahiaDivider
import com.bahiaradio.online.ui.theme.BahiaSurfaceElevated
import com.bahiaradio.online.ui.theme.BahiaTextMuted
import com.bahiaradio.online.ui.theme.BahiaTextPrimary
import com.bahiaradio.online.ui.theme.BahiaTextSecondary
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationHistoryScreen(
    uiState: RadioUiState,
    tab: RadioTab,
    onShareSong: (String) -> Unit,
    onRequestSong: (String?) -> Unit,
    onToggleFavoriteTrack: (title: String, artist: String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onToggleProgramReminder: (ScheduleSlot) -> Unit,
    onOpenRadioAlarm: () -> Unit,
    onRefreshStation: () -> Unit,
    onRetryHistory: () -> Unit,
    onRetrySchedule: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentTitleNormalized = uiState.metadata.currentTrack?.title?.lowercase().orEmpty()
    val favoriteKeys = remember(uiState.favorites) { uiState.favorites.mapTo(HashSet()) { it.key } }
    val reminderIds = remember(uiState.programReminders) { uiState.programReminders.mapTo(HashSet()) { it.slotId } }
    var recentFilter by rememberSaveable { mutableStateOf("") }
    var favoritesFilter by rememberSaveable { mutableStateOf("") }

    val filteredFavorites = remember(uiState.favorites, favoritesFilter) {
        val q = favoritesFilter.trim().lowercase()
        if (q.isBlank()) {
            uiState.favorites
        } else {
            uiState.favorites.filter {
                it.title.lowercase().contains(q) || it.artist.lowercase().contains(q)
            }
        }
    }

    val recentTracks = remember(uiState.catalog.history, recentFilter) {
        val query = recentFilter.trim()
        if (query.isEmpty()) uiState.catalog.history else uiState.catalog.history.filter {
            it.title.contains(query, true) || it.artist.contains(query, true)
        }
    }

    val todayIsoDay = remember {
        RadioAlarmScheduler.calendarDayToIso(Calendar.getInstance().get(Calendar.DAY_OF_WEEK))
    }

    PullToRefreshBox(
        isRefreshing = uiState.catalog.isRefreshing,
        onRefresh = onRefreshStation,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (tab == RadioTab.SCHEDULE) "Programación" else tab.label,
                        style = MaterialTheme.typography.headlineLarge,
                        color = BahiaTextPrimary,
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    IconButton(onClick = onOpenRadioAlarm) {
                        Icon(Icons.Rounded.Alarm, "Despertador", tint = if (uiState.radioAlarm.enabled) BahiaAccent else BahiaTextPrimary)
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Tune, "Ajustes", tint = BahiaTextPrimary)
                    }
                }
            }

            when (tab) {
                RadioTab.LIVE -> Unit
                RadioTab.STATION -> {
                    val catalog = uiState.catalog.history
                    val history = recentTracks
                    if (catalog.isNotEmpty()) {
                        item {
                            OutlinedTextField(
                                recentFilter, { recentFilter = it }, Modifier.fillMaxWidth(), singleLine = true,
                                placeholder = { Text("Buscar en el historial") },
                                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                                trailingIcon = {
                                    if (recentFilter.isNotEmpty()) IconButton({ recentFilter = "" }) {
                                        Icon(Icons.Rounded.Close, "Borrar búsqueda")
                                    }
                                },
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = BahiaSurface, unfocusedBorderColor = Color.Transparent,
                                ),
                            )
                        }
                    }
                    if (history.isEmpty() && catalog.isNotEmpty()) {
                        item { Text("Sin coincidencias. Prueba con otro título o artista.") }
                    } else if (history.isEmpty() && uiState.catalog.historyError != null) {
                        item {
                            RetryStateCard(
                                message = uiState.catalog.historyError,
                                buttonLabel = "Reintentar",
                                onRetry = onRetryHistory,
                            )
                        }
                    } else if (history.isEmpty()) {
                        item {
                            Text(
                                text = "Cargando historial reciente de la emisora…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BahiaTextMuted,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = history,
                            key = { idx, track -> "hist_${idx}_${track.raw}" },
                        ) { idx, track ->
                            val isCurrentTrack = idx == 0 && currentTitleNormalized.isNotBlank() &&
                                track.title.lowercase().contains(currentTitleNormalized.take(14))
                            val isFav = FavoriteSong.keyFor(track.title, track.artist) in favoriteKeys
                            val displayLine = if (track.artist.isNotBlank() && track.artist != StationConfig.STATION_NAME) {
                                "${track.title} — ${track.artist}"
                            } else {
                                track.title
                            }

                            HistoryTrackRow(
                                number = idx + 1,
                                track = track,
                                isCurrentlyPlaying = isCurrentTrack,
                                isAudioPlaying = uiState.isPlaying,
                                isFavorite = isFav,
                                accentColor = BahiaAccent,
                                onToggleFavorite = { onToggleFavoriteTrack(track.title, track.artist) },
                                onRequestSong = { onRequestSong(track.title) },
                                onShareSong = { onShareSong(displayLine) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }

                RadioTab.FAVORITES -> {
                    if (uiState.favorites.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                CoverDeck(1, 116.dp, {}, {}, interactive = false)
                                Text(
                                    text = "Aún no tienes canciones favoritas",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BahiaTextPrimary,
                                )
                                Text(
                                    text = "Toca el corazón en el reproductor o en el historial para guardar tus canciones preferidas.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BahiaTextSecondary,
                                )
                            }
                        }
                    } else {
                        // F7: Search/filter bar inside Favorites when user has 4+ saved tracks
                        if (uiState.favorites.size >= 4 || favoritesFilter.isNotEmpty()) {
                            item(key = "fav_filter_bar") {
                                OutlinedTextField(
                                    value = favoritesFilter,
                                    onValueChange = { favoritesFilter = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    placeholder = {
                                        Text(
                                            text = "Filtrar favoritas por título o artista…",
                                            color = BahiaTextMuted,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = BahiaTextSecondary,
                                        )
                                    },
                                    trailingIcon = {
                                        if (favoritesFilter.isNotEmpty()) {
                                            IconButton(onClick = { favoritesFilter = "" }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Limpiar filtro de favoritas",
                                                    tint = BahiaTextSecondary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(22.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = BahiaTextPrimary,
                                        unfocusedTextColor = BahiaTextPrimary,
                                        focusedContainerColor = BahiaSurfaceElevated,
                                        unfocusedContainerColor = BahiaSurfaceElevated,
                                        focusedBorderColor = BahiaAccent,
                                        unfocusedBorderColor = BahiaDivider,
                                        cursorColor = BahiaAccent,
                                    ),
                                )
                            }
                        }

                        if (filteredFavorites.isEmpty()) {
                            item {
                                Text(
                                    text = "Ninguna favorita coincide con \"$favoritesFilter\".",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BahiaTextMuted,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }
                        } else {
                            items(
                                items = filteredFavorites,
                                key = { fav -> "fav_${fav.key}" },
                            ) { favorite ->
                                FavoriteTrackRow(
                                    favorite = favorite,
                                    onRequestThisSong = { onRequestSong(favorite.title) },
                                    onRemove = { onRemoveFavorite(favorite.key) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }
                }

                RadioTab.SCHEDULE -> {
                    val schedule = uiState.catalog.schedule
                    if (schedule.days.isEmpty() && uiState.catalog.scheduleError != null) {
                        item {
                            RetryStateCard(
                                message = uiState.catalog.scheduleError,
                                buttonLabel = "Reintentar",
                                onRetry = onRetrySchedule,
                            )
                        }
                    } else if (schedule.days.isEmpty()) {
                        item {
                            Text(
                                text = "Cargando programación semanal…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BahiaTextMuted,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }
                    } else {
                        if (schedule.stationNote.isNotBlank()) {
                            item(key = "schedule_note") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(BahiaSurfaceElevated)
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = BahiaAccent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = schedule.stationNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BahiaTextSecondary,
                                    )
                                }
                            }
                        }

                        // Put today's schedule first for instant relevance, followed by the rest of the week
                        val orderedDays = schedule.days.sortedBy { day ->
                            val diff = day.dayOfWeek - todayIsoDay
                            if (diff >= 0) diff else diff + 7
                        }

                        items(
                            items = orderedDays,
                            key = { day -> "day_${day.dayOfWeek}" },
                        ) { day ->
                            ScheduleDayCard(
                                day = day,
                                isToday = day.dayOfWeek == todayIsoDay,
                                reminderIds = reminderIds,
                                accentColor = BahiaAccent,
                                onToggleReminder = onToggleProgramReminder,
                            )
                        }

                        item(key = "schedule_alarm_cta") {
                            StudioButton(
                                onClick = onOpenRadioAlarm,
                                tint = Color.Unspecified,
                                modifier = Modifier.fillMaxWidth(),
                                contentDescription = "Configurar despertador diario con Bahía Radio Online",
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = BahiaTextPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = if (uiState.radioAlarm.enabled) {
                                        "Despertador activo (${uiState.radioAlarm.formattedTime()})"
                                    } else {
                                        "Configurar despertador con la radio"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BahiaTextPrimary,
                                )
                            }
                        }
                    }
                }
            }

            // Clean station bio footer
            item {
                StationActions(
                    onRequestSong = { onRequestSong(null) },
                    onGreeting = { onOpenUrl(StationConfig.buildWhatsAppGreetingUrl(uiState.metadata.currentTrack?.displayLine)) },
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "Sobre la emisora",
                    style = MaterialTheme.typography.labelLarge,
                    color = BahiaTextPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = StationConfig.STATION_BIO,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BahiaTextSecondary,
                )
                Spacer(modifier = Modifier.height(14.dp))
                StudioButton(
                    onClick = onOpenAbout,
                    modifier = Modifier.fillMaxWidth(),
                    contentDescription = "Abrir Acerca de la aplicación y enlaces oficiales",
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = BahiaTextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Acerca de y enlaces oficiales",
                        style = MaterialTheme.typography.labelLarge,
                        color = BahiaTextPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun RetryStateCard(
    message: String,
    buttonLabel: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(BahiaSurface)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = BahiaTextSecondary,
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(BahiaAction)
                .clickable(onClick = onRetry)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = buttonLabel,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun ScheduleDayCard(
    day: ScheduleDay,
    isToday: Boolean,
    reminderIds: Set<String>,
    accentColor: Color,
    onToggleReminder: (ScheduleSlot) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isToday) BahiaSurfaceElevated else BahiaSurface,
            )
            .border(
                width = 1.dp,
                color = if (isToday) accentColor.copy(alpha = 0.45f) else BahiaSurfaceElevated,
                shape = RoundedCornerShape(20.dp),
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = day.dayName,
                style = MaterialTheme.typography.titleMedium,
                color = BahiaTextPrimary,
                modifier = Modifier.semantics { heading() },
            )
            if (isToday) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentColor.copy(alpha = 0.24f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "HOY",
                        style = MaterialTheme.typography.labelSmall,
                        color = BahiaTextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (day.slots.isEmpty()) {
            Text(
                text = day.fallbackSummary.ifBlank { "Todo el día: Música continua." },
                style = MaterialTheme.typography.bodyMedium,
                color = BahiaTextSecondary,
            )
        } else {
            day.slots.forEachIndexed { index, slot ->
                if (index > 0) {
                    HorizontalDivider(color = BahiaDivider)
                }
                val hasReminder = slot.id in reminderIds
                val canRemind = slot.startHour != null && slot.startMinute != null
                val timeRange = if (slot.endTime.isNotBlank()) {
                    "${slot.startTime} – ${slot.endTime}"
                } else {
                    slot.startTime
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "${day.dayName}, $timeRange: ${slot.title}"
                            },
                    ) {
                        if (timeRange.isNotBlank()) {
                            Text(
                                text = timeRange,
                                style = MaterialTheme.typography.labelMedium,
                                color = accentColor,
                            )
                        }
                        Text(
                            text = slot.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = BahiaTextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (slot.description.isNotBlank()) {
                            Text(
                                text = slot.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BahiaTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (canRemind) {
                        IconButton(onClick = { onToggleReminder(slot) }) {
                            Icon(
                                imageVector = if (hasReminder) {
                                    Icons.Rounded.NotificationsActive
                                } else {
                                    Icons.Rounded.NotificationsNone
                                },
                                contentDescription = if (hasReminder) {
                                    "Quitar recordatorio de ${slot.title}"
                                } else {
                                    "Activar recordatorio 10 minutos antes de ${slot.title}"
                                },
                                tint = if (hasReminder) accentColor else BahiaTextMuted,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryTrackRow(
    number: Int,
    track: HistoryTrack,
    isCurrentlyPlaying: Boolean,
    isAudioPlaying: Boolean,
    isFavorite: Boolean,
    accentColor: Color,
    onToggleFavorite: () -> Unit,
    onRequestSong: () -> Unit,
    onShareSong: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowBg = if (isCurrentlyPlaying) {
        BahiaSurfaceElevated
    } else {
        Color.Transparent
    }

    val eqScale = if (isCurrentlyPlaying && isAudioPlaying) {
        val transition = rememberInfiniteTransition(label = "eqPulse")
        val pulse by transition.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(650),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "eqScaleValue",
        )
        pulse
    } else {
        1f
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(rowBg)
            .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) {
                    contentDescription = if (isCurrentlyPlaying) {
                        "Sonando ahora: ${track.title} de ${track.artist}"
                    } else {
                        "Canción $number: ${track.title} de ${track.artist}"
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.width(30.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (isCurrentlyPlaying) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer {
                                scaleX = eqScale
                                scaleY = eqScale
                            },
                    )
                } else {
                    Text(
                        text = "%02d".format(Locale.US, number),
                        style = MaterialTheme.typography.labelLarge,
                        color = BahiaTextMuted,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCurrentlyPlaying) BahiaTextPrimary else BahiaTextPrimary.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BahiaTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Box {
            var expanded by remember { mutableStateOf(false) }
            IconButton(onClick = { expanded = true }) {
                Icon(Icons.Rounded.MoreHoriz, "Opciones de ${track.title}", tint = BahiaTextSecondary)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("Pedir canción") },
                    leadingIcon = { Icon(Icons.Rounded.MusicNote, null) },
                    onClick = {
                        expanded = false
                        onRequestSong()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Compartir") },
                    leadingIcon = { Icon(Icons.Rounded.Share, null) },
                    onClick = {
                        expanded = false
                        onShareSong()
                    },
                )
            }
        }

        IconButton(
            onClick = onToggleFavorite,
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (isFavorite) {
                    "Quitar ${track.title} de favoritas"
                } else {
                    "Guardar ${track.title} en favoritas"
                },
                tint = if (isFavorite) BahiaAccent else BahiaTextMuted,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun FavoriteTrackRow(
    favorite: FavoriteSong,
    onRequestThisSong: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(BahiaSurface)
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Favorita: ${favorite.title}, de ${favorite.artist}"
                },
        ) {
            Text(
                text = favorite.title,
                style = MaterialTheme.typography.titleMedium,
                color = BahiaTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = favorite.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = BahiaTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(BahiaAction)
                .semantics {
                    role = Role.Button
                    contentDescription = "Buscar y pedir ${favorite.title} en la emisora"
                }
                .clickable(onClick = onRequestThisSong)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Pedir",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }

        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Quitar ${favorite.title} de favoritas",
                tint = BahiaTextMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
