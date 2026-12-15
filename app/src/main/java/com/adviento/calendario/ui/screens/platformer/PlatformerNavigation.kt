package com.adviento.calendario.ui.screens.platformer

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer
import com.adviento.calendario.domain.game16.GameMusic
import com.adviento.calendario.domain.platformer.PlatformerScene
import com.adviento.calendario.ui.components.LandscapeFullScreen
import com.adviento.calendario.ui.components.game16.GameMusicEffect

/** Juego del 16: pantalla horizontal y sin barras del sistema mientras está abierto. [day] `null` = elegir nivel (Tester). */
@Composable
fun PlatformerNavigation(container: AppContainer, day: Int?, onBack: () -> Unit, onOpenMachine: () -> Unit) {
    val viewModel: PlatformerViewModel = viewModel(
        factory = viewModelFactory { initializer { PlatformerViewModel(container.gameSounds, container.gameProgress, day) } },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LandscapeFullScreen()
    val music = when (val state = uiState) {
        is PlatformerUiState.Picking -> GameMusic.Menu
        is PlatformerUiState.Playing -> when (state.level.scene) {
            PlatformerScene.Yard -> GameMusic.Yard
            PlatformerScene.Warehouse -> GameMusic.Warehouse
            PlatformerScene.Rooftops -> GameMusic.Rooftops
        }
    }
    GameMusicEffect(container.gameSounds, music)
    BackHandler(enabled = uiState is PlatformerUiState.Playing) { viewModel.onChangeCharacter() }
    PlatformerScreen(
        uiState = uiState,
        actions = PlatformerActions(
            onPick = viewModel::onCharacterPicked,
            onSelectLevel = viewModel::onLevelSelected,
            onFrame = viewModel::onFrame,
            onLeft = viewModel::onLeft,
            onRight = viewModel::onRight,
            onJump = viewModel::onJump,
            onAttack = viewModel::onAttack,
            onRestart = viewModel::onRestart,
            onChangeCharacter = viewModel::onChangeCharacter,
            onExit = onBack,
            onOpenMachine = onOpenMachine,
        ),
    )
}
