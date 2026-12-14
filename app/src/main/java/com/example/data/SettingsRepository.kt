package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CheckFrequency
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hahoSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "haho_store_settings"
)

@Immutable
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val checkFrequency: CheckFrequency = CheckFrequency.EVERY_12H,
    val wifiOnly: Boolean = true,
    val demoModeOverride: Boolean? = null,
    val lastCheckedEpochMs: Long? = null
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CHECK_FREQUENCY = stringPreferencesKey("check_frequency")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only")
        val DEMO_MODE_OVERRIDE = booleanPreferencesKey("demo_mode_override")
        val LAST_CHECKED_EPOCH_MS = longPreferencesKey("last_checked_epoch_ms")
    }

    val settingsFlow: Flow<UserSettings> = context.hahoSettingsDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { name ->
            ThemeMode.entries.firstOrNull { it.name == name }
        } ?: ThemeMode.LIGHT

        val frequency = prefs[Keys.CHECK_FREQUENCY]?.let { name ->
            CheckFrequency.entries.firstOrNull { it.name == name }
        } ?: CheckFrequency.EVERY_12H

        UserSettings(
            themeMode = theme,
            checkFrequency = frequency,
            wifiOnly = prefs[Keys.WIFI_ONLY] ?: true,
            demoModeOverride = prefs[Keys.DEMO_MODE_OVERRIDE],
            lastCheckedEpochMs = prefs[Keys.LAST_CHECKED_EPOCH_MS]
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.hahoSettingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCheckFrequency(frequency: CheckFrequency) {
        context.hahoSettingsDataStore.edit { it[Keys.CHECK_FREQUENCY] = frequency.name }
    }

    suspend fun setWifiOnly(enabled: Boolean) {
        context.hahoSettingsDataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.hahoSettingsDataStore.edit { it[Keys.DEMO_MODE_OVERRIDE] = enabled }
    }

    suspend fun setLastChecked(epochMs: Long) {
        context.hahoSettingsDataStore.edit { it[Keys.LAST_CHECKED_EPOCH_MS] = epochMs }
    }
}
