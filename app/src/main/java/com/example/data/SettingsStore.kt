package com.example.data

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "deep_game_settings")

data class GameSettings(
    val hapticsEnabled: Boolean = true,
    val reducedMotionEnabled: Boolean = false,
    val loserConsequencesEnabled: Boolean = false,
    val darkModeEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true
)

val LocalReducedMotion = compositionLocalOf { false }

@Composable
fun rememberSystemReducedMotion(appReducedMotion: Boolean): Boolean {
    val context = LocalContext.current
    val systemScaleZero = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
    return appReducedMotion || systemScaleZero
}

class SettingsStore(private val context: Context) {
    private val keyHapticsEnabled = booleanPreferencesKey("haptics_enabled")
    private val keyReducedMotion = booleanPreferencesKey("reduced_motion_enabled")
    private val keyLoserConsequences = booleanPreferencesKey("loser_consequences_enabled")
    private val keyDarkMode = booleanPreferencesKey("dark_mode_enabled")
    private val keySoundEnabled = booleanPreferencesKey("sound_enabled")
    private val keyMusicEnabled = booleanPreferencesKey("music_enabled")

    val settingsFlow: Flow<GameSettings> = context.settingsDataStore.data.map { prefs ->
        GameSettings(
            hapticsEnabled = prefs[keyHapticsEnabled] ?: true,
            reducedMotionEnabled = prefs[keyReducedMotion] ?: false,
            loserConsequencesEnabled = prefs[keyLoserConsequences] ?: false,
            darkModeEnabled = prefs[keyDarkMode] ?: true,
            soundEnabled = prefs[keySoundEnabled] ?: true,
            musicEnabled = prefs[keyMusicEnabled] ?: true
        )
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyHapticsEnabled] = enabled
        }
    }

    suspend fun setReducedMotionEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyReducedMotion] = enabled
        }
    }

    suspend fun setLoserConsequencesEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyLoserConsequences] = enabled
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyDarkMode] = enabled
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[keySoundEnabled] = enabled
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyMusicEnabled] = enabled
        }
    }
}
