package com.adviento.calendario.ui.screens.house.components

import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.model.house.Resident

/** El personaje del juego con el que se dibuja (las mismas imágenes). */
val Resident.character: PlatformerCharacter
    get() = when (this) {
        Resident.Dai -> PlatformerCharacter.Dai
        Resident.Pistacho -> PlatformerCharacter.Pistacho
        Resident.Almendra -> PlatformerCharacter.Almendra
    }
