package com.adviento.calendario.ui.screens.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer

@Composable
fun CalendarNavigation(
    container: AppContainer,
    onOpenDay: (Int) -> Unit,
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
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarScreen(
        uiState = uiState,
        actions = CalendarActions(
            onOpenDay = onOpenDay,
            onLockedDoorClick = viewModel::onLockedDoorClick,
            onNoticeDismissed = viewModel::onNoticeDismissed,
            onSoundToggled = viewModel::onSoundToggled,
            onOpenTester = onOpenTester,
        ),
    )
}
