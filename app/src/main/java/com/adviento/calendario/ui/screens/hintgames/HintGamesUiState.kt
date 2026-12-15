package com.adviento.calendario.ui.screens.hintgames

import com.adviento.calendario.model.DayHint

sealed interface HintGamesUiState {
    data object Loading : HintGamesUiState
    data object StorageError : HintGamesUiState
    data class ContentError(val reason: String) : HintGamesUiState
    data class Ready(val games: List<ReplayGame>) : HintGamesUiState
}

/** Ahorcado o puzzle de una puerta ya abierta, para volver a jugarlo. [revealed]: el dibujo ya salió. */
data class ReplayGame(val day: Int, val hint: DayHint, val revealed: Boolean)
