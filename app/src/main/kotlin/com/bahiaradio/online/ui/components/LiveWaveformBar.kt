package com.bahiaradio.online.ui.components

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.bahiaradio.online.ui.theme.BahiaTextMuted
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LiveWaveformBar(
    baseElapsedSeconds: Int,
    durationSeconds: Int,
    fetchedAtElapsedRealtimeMs: Long,
    isPlaying: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    var elapsedSeconds by remember(baseElapsedSeconds, durationSeconds, fetchedAtElapsedRealtimeMs) {
        mutableIntStateOf(
            computeElapsed(baseElapsedSeconds, durationSeconds, fetchedAtElapsedRealtimeMs),
        )
    }

    LaunchedEffect(baseElapsedSeconds, durationSeconds, fetchedAtElapsedRealtimeMs) {
        if (durationSeconds <= 0) {
            elapsedSeconds = 0
            return@LaunchedEffect
        }
        while (true) {
            elapsedSeconds = computeElapsed(
                baseElapsedSeconds,
                durationSeconds,
                fetchedAtElapsedRealtimeMs,
            )
            if (elapsedSeconds >= durationSeconds) break
            delay(1_000L)
        }
    }

    val progress = if (durationSeconds > 0) {
        (elapsedSeconds.toFloat() / durationSeconds.toFloat()).coerceIn(0f, 1f)
    } else {
        0.5f
    }

    Column(modifier.fillMaxWidth().clearAndSetSemantics {}) {
        LinearWavyProgressIndicator(
            progress = { if (durationSeconds > 0) progress else 1f },
            modifier = Modifier.fillMaxWidth().height(16.dp),
            color = accentColor,
            trackColor = accentColor.copy(alpha = .20f),
            waveSpeed = if (isPlaying) 24.dp else 0.dp,
            wavelength = 32.dp,
            amplitude = { if (isPlaying) 1f else .58f },
            stopSize = if (durationSeconds > 0) 4.dp else 0.dp,
        )
        if (durationSeconds <= 0) return@Column
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = formatTime(elapsedSeconds),
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
            )
            Text(
                text = formatTime(durationSeconds),
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
            )
        }
    }
}

private fun computeElapsed(baseElapsed: Int, duration: Int, fetchedAtMs: Long): Int {
    if (duration <= 0) return 0
    val delta = if (fetchedAtMs > 0L) {
        ((SystemClock.elapsedRealtime() - fetchedAtMs) / 1000L).toInt().coerceAtLeast(0)
    } else {
        0
    }
    return (baseElapsed + delta).coerceIn(0, duration)
}

private fun formatTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%d:%02d".format(Locale.US, mins, secs)
}
