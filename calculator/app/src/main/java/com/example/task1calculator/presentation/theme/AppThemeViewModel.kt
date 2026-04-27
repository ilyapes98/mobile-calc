package com.example.task1calculator.presentation.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.task1calculator.data.theme.ThemeSettings
import com.example.task1calculator.data.theme.ThemeSettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppThemeViewModel(
    private val repository: ThemeSettingsRepository
) : ViewModel() {

    val settings: StateFlow<ThemeSettings> = repository.observeSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ThemeSettings(isDarkMode = true, accentColorArgb = 0xFF7FD1FF.toInt())
        )

    init {
        viewModelScope.launch {
            repository.refreshFromCloudOrIgnore()
        }
    }

    fun onToggleDarkMode() {
        val current: ThemeSettings = settings.value
        viewModelScope.launch {
            repository.saveSettings(current.copy(isDarkMode = !current.isDarkMode))
        }
    }

    fun onCycleAccentColor() {
        val colors: List<Int> = listOf(
            0xFF7FD1FF.toInt(),
            0xFFFFB4AB.toInt(),
            0xFFB6F2C2.toInt(),
            0xFFE0B7FF.toInt(),
            0xFFFFD67D.toInt()
        )
        val current: ThemeSettings = settings.value
        val nextIndex: Int = ((colors.indexOf(current.accentColorArgb)).takeIf { it >= 0 } ?: 0).let { (it + 1) % colors.size }
        viewModelScope.launch {
            repository.saveSettings(current.copy(accentColorArgb = colors[nextIndex]))
        }
    }
}

