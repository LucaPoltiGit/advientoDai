package com.adviento.calendario.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer
import com.adviento.calendario.ui.components.rememberNotificationPermission

@Composable
fun SettingsNavigation(container: AppContainer, onBack: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(
        factory = viewModelFactory { initializer { SettingsViewModel(container.appSettingsRepository) } },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val permission = rememberNotificationPermission(
        isGranted = container.doorNotifier::canNotify,
        alreadyAsked = (uiState as? SettingsUiState.Ready)?.permissionAsked == true,
        onAsked = viewModel::onNotificationPermissionRequested,
    )
    SettingsScreen(
        uiState = uiState,
        permissionGranted = permission.granted,
        actions = SettingsActions(
            onBack = onBack,
            onThemeSelected = viewModel::onThemeSelected,
            onNotificationsEnabledChanged = viewModel::onNotificationsEnabledChanged,
            onReminderTimeChanged = viewModel::onReminderTimeChanged,
            onRequestPermission = permission.request,
        ),
    )
}
