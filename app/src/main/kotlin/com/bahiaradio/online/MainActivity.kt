package com.bahiaradio.online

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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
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
import com.bahiaradio.online.data.StationConfig
import com.bahiaradio.online.player.AudioProfileManager
import com.bahiaradio.online.player.LiveDjNotifier
import com.bahiaradio.online.ui.RadioTab
import com.bahiaradio.online.ui.RadioViewModel
import com.bahiaradio.online.ui.components.AboutBottomSheet
import com.bahiaradio.online.ui.components.RadioNavigation
import androidx.compose.foundation.background
import com.bahiaradio.online.ui.theme.BahiaBackground
import com.bahiaradio.online.ui.components.FirstLaunchPermissionsDialog
import com.bahiaradio.online.ui.components.RadioAlarmBottomSheet
import com.bahiaradio.online.ui.components.SettingsBottomSheet
import com.bahiaradio.online.ui.components.SleepTimerBottomSheet
import com.bahiaradio.online.ui.components.SongRequestBottomSheet
import com.bahiaradio.online.ui.components.UpdateAvailableDialog
import com.bahiaradio.online.ui.screens.NowPlayingScreen
import com.bahiaradio.online.ui.screens.StationHistoryScreen
import com.bahiaradio.online.ui.theme.BahiaRadioTheme

class MainActivity : ComponentActivity() {

    private val radioViewModel: RadioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )

        handleLaunchIntent(intent)

        setContent {
            BahiaRadioTheme {
                BahiaRadioApp(viewModel = radioViewModel)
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
            intent.removeExtra(LiveDjNotifier.EXTRA_AUTO_PLAY)
            radioViewModel.selectTab(RadioTab.LIVE)
            radioViewModel.handleExternalAutoPlay()
        }

        val action = DeepLinkRouter.parse(intent.dataString)
        if (action != DeepLinkAction.None) {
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
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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

    androidx.activity.compose.BackHandler(enabled = uiState.selectedTab != RadioTab.LIVE) {
        viewModel.selectTab(RadioTab.LIVE)
    }
    Column(
        Modifier.fillMaxSize().background(BahiaBackground).navigationBarsPadding()
    ) {
        AnimatedContent(
            targetState = uiState.selectedTab,
            transitionSpec = {
                val movingForward = targetState.ordinal > initialState.ordinal
                val slideOffset: (Int) -> Int = { width ->
                    val delta = (width * 0.06f).toInt()
                    if (movingForward) delta else -delta
                }
                (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(tween(280, easing = FastOutSlowInEasing), slideOffset))
                    .togetherWith(
                        fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                            slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { width ->
                                -slideOffset(width)
                            },
                    )
            },
            label = "radioTabTransition",
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) { tab ->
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
                )

                else -> StationHistoryScreen(
                    uiState = uiState,
                    tab = tab,
                    onShareSong = shareSpecificSong,
                    onRequestSong = viewModel::openSongRequest,
                    onToggleFavoriteTrack = viewModel::toggleTrackFavorite,
                    onRemoveFavorite = viewModel::removeFavorite,
                    onToggleProgramReminder = viewModel::toggleProgramReminder,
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

        RadioNavigation(
            uiState = uiState,
            onSelect = viewModel::selectTab,
            onPlay = viewModel::togglePlayPause,
            onRequest = { viewModel.openSongRequest() },
        )
    }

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
                onPlayerEffectsChanged = viewModel::setPlayerEffectsEnabled,
                onAutoPlayChanged = viewModel::setAutoPlayOnStart,
                onLiveDjAlertsChanged = viewModel::setLiveDjAlertsEnabled,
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

        // 7. First-Launch / App Permissions Guided Dialog
        if (uiState.isPermissionsDialogOpen) {
            FirstLaunchPermissionsDialog(
                onFinished = viewModel::completePermissionsOnboarding,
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
