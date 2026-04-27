package com.example.task1calculator.data.theme

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class ThemeSettingsRepositoryImpl(
    private val appContext: Context
) : ThemeSettingsRepository {
    private val firebaseSync: FirebaseThemeSettingsSync = FirebaseThemeSettingsSync(appContext)

    override fun observeSettings(): Flow<ThemeSettings> {
        return appContext.dataStore.data.map { preferences: Preferences ->
            val isDarkMode: Boolean = preferences[KEY_DARK_MODE] ?: true
            val accentColor: Int = preferences[KEY_ACCENT_COLOR] ?: DEFAULT_ACCENT_DARK
            ThemeSettings(isDarkMode = isDarkMode, accentColorArgb = accentColor)
        }
    }

    override suspend fun saveSettings(settings: ThemeSettings) {
        appContext.dataStore.edit { preferences: MutablePreferences ->
            preferences[KEY_DARK_MODE] = settings.isDarkMode
            preferences[KEY_ACCENT_COLOR] = settings.accentColorArgb
        }
        runCatching { firebaseSync.push(settings) }
    }

    override suspend fun refreshFromCloudOrIgnore() {
        val fromCloud: ThemeSettings = firebaseSync.fetchOrNull() ?: return
        saveSettings(fromCloud)
    }

    private companion object {
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        private val KEY_ACCENT_COLOR = intPreferencesKey("accent_color_argb")
        private const val DEFAULT_ACCENT_DARK: Int = 0xFF7FD1FF.toInt()
    }
}

