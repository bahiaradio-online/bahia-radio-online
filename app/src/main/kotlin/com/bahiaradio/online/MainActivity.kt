package com.bahiaradio.online

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import com.bahiaradio.online.data.AppTheme
import com.bahiaradio.online.ui.RadioUiState
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.bahiaradio.online.ui.components.*
import com.bahiaradio.online.data.StationConfig
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bahiaradio.online.data.AppUpdateManager
import com.bahiaradio.online.data.DeepLinkAction
import com.bahiaradio.online.data.DeepLinkRouter
import com.bahiaradio.online.data.InstallLaunchResult

import com.bahiaradio.online.player.AudioProfileManager
import com.bahiaradio.online.player.LiveDjNotifier
import com.bahiaradio.online.ui.RadioTab
import com.bahiaradio.online.ui.RadioViewModel
import androidx.compose.foundation.background
import com.bahiaradio.online.ui.theme.BahiaBackground
import com.bahiaradio.online.ui.screens.NowPlayingScreen
import com.bahiaradio.online.ui.screens.StationHistoryScreen
import com.bahiaradio.online.ui.theme.BahiaRadioTheme

class MainActivity : ComponentActivity() {

    private val radioViewModel: RadioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleLaunchIntent(intent)

        setContent {
            val state by radioViewModel.uiState.collectAsStateWithLifecycle()
            val dark = when (state.preferences.theme) {
                AppTheme.SYSTEM -> isSystemInDarkTheme()
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
            }
            LaunchedEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }
            BahiaRadioTheme(dark, state.dynamicColors.accent.takeIf { state.metadata.artworkUrl != null }, state.preferences.style.color) {
                StationImages { BahiaRadioApp(viewModel = radioViewModel, uiState = state) }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(LiveDjNotifier.EXTRA_AUTO_PLAY, false)) {
            radioViewModel.finishWelcome()
            intent.removeExtra(LiveDjNotifier.EXTRA_AUTO_PLAY)
            radioViewModel.selectTab(RadioTab.LIVE)
            radioViewModel.handleExternalAutoPlay()
        }

        val action = DeepLinkRouter.parse(intent.dataString)
        if (action != DeepLinkAction.None) {
            radioViewModel.finishWelcome()
            intent.data = null
            when (action) {
                DeepLinkAction.OpenAndPlayLive -> {
                    radioViewModel.selectTab(RadioTab.LIVE)
                    radioViewModel.handleExternalAutoPlay()
                }

                is DeepLinkAction.OpenSongRequest -> {
                    radioViewModel.openSongRequest(action.prefillQuery)
                }

                DeepLinkAction.OpenStationTab -> {
                    radioViewModel.selectTab(RadioTab.STATION)
                }

                DeepLinkAction.None -> Unit
            }
        }
    }
}

