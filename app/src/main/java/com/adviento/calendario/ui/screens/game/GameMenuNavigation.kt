package com.adviento.calendario.ui.screens.game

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

/** Menú del juego del 16, horizontal como el juego. [onOpenMachine] `null` esconde la máquina. */
@Composable
fun GameMenuNavigation(
    container: AppContainer,
    onBack: () -> Unit,
    onPlay: (Int) -> Unit,
    onOpenHouse: () -> Unit,
    onOpenMachine: (() -> Unit)? = null,
) {
    val viewModel: GameMenuViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                GameMenuViewModel(
                    progress = container.gameProgress,
                    unlockedDays = container.calendar.doorAccess.unlockedDays,
                    forceUnlock = FORCE_UNLOCK_GAME,
                    sounds = container.gameSounds,
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LandscapeFullScreen()
    GameMusicEffect(container.gameSounds, GameMusic.Menu)
    GameMenuScreen(
        uiState = uiState,
        actions = GameMenuActions(
            onBack = onBack,
            onPlay = { viewModel.onTap(); onPlay(it) },
            onOpenHouse = { viewModel.onTap(); onOpenHouse() },
            onOpenMachine = onOpenMachine?.let { open -> { viewModel.onTap(); open() } },
        ),
    )
}
