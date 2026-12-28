@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.bahiaradio.online.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun SignalBadge(icon: ImageVector, active: Boolean = false, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val shape = if (active) MaterialShapes.Cookie9Sided else MaterialShapes.Square
    Box(modifier.size(48.dp).background(
        if (active) scheme.tertiaryContainer else scheme.primaryContainer, shape.toShape()),
        contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = if (active) scheme.onTertiaryContainer else scheme.onPrimaryContainer)
    }
}

@Composable
fun DurationChoices(values: List<Int>, selected: Int?, unit: String, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        values.forEachIndexed { i, value ->
            ToggleButton(
                checked = selected == value,
                onCheckedChange = { onSelect(value) },
                shapes = when (i) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    values.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                modifier = Modifier.weight(1f).heightIn(min = 64.dp).semantics {
                    contentDescription = "$value " + if (unit == "min") "minutos" else "segundos"
                },
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(value.toString(), style = MaterialTheme.typography.headlineSmall)
                    Text(unit, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
