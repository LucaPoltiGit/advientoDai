package com.adviento.calendario.ui.screens.house

import com.adviento.calendario.model.house.FurnitureKind
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer
import com.adviento.calendario.domain.game16.GameMusic
import com.adviento.calendario.domain.game16.GameRules
import com.adviento.calendario.ui.components.LandscapeFullScreen
import com.adviento.calendario.ui.components.game16.GameMusicEffect
import com.adviento.calendario.ui.components.game16.rememberFurnitureAnimations

/** La casa del juego del 16: horizontal y sin barras, como el juego. */
@Composable
fun HouseNavigation(container: AppContainer, allFurniture: Boolean, onBack: () -> Unit) {
    val viewModel: HouseViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                HouseViewModel(
                    repository = container.houseRepository,
                    owned = if (allFurniture) flowOf(FurnitureKind.entries.associateWith { it.copies }) else container.gameProgress.progress.map(GameRules::ownedFurniture),
                    sounds = container.gameSounds,
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val residents by viewModel.residents.collectAsStateWithLifecycle()
    val tree by container.calendar.treeRepository.state.collectAsStateWithLifecycle(initialValue = null)
    val animations = rememberFurnitureAnimations()
    LaunchedEffect(animations) { viewModel.onAnimationsReady(animations.kinds) }
    LandscapeFullScreen()
    BackHandler(enabled = uiState.using != null, onBack = viewModel::onUseClosed)
    GameMusicEffect(container.gameSounds, GameMusic.House)
    HouseScreen(
        uiState = uiState,
        residents = residents,
        animations = animations,
        tree = tree,
        actions = HouseActions(
            onBack = onBack,
            onRoomSelected = viewModel::onRoomSelected,
            onPanelSelected = viewModel::onPanelSelected,
            onAddFurniture = viewModel::onAddFurniture,
            onSelect = viewModel::onSelect,
            onUseClosed = viewModel::onUseClosed,
            onMove = viewModel::onMove,
            onPutOn = viewModel::onPutOn,
            onRotate = viewModel::onRotate,
            onStore = viewModel::onStore,
            onStoreAll = viewModel::onStoreAll,
            onFloorSelected = viewModel::onFloorSelected,
            onResize = viewModel::onResize,
            onNoticeShown = viewModel::onNoticeShown,
            onFrame = viewModel::onFrame,
            onResidentTap = viewModel::onResidentTap,
            onResidentWalk = viewModel::onResidentWalk,
            onResidentUse = viewModel::onResidentUse,
        ),
    )
}
