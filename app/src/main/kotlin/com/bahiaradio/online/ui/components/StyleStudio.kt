package com.bahiaradio.online.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bahiaradio.online.data.*

@Composable
internal fun StyleStudio(style: RadioStyle, change: (RadioStyle) -> Unit) {
    val index = style.cover.takeIf { it in gallery.indices } ?: 0
    val selected = gallery[index]
    val scheme = MaterialTheme.colorScheme
    val title = MaterialTheme.typography.titleMedium
    val thumbnail = Modifier.size(78.dp).clip(frameShape(style.shape))

    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(scheme.primaryContainer)
        .padding(12.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AsyncImage(selected.image, null, thumbnail, contentScale = ContentScale.Crop)
        Column(Modifier.weight(1f)) {
            Text(selected.title, style = title, color = scheme.onPrimaryContainer)
            Text("Vista previa", style = MaterialTheme.typography.labelMedium)
        }
        Box(Modifier.size(40.dp).background(scheme.primary, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.GraphicEq, null, tint = scheme.onPrimary)
        }
    }
    Text("Color de la app", style = title, modifier = Modifier.padding(top = 10.dp).semantics { heading() })
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        RadioColor.entries.chunked(3).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                group.forEach { option ->
                    val active = option == style.color
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                        .background(if (active) scheme.primaryContainer else scheme.surface)
                        .selectable(active, role = Role.RadioButton) { change(style.copy(color = option)) }
                        .padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(32.dp).background(Color(option.day), CircleShape)
                            .border(1.dp, Color(option.night), CircleShape), contentAlignment = Alignment.Center) {
                            if (active) Icon(Icons.Rounded.Check, null, Modifier.size(21.dp), tint = Color.White)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(option.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
    if (style.color == RadioColor.AUTO) {
        Text("El azul se adapta a la canción y al tema de Android.", style = MaterialTheme.typography.bodySmall)
    }
    Text("Forma de la portada", style = title, modifier = Modifier.padding(top = 10.dp).semantics { heading() })
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CoverShape.entries.forEach { frame ->
            val active = frame == style.shape
            Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                .background(if (active) scheme.primaryContainer else scheme.surface)
                .selectable(active, role = Role.RadioButton) { change(style.copy(shape = frame)) }
                .padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val shape = if (frame == CoverShape.SLEEVE) RoundedCornerShape(9.dp) else frameShape(frame)
                Box(Modifier.size(32.dp).background(scheme.primary, shape), contentAlignment = Alignment.Center) {
                    if (active) Icon(Icons.Rounded.Check, null, Modifier.size(21.dp), tint = scheme.onPrimary)
                }
                Spacer(Modifier.height(5.dp))
                Text(frame.label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
    Text("Galería", style = title, modifier = Modifier.padding(top = 10.dp).semantics { heading() })
    val scroll = rememberLazyListState(index)
    LaunchedEffect(index) {
        if (scroll.layoutInfo.visibleItemsInfo.none { it.index == index }) scroll.scrollToItem(index)
    }
    LazyRow(Modifier.fillMaxWidth().selectableGroup(), state = scroll,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        itemsIndexed(gallery) { i, item ->
            val active = index == i
            val shape = RoundedCornerShape(20.dp)
            Column(Modifier.width(102.dp).clip(shape)
                .selectable(active, role = Role.RadioButton) { change(style.copy(cover = i)) },
                horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(item.image, null, Modifier.size(102.dp)
                    .then(if (active) Modifier.border(3.dp, scheme.primary, shape) else Modifier)
                    .padding(5.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
                Text(item.title, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
    Text("Elige «Canción actual» para ver la carátula del tema cuando esté disponible.",
        style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = { change(RadioStyle()) }, modifier = Modifier.fillMaxWidth()) {
        Text("Restablecer diseño")
    }
}
