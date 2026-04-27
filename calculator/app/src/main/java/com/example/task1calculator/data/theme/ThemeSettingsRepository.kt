package com.example.task1calculator.data.theme

import kotlinx.coroutines.flow.Flow

interface ThemeSettingsRepository {
    fun observeSettings(): Flow<ThemeSettings>
    suspend fun saveSettings(settings: ThemeSettings)
    suspend fun refreshFromCloudOrIgnore()
}

