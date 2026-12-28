@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package com.bahiaradio.online.ui.components

import com.bahiaradio.online.ui.theme.BahiaAction
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bahiaradio.online.data.RequestableTrack
import com.bahiaradio.online.ui.SongRequestUiState
import com.bahiaradio.online.ui.theme.BahiaAccent
import com.bahiaradio.online.ui.theme.BahiaDivider
import com.bahiaradio.online.ui.theme.BahiaLiveRed
import com.bahiaradio.online.ui.theme.BahiaSurface
import com.bahiaradio.online.ui.theme.BahiaSurfaceElevated
import com.bahiaradio.online.ui.theme.BahiaTextMuted
import com.bahiaradio.online.ui.theme.BahiaTextPrimary
import com.bahiaradio.online.ui.theme.BahiaTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongRequestBottomSheet(
    state: SongRequestUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onRequestTrack: (RequestableTrack) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    val keyboardController = LocalSoftwareKeyboardController.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BahiaSurface,
        contentColor = BahiaTextPrimary,
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = androidx.compose.foundation.shape.CornerSize(0.dp), bottomEnd = androidx.compose.foundation.shape.CornerSize(0.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SignalBadge(Icons.Rounded.Search, true, Modifier.padding(end = 12.dp))
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Pedir una canción",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BahiaTextPrimary,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Elige un tema para la cabina",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BahiaTextSecondary,
                    )
                }

                StudioIconButton(
                    onClick = onDismiss,
                    size = 40.dp,
                    contentDescription = "Cerrar pedidos de canciones",
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = BahiaTextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Título o artista…",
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
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Borrar búsqueda",
                                    tint = BahiaTextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = BahiaTextPrimary,
                        unfocusedTextColor = BahiaTextPrimary,
                        focusedContainerColor = BahiaSurfaceElevated,
                        unfocusedContainerColor = BahiaSurfaceElevated,
                        focusedBorderColor = BahiaAccent,
                        unfocusedBorderColor = BahiaTextMuted.copy(alpha = 0.35f),
                        cursorColor = BahiaAccent,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            keyboardController?.hide()
                            onSearch()
                        },
                    ),
                )

                StudioIconButton(
                    onClick = {
                        keyboardController?.hide()
                        onSearch()
                    },
                    size = 52.dp,
                    tint = BahiaAction,
                    contentDescription = "Buscar canciones en la emisora",
                ) {
                    if (state.isSearching) {
                        LoadingIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            // Live feedback banner (confirmation or station rate limit)
            state.feedbackMessage?.let { feedback ->
                val accent = if (state.feedbackIsError) BahiaLiveRed else BahiaAccent
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .semantics(mergeDescendants = true) {
                            liveRegion = LiveRegionMode.Polite
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (state.feedbackIsError) Icons.Rounded.MusicNote else Icons.Rounded.Check,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BahiaTextPrimary,
                    )
                }
            }

            // Search count summary
            state.summaryMessage?.let { summary ->
                Text(
                    text = summary,
                    style = MaterialTheme.typography.labelMedium,
                    color = BahiaTextSecondary,
                    modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    },
                )
            }

            // Results list
            if (state.results.isEmpty() && !state.isSearching) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        CoverDeck(0, 110.dp, {}, {}, interactive = false)
                        Text(
                            text = if (state.summaryMessage == null) {
                                "Busca una canción por título o artista."
                            } else {
                                "Prueba con otra palabra clave o el nombre del artista."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = BahiaTextSecondary,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(
                        items = state.results,
                        key = { it.trackId },
                    ) { track ->
                        val isSubmitting = state.requestingTrackId == track.trackId
                        val isRequested = track.trackId in state.requestedTrackIds

                        RequestableTrackRow(
                            track = track,
                            isSubmitting = isSubmitting,
                            isRequested = isRequested,
                            onRequest = { onRequestTrack(track) },
                        )
                        HorizontalDivider(color = BahiaDivider)
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestableTrackRow(
    track: RequestableTrack,
    isSubmitting: Boolean,
    isRequested: Boolean,
    onRequest: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp).clip(RoundedCornerShape(20.dp))
            .background(BahiaSurfaceElevated).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) {
                    contentDescription = "${track.title}, de ${track.artist}"
                },
        ) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium,
                color = BahiaTextPrimary,
                maxLines = 2,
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

        StudioButton(
            onClick = {
                if (!isSubmitting && !isRequested) {
                    onRequest()
                }
            },
            tint = if (isRequested) Color(0xFF1A7F4B) else BahiaAction,
            horizontalPadding = 14.dp,
            minHeight = 40.dp,
            contentDescription = if (isRequested) {
                "${track.title} ya fue pedida"
            } else {
                "Pedir ${track.title} de ${track.artist}"
            },
        ) {
            when {
                isSubmitting -> {
                    LoadingIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                    )
                }

                isRequested -> {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Pedida",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }

                else -> {
                    Text(
                        text = "Pedir",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
            }
        }
    }
}
