package com.adviento.calendario.ui.screens.platformer

import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerSnapshot

sealed interface PlatformerUiState {
    /** Eligiendo personaje; [day] es el nivel elegido (`null` = nivel de prueba). */
    data class Picking(val day: Int?) : PlatformerUiState

    data class Playing(
        val character: PlatformerCharacter,
        val day: Int?,
        val level: PlatformerLevel,
        val snapshot: PlatformerSnapshot,
    ) : PlatformerUiState
}
