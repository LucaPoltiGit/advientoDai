package com.adviento.calendario.ui.screens.found

import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.EasterEggId

sealed interface FoundUiState {
    data object Loading : FoundUiState
    data object StorageError : FoundUiState
    data class Ready(val items: List<FoundItem>, val games: List<ReplayGame> = emptyList()) : FoundUiState {
        val foundCount: Int get() = items.count { it.found }
    }
}

data class FoundItem(val id: EasterEggId, val found: Boolean)

/** Ahorcado o puzzle de una puerta ya abierta, para volver a jugarlo. [revealed]: el dibujo ya salió. */
data class ReplayGame(val day: Int, val hint: DayHint, val revealed: Boolean)
