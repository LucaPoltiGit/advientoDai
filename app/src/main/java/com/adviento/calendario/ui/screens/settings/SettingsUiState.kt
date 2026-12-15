package com.adviento.calendario.ui.screens.settings

import com.adviento.calendario.model.AppTheme

sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data object StorageError : SettingsUiState
    data class Ready(
        val notificationsEnabled: Boolean,
        val hour: Int,
        val minute: Int,
        val permissionAsked: Boolean,
        val saveFailed: Boolean,
        /** Colores elegidos; `null` mientras no se elija (se sigue el modo del celular). */
        val theme: AppTheme? = null,
    ) : SettingsUiState
}
