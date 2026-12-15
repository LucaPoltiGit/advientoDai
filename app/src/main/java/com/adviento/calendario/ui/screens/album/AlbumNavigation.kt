package com.adviento.calendario.ui.screens.album

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer

@Composable
fun AlbumNavigation(container: AppContainer, onOpenMenu: () -> Unit, onOpenDrawing: (Int) -> Unit) {
    val viewModel: AlbumViewModel = viewModel(
        factory = viewModelFactory {
            initializer { AlbumViewModel(container.contentRepository, container.calendar.progressRepository) }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AlbumScreen(uiState, onOpenMenu, onOpenDrawing)
}
