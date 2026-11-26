package com.adviento.calendario.ui.screens.settings

sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data object StorageError : SettingsUiState
    data class Ready(
        val notificationsEnabled: Boolean,
        val hour: Int,
        val minute: Int,
        val permissionAsked: Boolean,
        val saveFailed: Boolean,
    ) : SettingsUiState
}
