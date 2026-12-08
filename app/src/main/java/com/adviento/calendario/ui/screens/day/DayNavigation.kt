package com.adviento.calendario.ui.screens.day

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer

@Composable
fun DayNavigation(container: AppContainer, day: Int, onBack: () -> Unit, onOpenTree: () -> Unit) {
    val viewModel: DayViewModel = viewModel(
        key = "day-$day",
        factory = viewModelFactory {
            initializer {
                val session = container.calendar
                DayViewModel(
                    day = day,
                    contentRepository = container.contentRepository,
                    progressRepository = session.progressRepository,
                    appSettingsRepository = container.appSettingsRepository,
                    openDoor = session.openDoor,
                    validateCode = session.validateCode,
                    drawVouchers = session.drawVouchers,
                    solveHint = session.solveHint,
                    soundEffects = container.soundEffects,
                    dayVideos = container.dayVideos,
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DayScreen(
        uiState = uiState,
        actions = DayActions(
            onBack = onBack,
            onCodeChanged = viewModel::onCodeChanged,
            onCodeSubmitted = viewModel::onCodeSubmitted,
            onVoucherBoxOpened = viewModel::onVoucherBoxOpened,
            onCelebrationFinished = viewModel::onCelebrationFinished,
            onHintSolved = viewModel::onHintSolved,
            onGameSound = viewModel::onGameSound,
            onPlayVideo = viewModel::onPlayVideo,
            onReloadVideo = viewModel::onReloadVideo,
            onVideoClosed = viewModel::onVideoClosed,
            onOpenTree = onOpenTree,
        ),
    )
}
