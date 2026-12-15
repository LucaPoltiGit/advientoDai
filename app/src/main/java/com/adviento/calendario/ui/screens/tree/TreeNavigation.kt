package com.adviento.calendario.ui.screens.tree

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer

@Composable
fun TreeNavigation(container: AppContainer, onOpenMenu: () -> Unit) {
    val viewModel: TreeViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                TreeViewModel(
                    progressRepository = container.calendar.progressRepository,
                    treeRepository = container.calendar.treeRepository,
                    policy = container.treeUnlockPolicy,
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TreeScreen(
        uiState = uiState,
        actions = TreeActions(
            onOpenMenu = onOpenMenu,
            onToolSelected = viewModel::onToolSelected,
            onOrnamentSelected = viewModel::onOrnamentSelected,
            onGarlandColorSelected = viewModel::onGarlandColorSelected,
            onGarlandWidthSelected = viewModel::onGarlandWidthSelected,
            onLightsColorSelected = viewModel::onLightsColorSelected,
            onPlaceOrnament = viewModel::onPlaceOrnament,
            onMoveOrnament = viewModel::onMoveOrnament,
            onStrokeFinished = viewModel::onStrokeFinished,
            onEraseAt = viewModel::onEraseAt,
            onUndo = viewModel::onUndo,
            onLightsToggled = viewModel::onLightsToggled,
            onNightToggled = viewModel::onNightToggled,
            onNewKitsSeen = viewModel::onNewKitsSeen,
        ),
    )
}
