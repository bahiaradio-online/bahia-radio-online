@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package com.bahiaradio.online.ui.components

import com.bahiaradio.online.ui.theme.BahiaAction
import com.bahiaradio.online.data.AppTheme
import com.bahiaradio.online.data.RadioStyle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import com.bahiaradio.online.ui.theme.BahiaBackground
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.bahiaradio.online.data.AudioProfile
import com.bahiaradio.online.data.RadioAlarmConfig
import com.bahiaradio.online.data.StreamPreference
import com.bahiaradio.online.data.StreamSource
import com.bahiaradio.online.data.UserPreferences
import com.bahiaradio.online.player.SleepTimerStatus
import com.bahiaradio.online.ui.AppUpdateUiState
import com.bahiaradio.online.ui.theme.BahiaAccent
import com.bahiaradio.online.ui.theme.BahiaDivider
import com.bahiaradio.online.ui.theme.BahiaSurface
import com.bahiaradio.online.ui.theme.BahiaSurfaceElevated
import com.bahiaradio.online.ui.theme.BahiaTextMuted
import com.bahiaradio.online.ui.theme.BahiaTextPrimary
import com.bahiaradio.online.ui.theme.BahiaTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    preferences: UserPreferences,
    activeStream: StreamSource,
    sleepTimer: SleepTimerStatus,
    radioAlarm: RadioAlarmConfig,
    cacheSizeLabel: String,
    cacheStatusMessage: String?,
    appUpdate: AppUpdateUiState,
    onStyle: (RadioStyle) -> Unit,
    onThemeChanged: (AppTheme) -> Unit,
    onPlayerEffectsChanged: (Boolean) -> Unit,
    onAutoPlayChanged: (Boolean) -> Unit,
    onLiveDjAlertsChanged: (Boolean) -> Unit,
    onStreamPreferenceChanged: (StreamPreference) -> Unit,
    onAudioProfileChanged: (AudioProfile) -> Unit,
    onOpenSystemEqualizer: (() -> Unit)?,
    onReconnect: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenRadioAlarm: () -> Unit,
    onOpenPermissions: () -> Unit,
    onClearCache: () -> Unit,
    onOpenAbout: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenAvailableUpdate: () -> Unit,
    onDismiss: () -> Unit,
    onHapticsChanged: (Boolean) -> Unit = {},
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var canNotify by androidx.compose.runtime.remember { mutableStateOf(readAppPermissionsStatus(context).notificationsGranted) }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        canNotify = readAppPermissionsStatus(context).notificationsGranted
    }
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))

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
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            var open by rememberSaveable { mutableStateOf("") }
            val toggle = { key: String -> open = if (key == open) "" else key }
            Text("Ajustes", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioButton(onOpenSleepTimer, Modifier.weight(1f), horizontalPadding = 8.dp,
                    contentDescription = if (sleepTimer.isActive) "Temporizador de apagado activo" else "Configurar temporizador de apagado") {
                    Icon(Icons.Rounded.Bedtime, null, Modifier.size(18.dp))
                    Text(if (sleepTimer.isActive) sleepTimer.formattedBadge() else "Temporizador", style = MaterialTheme.typography.labelMedium)
                }
                StudioButton(onOpenRadioAlarm, Modifier.weight(1f), horizontalPadding = 8.dp,
                    contentDescription = if (radioAlarm.enabled) "Despertador activo a las ${radioAlarm.formattedTime()}" else "Configurar despertador") {
                    Icon(Icons.Rounded.Alarm, null, Modifier.size(18.dp))
                    Text(if (radioAlarm.enabled) radioAlarm.formattedTime() else "Despertador", style = MaterialTheme.typography.labelMedium)
                }
            }

            val style = preferences.style
            SettingGroup("Personalización", "${style.color.label} · ${style.shape.label}", Icons.Rounded.Palette,
                open == "style", { toggle("style") }) {
                StyleStudio(style, onStyle)
            }
            SettingGroup("Apariencia", preferences.theme.label, Icons.Rounded.DarkMode,
                open == "theme", { toggle("theme") }) {
                AppTheme.entries.forEach { theme ->
                    RadioOptionRow(theme.label, theme.description, preferences.theme == theme) {
                        onThemeChanged(theme)
                    }
                }
            }
            SettingGroup("Sonido", preferences.audioProfile.label, Icons.Rounded.Equalizer,
                open == "sound", { toggle("sound") }) {
                AudioProfile.entries.forEach { profile ->
                    RadioOptionRow(profile.label, profile.description, preferences.audioProfile == profile) {
                        onAudioProfileChanged(profile)
                    }
                }
                if (onOpenSystemEqualizer != null) {
                    StudioButton(onOpenSystemEqualizer, Modifier.fillMaxWidth()) { Text("Ecualizador del sistema") }
                }
            }
            SettingGroup("Señal de audio", activeStream.label, Icons.Rounded.GraphicEq,
                open == "stream", { toggle("stream") }) {
                StreamPreference.entries.forEach { option ->
                    RadioOptionRow(option.label, option.description, preferences.streamPreference == option) {
                        onStreamPreferenceChanged(option)
                    }
                }
                StudioButton({ onReconnect(); onDismiss() }, Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Refresh, null)
                    Text("Reconectar")
                }
            }
            SettingGroup("Reproductor y avisos", "Movimiento, inicio y cabina", Icons.Rounded.Tune,
                open == "options", { toggle("options") }) {
                AccessibleSwitchRow("Animaciones", "Navegación, portadas y ondas en movimiento", preferences.playerEffectsEnabled, onPlayerEffectsChanged)
                AccessibleSwitchRow("Vibración al navegar", "Al cambiar de sección o abrir acciones rápidas", preferences.haptics, onHapticsChanged)
                AccessibleSwitchRow("Inicio automático", "Escuchar al abrir la app", preferences.autoPlayOnStart, onAutoPlayChanged)
                AccessibleSwitchRow("Avisos de cabina", "Cuando entre un locutor", preferences.liveDjAlertsEnabled && canNotify, onLiveDjAlertsChanged)
                StudioButton(onOpenPermissions, Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Security, null)
                    Text("Revisar permisos")
                }
            }
            SettingGroup("Almacenamiento", cacheSizeLabel, Icons.Rounded.CleaningServices,
                open == "storage", { toggle("storage") }) {
                Text("Borra las portadas y los datos temporales. Tus favoritas se conservan.", style = MaterialTheme.typography.bodyMedium)
                StudioButton(onClearCache, Modifier.fillMaxWidth()) { Text("Limpiar caché") }
                cacheStatusMessage?.let { Text(it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
            }
            SettingGroup("Aplicación", appUpdate.availableUpdate?.let { "Disponible ${it.versionTag}" } ?: "Versión ${appUpdate.currentVersion}",
                Icons.Rounded.Info, open == "app", { toggle("app") }) {
                StudioButton(
                    onClick = if (appUpdate.availableUpdate == null) onCheckUpdates else onOpenAvailableUpdate,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (appUpdate.isChecking) androidx.compose.material3.LoadingIndicator(Modifier.size(22.dp))
                    Text(if (appUpdate.availableUpdate == null) "Buscar actualizaciones" else "Ver nueva versión")
                }
                appUpdate.settingsStatusMessage?.let { Text(it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
                StudioButton(onOpenAbout, Modifier.fillMaxWidth()) { Text("Acerca de Bahía Radio") }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SettingGroup(
    title: String,
    value: String,
    icon: ImageVector,
    expanded: Boolean,
    toggle: () -> Unit,
    options: @Composable ColumnScope.() -> Unit,
) {
    val angle by animateFloatAsState(if (expanded) 180f else 0f)
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(BahiaBackground)) {
        androidx.compose.material3.ListItem(
            onClick = toggle,
            modifier = Modifier.semantics { role = Role.Button; stateDescription = if (expanded) "Sección expandida" else "Sección contraída" },
            leadingContent = { SignalBadge(icon, expanded) },
            supportingContent = { Text(value) },
            trailingContent = { Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.rotate(angle)) },
            colors = androidx.compose.material3.ListItemDefaults.colors(containerColor = BahiaBackground),
        ) { Text(title, style = MaterialTheme.typography.titleMedium) }
        AnimatedVisibility(expanded) {
            Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp), content = options)
        }
    }
}


@Composable
private fun RadioOptionRow(
    label: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    androidx.compose.material3.ListItem(
        selected = isSelected, onClick = onClick,
        modifier = Modifier.semantics { role = Role.RadioButton },
        leadingContent = {
            Icon(if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                null, tint = if (isSelected) BahiaAccent else BahiaTextMuted)
        },
        supportingContent = { Text(description) },
    ) { Text(label, style = MaterialTheme.typography.titleMedium) }
}

@Composable
private fun AccessibleSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .semantics(mergeDescendants = true) {
                role = Role.Switch
                stateDescription = if (checked) "Activado" else "Desactivado"
            }
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = BahiaTextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = BahiaTextSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = BahiaAccent,
                uncheckedThumbColor = BahiaTextSecondary,
                uncheckedTrackColor = BahiaSurfaceElevated,
            ),
        )
    }
}
