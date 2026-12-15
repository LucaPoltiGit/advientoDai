package com.adviento.calendario.ui.screens.machine

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer
import com.adviento.calendario.core.constants.FORCE_UNLOCK_GAME
import com.adviento.calendario.domain.game16.GameMusic
import com.adviento.calendario.ui.components.LandscapeFullScreen
import com.adviento.calendario.ui.components.game16.GameMusicEffect

/** Máquina de monedas, horizontal como el juego. */
@Composable
fun MachineNavigation(container: AppContainer, onBack: () -> Unit, onOpenHouse: () -> Unit) {
    val viewModel: MachineViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                MachineViewModel(
                    progress = container.gameProgress,
                    unlockedDays = container.calendar.doorAccess.unlockedDays,
                    forceUnlock = FORCE_UNLOCK_GAME,
                    sounds = container.gameSounds,
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tree by container.calendar.treeRepository.state.collectAsStateWithLifecycle(initialValue = null)
    LandscapeFullScreen()
    GameMusicEffect(container.gameSounds, GameMusic.Machine)
    MachineScreen(
        uiState = uiState,
        board = viewModel.board,
        tree = tree,
        actions = MachineActions(
            onBack = onBack,
            onFrame = viewModel::onFrame,
            onDrop = viewModel::onDrop,
            onAgain = viewModel::onAgain,
            onOpenHouse = onOpenHouse,
        ),
    )
}
