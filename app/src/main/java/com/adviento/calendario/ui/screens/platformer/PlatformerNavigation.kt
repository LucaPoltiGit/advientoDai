package com.adviento.calendario.ui.screens.platformer

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adviento.calendario.ui.components.LandscapeFullScreen

/** Juego del 16: pantalla horizontal y sin barras del sistema mientras está abierto. */
@Composable
fun PlatformerNavigation(onBack: () -> Unit) {
    val viewModel: PlatformerViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LandscapeFullScreen()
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
        ),
    )
}
