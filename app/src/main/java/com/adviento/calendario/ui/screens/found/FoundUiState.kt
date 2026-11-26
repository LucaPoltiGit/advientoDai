package com.adviento.calendario.ui.screens.found

import com.adviento.calendario.model.EasterEggId

sealed interface FoundUiState {
    data object Loading : FoundUiState
    data object StorageError : FoundUiState
    data class Ready(val items: List<FoundItem>) : FoundUiState {
        val foundCount: Int get() = items.count { it.found }
    }
}

data class FoundItem(val id: EasterEggId, val found: Boolean)