@Composable
private fun BahiaRadioApp(
    viewModel: RadioViewModel,
    uiState: RadioUiState,
) {
    val tab by viewModel.currentTab.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // C5: Inform service & ViewModel when UI enters foreground/background for adaptive polling
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.onUiForegroundChanged(true)
                Lifecycle.Event.ON_STOP -> viewModel.onUiForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.onUiForegroundChanged(false)
        }
    }

    val welcome by viewModel.showWelcome.collectAsStateWithLifecycle()
    if (welcome != false) {
        if (welcome == true) WelcomeScreen(uiState.preferences.playerEffectsEnabled,
            listen = { viewModel.finishWelcome(play = true) },
            explore = { viewModel.finishWelcome(); viewModel.selectTab(RadioTab.STATION) })
        else Box(Modifier.fillMaxSize().background(BahiaBackground))
        return
    }

    val feedback = androidx.compose.ui.platform.LocalHapticFeedback.current
    val vibrate = {
        if (uiState.preferences.haptics)
            feedback.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.ContextClick)
    }
    var immersive by remember(tab) { mutableStateOf(false) }
    var menu by rememberSaveable { mutableStateOf(false) }
    val actions = { vibrate(); menu = true }
    val select: (RadioTab) -> Unit = { target ->
        if (tab != target) vibrate()
        viewModel.selectTab(target)
    }
    var pendingAlert by rememberSaveable { mutableStateOf<String?>(null) }
    val notices = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val choice = pendingAlert
        pendingAlert = null
        if (granted && choice != null) {
            if (choice == "dj") viewModel.setLiveDjAlertsEnabled(true)
            else uiState.catalog.schedule.days.flatMap { it.slots }.firstOrNull { it.id == choice }
                ?.let(viewModel::toggleProgramReminder)
        } else android.widget.Toast.makeText(context,
            "Activa las notificaciones en Ajustes para recibir avisos.", android.widget.Toast.LENGTH_LONG).show()
    }
    fun needsPermission(key: String): Boolean {
        if (android.os.Build.VERSION.SDK_INT < 33 || readAppPermissionsStatus(context).notificationsGranted) return false
        pendingAlert = key
        notices.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        return true
    }

    val shareStation: () -> Unit = {
        shareBahiaRadio(
            context = context,
            songLine = uiState.metadata.currentTrack?.displayLine,
        )
    }

    val shareSpecificSong: (String) -> Unit = { songLine ->
        shareBahiaRadio(
            context = context,
            songLine = songLine,
        )
    }

    val openExternalUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    val systemEqualizerIntent = remember(uiState.audioSessionId) {
        AudioProfileManager.buildSystemEqualizerIntent(context, uiState.audioSessionId)
    }

    androidx.activity.compose.BackHandler(enabled = tab != RadioTab.LIVE) {
        viewModel.selectTab(RadioTab.LIVE)
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(BahiaBackground).navigationBarsPadding()
        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))) {
        val rail = maxWidth >= 680.dp || (maxWidth >= 520.dp && maxWidth > maxHeight)
        Row(Modifier.fillMaxSize()) {
            if (rail && !immersive) StationRail(tab, select, actions)
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                val tabStates = rememberSaveableStateHolder()
                Box(Modifier.widthIn(max = if (tab == RadioTab.LIVE) 1250.dp else 760.dp).fillMaxWidth().weight(1f)) {
                    tabStates.SaveableStateProvider(tab) {
                        // Only compose the destination. Never wait for the outgoing list to fade away.
                        val alpha = remember { Animatable(if (uiState.preferences.playerEffectsEnabled) 0.7f else 1f) }
                        LaunchedEffect(tab) { alpha.animateTo(1f, tween(120)) }
                        Box(Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha.value }) {
                            when (tab) {
                                RadioTab.LIVE -> NowPlayingScreen(
                                    uiState = uiState,
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onToggleFavorite = viewModel::toggleCurrentTrackFavorite,
                                    onOpenSleepTimer = viewModel::openSleepTimer,
                                    onReconnect = viewModel::reconnectStream,
                                    onAnnounceWhatIsPlaying = viewModel::announceWhatIsPlaying,
                                    onShare = shareStation,
                                    onRequestSong = { viewModel.openSongRequest() },
                                    onOpenUrl = openExternalUrl,
                                    onOpenSettings = viewModel::openSettings,
                                    onStream = viewModel::setStreamPreference,
                                    onProfile = viewModel::setAudioProfile,
                                    onAlarm = viewModel::openRadioAlarm,
                                    onStyle = viewModel::setStyle,
                                    onExpanded = { immersive = it },
                                    onSchedule = { select(RadioTab.SCHEDULE) },
                                )

                                RadioTab.HOME -> MyStation(uiState, select, viewModel::openSettings,
                                    viewModel::openRadioAlarm, viewModel::openSleepTimer, viewModel::openAbout)
                                else -> StationHistoryScreen(
                                    onSection = select,
                                    uiState = uiState,
                                    tab = tab,
                                    onShareSong = shareSpecificSong,
                                    onRequestSong = viewModel::openSongRequest,
                                    onToggleFavoriteTrack = viewModel::toggleTrackFavorite,
                                    onRemoveFavorite = viewModel::removeFavorite,
                                    onToggleProgramReminder = { slot ->
                                        if (uiState.programReminders.any { it.slotId == slot.id } || !needsPermission(slot.id))
                                            viewModel.toggleProgramReminder(slot)
                                    },
                                    onOpenRadioAlarm = viewModel::openRadioAlarm,
                                    onRefreshStation = viewModel::refreshStationCatalog,
                                    onRetryHistory = viewModel::retryHistory,
                                    onRetrySchedule = viewModel::retrySchedule,
                                    onOpenUrl = openExternalUrl,
                                    onOpenSettings = viewModel::openSettings,
                                    onOpenAbout = viewModel::openAbout,
                                )
                            }
                        }
                    }
                }

                if (!immersive) RadioNavigation(
                    selectedTab = tab,
                    uiState = uiState,
                    onSelect = select,
                    onPlay = viewModel::togglePlayPause,
                    onRequest = actions,
                    rail = rail,
                )
            }
        }
    }
    if (menu) QuickActions(
        close = { menu = false },
        request = { viewModel.openSongRequest() },
        greeting = { openExternalUrl(StationConfig.buildWhatsAppGreetingUrl(uiState.metadata.currentTrack?.displayLine)) },
        share = shareStation, motion = uiState.preferences.playerEffectsEnabled,
    )

    Box {
        // 4. Quick Settings Modal Sheet
        if (uiState.isSettingsOpen) {
            SettingsBottomSheet(
                preferences = uiState.preferences,
                activeStream = uiState.activeStream,
                sleepTimer = uiState.sleepTimer,
                radioAlarm = uiState.radioAlarm,
                cacheSizeLabel = uiState.cacheSizeLabel,
                cacheStatusMessage = uiState.cacheStatusMessage,
                appUpdate = uiState.appUpdate,
                onThemeChanged = viewModel::setTheme,
                onStyle = viewModel::setStyle,
                onPlayerEffectsChanged = viewModel::setPlayerEffectsEnabled,
                onAutoPlayChanged = viewModel::setAutoPlayOnStart,
                onHapticsChanged = viewModel::setHaptics,
                onLiveDjAlertsChanged = { enabled ->
                    if (!enabled || !needsPermission("dj")) viewModel.setLiveDjAlertsEnabled(enabled)
                },
                onStreamPreferenceChanged = viewModel::setStreamPreference,
                onAudioProfileChanged = viewModel::setAudioProfile,
                onOpenSystemEqualizer = systemEqualizerIntent?.let { eqIntent ->
                    {
                        runCatching { context.startActivity(eqIntent) }
                    }
                },
                onReconnect = viewModel::reconnectStream,
                onOpenSleepTimer = viewModel::openSleepTimer,
                onOpenRadioAlarm = viewModel::openRadioAlarm,
                onOpenPermissions = viewModel::openPermissionsDialog,
                onClearCache = viewModel::clearAppCaches,
                onOpenAbout = viewModel::openAbout,
                onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
                onOpenAvailableUpdate = viewModel::openUpdateDialog,
                onDismiss = viewModel::closeSettings,
            )
        }

        // 4b. About & Official Links Sheet
        if (uiState.isAboutOpen) {
            AboutBottomSheet(
                onOpenUrl = openExternalUrl,
                onDismiss = viewModel::closeAbout,
            )
        }

        // 5. Sleep Timer Bottom Sheet
        if (uiState.isSleepTimerOpen) {
            SleepTimerBottomSheet(
                status = uiState.sleepTimer,
                onSelectMinutes = viewModel::setSleepTimerMinutes,
                onSelectEndOfTrack = viewModel::setSleepTimerEndOfTrack,
                onCancelTimer = viewModel::cancelSleepTimer,
                onDismiss = viewModel::closeSleepTimer,
            )
        }

        // 5b. Radio Alarm Bottom Sheet (F8)
        if (uiState.isRadioAlarmOpen) {
            RadioAlarmBottomSheet(
                config = uiState.radioAlarm,
                onSave = viewModel::saveRadioAlarm,
                onDismiss = viewModel::closeRadioAlarm,
            )
        }

        // 6. In-App Native Song Request Sheet
        if (uiState.songRequest.isOpen) {
            SongRequestBottomSheet(
                state = uiState.songRequest,
                onQueryChange = viewModel::updateSongRequestQuery,
                onSearch = viewModel::searchSongCatalog,
                onRequestTrack = viewModel::submitSongRequest,
                onDismiss = viewModel::closeSongRequest,
            )
        }

        // 7. Optional permission review from Settings
        if (uiState.isPermissionsDialogOpen) {
            PermissionReviewDialog(
                onFinished = viewModel::closePermissionsDialog,
            )
        }

        // 8. GitHub Releases In-App Update Dialog
        if (uiState.appUpdate.isDialogVisible && uiState.appUpdate.availableUpdate != null && !uiState.isPermissionsDialogOpen) {
            val triggerInstall: (java.io.File) -> Unit = { apkFile ->
                when (val result = AppUpdateManager.launchApkInstall(context, apkFile)) {
                    InstallLaunchResult.Launched -> {
                        viewModel.markNeedsInstallPermission(false)
                    }

                    is InstallLaunchResult.NeedsInstallPermission -> {
                        viewModel.markNeedsInstallPermission(true)
                        runCatching { context.startActivity(result.settingsIntent) }
                    }

                    is InstallLaunchResult.Failed -> {
                        viewModel.setUpdateDialogError(result.message)
                    }
                }
            }

            UpdateAvailableDialog(
                updateState = uiState.appUpdate,
                onDownloadAndInstall = {
                    viewModel.downloadUpdateApk(onReadyToInstall = triggerInstall)
                },
                onInstallDownloaded = {
                    uiState.appUpdate.downloadedApkFile?.let(triggerInstall)
                },
                onDismiss = viewModel::dismissUpdateDialog,
            )
        }
    }
}

private fun shareBahiaRadio(
    context: Context,
    songLine: String?,
) {
    val shareMessage = if (!songLine.isNullOrBlank()) {
        context.getString(
            R.string.share_message_with_song,
            songLine,
            StationConfig.SMART_LIVE_URL,
        )
    } else {
        context.getString(
            R.string.share_message_default,
            StationConfig.SMART_LIVE_URL,
        )
    }

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, StationConfig.STATION_NAME)
        putExtra(Intent.EXTRA_TEXT, shareMessage)
    }
    val chooser = Intent.createChooser(
        sendIntent,
        context.getString(R.string.share_chooser_title),
    )
    context.startActivity(chooser)
}
