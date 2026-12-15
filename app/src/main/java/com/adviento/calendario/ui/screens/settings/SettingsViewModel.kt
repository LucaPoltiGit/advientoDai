package com.adviento.calendario.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.AppSettingsRepository
import com.adviento.calendario.model.AppSettings
import com.adviento.calendario.model.AppTheme
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsRepository: AppSettingsRepository) : ViewModel() {

    private val saveFailed = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(settingsRepository.settings, saveFailed) { settings, failed ->
        val time = settings.reminderTime
        SettingsUiState.Ready(
            notificationsEnabled = settings.notificationsEnabled,
            hour = time.hour,
            minute = time.minute,
            permissionAsked = settings.notificationPermissionAsked,
            saveFailed = failed,
            theme = settings.theme,
        ) as SettingsUiState
    }.catch { error ->
        if (error is IOException) emit(SettingsUiState.StorageError) else throw error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState.Loading)

    fun onNotificationsEnabledChanged(enabled: Boolean) = update { it.copy(notificationsEnabled = enabled) }

    fun onReminderTimeChanged(hour: Int, minute: Int) = update { it.copy(reminderMinuteOfDay = hour * 60 + minute) }

    fun onThemeSelected(theme: AppTheme) = update { it.copy(theme = theme) }

    fun onNotificationPermissionRequested() = update { it.copy(notificationPermissionAsked = true) }

    private fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            try {
                saveFailed.value = false
                settingsRepository.update(transform)
            } catch (_: IOException) {
                saveFailed.value = true
            }
        }
    }
}
