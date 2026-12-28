package com.bahiaradio.online.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.radioPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bahia_radio_preferences",
)

class UserPreferencesRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private object Keys {
        val COLOR = stringPreferencesKey("accent")
        val FRAME = stringPreferencesKey("cover_shape")
        val COVER = androidx.datastore.preferences.core.intPreferencesKey("cover")
        val THEME = stringPreferencesKey("app_theme")
        val LIQUID_GLASS_ENABLED = booleanPreferencesKey("liquid_glass_enabled")
        val AUTO_PLAY_ON_START = booleanPreferencesKey("auto_play_on_start")
        val LIVE_DJ_ALERTS_ENABLED = booleanPreferencesKey("live_dj_alerts_enabled")
        val STREAM_PREFERENCE = stringPreferencesKey("stream_preference")
        val AUDIO_PROFILE = stringPreferencesKey("audio_profile")
        val HAPTICS = booleanPreferencesKey("haptics")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FAVORITE_SONGS_JSON = stringPreferencesKey("favorite_songs_json")
        val RADIO_ALARM_JSON = stringPreferencesKey("radio_alarm_json")
        val PROGRAM_REMINDERS_JSON = stringPreferencesKey("program_reminders_json")
    }

    val preferencesFlow: Flow<UserPreferences> = context.radioPreferencesDataStore.data.map { prefs ->
        val streamPrefName = prefs[Keys.STREAM_PREFERENCE] ?: StreamPreference.AUTO.name
        val streamPref = runCatching { StreamPreference.valueOf(streamPrefName) }
            .getOrDefault(StreamPreference.AUTO)

        val audioProfileName = prefs[Keys.AUDIO_PROFILE] ?: AudioProfile.NORMAL.name
        val audioProfile = runCatching { AudioProfile.valueOf(audioProfileName) }
            .getOrDefault(AudioProfile.NORMAL)

        UserPreferences(
            style = RadioStyle(
                color = RadioColor.entries.firstOrNull { it.name == prefs[Keys.COLOR] } ?: RadioColor.AUTO,
                shape = CoverShape.entries.firstOrNull { it.name == prefs[Keys.FRAME] } ?: CoverShape.SLEEVE,
                cover = restoredCover(prefs[Keys.COVER] ?: context.getSharedPreferences("art", 0).getInt("cover", 0)),
            ),
            theme = AppTheme.entries.firstOrNull { it.name == prefs[Keys.THEME] } ?: AppTheme.SYSTEM,
            playerEffectsEnabled = prefs[Keys.LIQUID_GLASS_ENABLED] ?: true,
            autoPlayOnStart = prefs[Keys.AUTO_PLAY_ON_START] ?: false,
            liveDjAlertsEnabled = prefs[Keys.LIVE_DJ_ALERTS_ENABLED] ?: true,
            streamPreference = streamPref,
            audioProfile = audioProfile,
            haptics = prefs[Keys.HAPTICS] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        )
    }

    val favoritesFlow: Flow<List<FavoriteSong>> = context.radioPreferencesDataStore.data.map { prefs ->
        val raw = prefs[Keys.FAVORITE_SONGS_JSON].orEmpty()
        if (raw.isBlank()) {
            emptyList()
        } else {
            runCatching { json.decodeFromString<List<FavoriteSong>>(raw) }
                .getOrDefault(emptyList())
        }
    }

    val radioAlarmFlow: Flow<RadioAlarmConfig> = context.radioPreferencesDataStore.data.map { prefs ->
        val raw = prefs[Keys.RADIO_ALARM_JSON].orEmpty()
        if (raw.isBlank()) {
            RadioAlarmConfig()
        } else {
            runCatching { json.decodeFromString<RadioAlarmConfig>(raw) }
                .getOrDefault(RadioAlarmConfig())
        }
    }

    val programRemindersFlow: Flow<List<ProgramReminder>> = context.radioPreferencesDataStore.data.map { prefs ->
        val raw = prefs[Keys.PROGRAM_REMINDERS_JSON].orEmpty()
        if (raw.isBlank()) {
            emptyList()
        } else {
            runCatching { json.decodeFromString<List<ProgramReminder>>(raw) }
                .getOrDefault(emptyList())
        }
    }

    suspend fun setStyle(style: RadioStyle) {
        context.radioPreferencesDataStore.edit {
            it[Keys.COLOR] = style.color.name
            it[Keys.FRAME] = style.shape.name
            it[Keys.COVER] = style.cover
        }
    }

    suspend fun setHaptics(enabled: Boolean) {
        context.radioPreferencesDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setTheme(theme: AppTheme) {
        context.radioPreferencesDataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setPlayerEffectsEnabled(enabled: Boolean) {
        context.radioPreferencesDataStore.edit { prefs ->
            prefs[Keys.LIQUID_GLASS_ENABLED] = enabled
        }
    }

    suspend fun setAutoPlayOnStart(enabled: Boolean) {
        context.radioPreferencesDataStore.edit { prefs ->
            prefs[Keys.AUTO_PLAY_ON_START] = enabled
        }
    }

    suspend fun setLiveDjAlertsEnabled(enabled: Boolean) {
        context.radioPreferencesDataStore.edit { prefs ->
            prefs[Keys.LIVE_DJ_ALERTS_ENABLED] = enabled
        }
    }

    suspend fun setStreamPreference(preference: StreamPreference) {
        context.radioPreferencesDataStore.edit { prefs ->
            prefs[Keys.STREAM_PREFERENCE] = preference.name
        }
    }

    suspend fun setAudioProfile(profile: AudioProfile) {
        context.radioPreferencesDataStore.edit { prefs ->
            prefs[Keys.AUDIO_PROFILE] = profile.name
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.radioPreferencesDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun saveRadioAlarm(config: RadioAlarmConfig) {
        context.radioPreferencesDataStore.edit { prefs ->
            prefs[Keys.RADIO_ALARM_JSON] = json.encodeToString(config)
        }
    }

    suspend fun saveProgramReminders(reminders: List<ProgramReminder>) {
        context.radioPreferencesDataStore.edit { prefs ->
            prefs[Keys.PROGRAM_REMINDERS_JSON] = json.encodeToString(reminders)
        }
    }

    suspend fun toggleFavorite(title: String, artist: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank() || cleanTitle.equals(StationConfig.STATION_NAME, ignoreCase = true)) return
        val cleanArtist = artist.trim().ifBlank { StationConfig.STATION_NAME }
        val key = FavoriteSong.keyFor(cleanTitle, cleanArtist)

        context.radioPreferencesDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_SONGS_JSON]
                ?.takeIf { it.isNotBlank() }
                ?.let { runCatching { json.decodeFromString<List<FavoriteSong>>(it) }.getOrNull() }
                .orEmpty()

            val updated = if (current.any { it.key == key }) {
                current.filterNot { it.key == key }
            } else {
                listOf(
                    FavoriteSong(
                        key = key,
                        title = cleanTitle,
                        artist = cleanArtist,
                        savedAtMs = System.currentTimeMillis(),
                    ),
                ) + current.take(99)
            }

            prefs[Keys.FAVORITE_SONGS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun removeFavorite(key: String) {
        context.radioPreferencesDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_SONGS_JSON]
                ?.takeIf { it.isNotBlank() }
                ?.let { runCatching { json.decodeFromString<List<FavoriteSong>>(it) }.getOrNull() }
                .orEmpty()
            val updated = current.filterNot { it.key == key }
            prefs[Keys.FAVORITE_SONGS_JSON] = json.encodeToString(updated)
        }
    }
}
