package com.adviento.calendario.ui.screens.found

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer

@Composable
fun FoundNavigation(container: AppContainer) {
    val viewModel: FoundViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                FoundViewModel(container.easterEggRepository, container.contentRepository, container.calendar.progressRepository)
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    FoundScreen(
        uiState = uiState,
        playClip = container.clipPlayer,
        onSound = { effect -> scope.launch { container.appSound.play(effect) } },
    )
}
