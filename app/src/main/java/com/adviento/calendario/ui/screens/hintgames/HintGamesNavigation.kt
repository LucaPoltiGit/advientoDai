package com.adviento.calendario.ui.screens.hintgames

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer
import kotlinx.coroutines.launch

@Composable
fun HintGamesNavigation(container: AppContainer, onOpenMenu: () -> Unit) {
    val viewModel: HintGamesViewModel = viewModel(
        factory = viewModelFactory {
            initializer { HintGamesViewModel(container.contentRepository, container.calendar.progressRepository) }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    HintGamesScreen(
        uiState = uiState,
        onOpenMenu = onOpenMenu,
        onSound = { effect -> scope.launch { container.appSound.play(effect) } },
    )
}
