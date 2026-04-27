package com.example.task1calculator

import android.content.Context
import com.example.task1calculator.auth.PasscodeRepository
import com.example.task1calculator.auth.SecurePasscodeRepository
import com.example.task1calculator.data.history.HistoryRepository
import com.example.task1calculator.data.history.SharedPreferencesHistoryRepository
import com.example.task1calculator.data.theme.ThemeSettingsRepository
import com.example.task1calculator.data.theme.ThemeSettingsRepositoryImpl

class AppContainer(appContext: Context) {
    val historyRepository: HistoryRepository = SharedPreferencesHistoryRepository(appContext)
    val themeSettingsRepository: ThemeSettingsRepository = ThemeSettingsRepositoryImpl(appContext)
    val passcodeRepository: PasscodeRepository = SecurePasscodeRepository(appContext)
}

