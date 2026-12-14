package com.adviento.calendario.ui.screens.platformer

import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerSnapshot

sealed interface PlatformerUiState {
    /**
     * Eligiendo personaje; [day] es el nivel elegido (`null` = nivel de prueba). [chooseLevel]: se puede
     * cambiar de nivel (solo desde el Tester; desde el menú el nivel viene elegido).
     */
    data class Picking(val day: Int?, val chooseLevel: Boolean = true) : PlatformerUiState

    data class Playing(
        val character: PlatformerCharacter,
        val day: Int?,
        val level: PlatformerLevel,
        val snapshot: PlatformerSnapshot,
    ) : PlatformerUiState
}
