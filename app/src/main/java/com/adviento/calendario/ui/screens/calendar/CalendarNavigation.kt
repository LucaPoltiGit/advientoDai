package com.adviento.calendario.ui.screens.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer
import com.adviento.calendario.ui.components.rememberNotificationPermission
import kotlinx.coroutines.flow.map

@Composable
fun CalendarNavigation(
    container: AppContainer,
    onOpenDay: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTester: (() -> Unit)?,
) {
    val viewModel: CalendarViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                CalendarViewModel(
                    contentRepository = container.contentRepository,
                    progressRepository = container.calendar.progressRepository,
                    doorAccess = container.calendar.doorAccess,
                    appSettingsRepository = container.appSettingsRepository,
                    usingTesterData = container.usingTesterData,
                    sessionEasterEgg = container.easterEggSession.current,
                    uiiaiActivated = container.easterEggRepository.state.map { it.uiiaiActivated },
                    markEasterEggFound = container.markEasterEggFound,
                    activateUiiai = container.activateUiiai,
                    clock = container.clock,
                    sound = container.appSound,
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ready = uiState as? CalendarUiState.Ready
    val permission = rememberNotificationPermission(
        isGranted = container.doorNotifier::canNotify,
        alreadyAsked = ready?.notificationPermissionAsked == true,
        onAsked = viewModel::onNotificationPermissionRequested,
    )
    val showPrompt = ready != null && !permission.granted && ready.notificationsEnabled &&
        !ready.notificationPromptDismissed && container.reminders.seasonHasUpcoming()

    CalendarScreen(
        uiState = uiState,
        showNotificationPrompt = showPrompt,
        actions = CalendarActions(
            onOpenDay = onOpenDay,
            onLockedDoorClick = viewModel::onLockedDoorClick,
            onDoorOpening = viewModel::onDoorOpening,
            onNoticeDismissed = viewModel::onNoticeDismissed,
            onSoundToggled = viewModel::onSoundToggled,
            onOpenSettings = onOpenSettings,
            onOpenTester = onOpenTester,
            onEnableNotifications = permission.request,
            onDismissNotificationPrompt = viewModel::onNotificationPromptDismissed,
            onEasterEggFound = viewModel::onEasterEggFound,
            onUiiaiActivated = viewModel::onUiiaiActivated,
            onEasterEggSound = { effect -> if (ready?.soundEnabled == true) container.soundEffects.play(effect) },
            onPlayClip = container.clipPlayer,
        ),
    )
}
