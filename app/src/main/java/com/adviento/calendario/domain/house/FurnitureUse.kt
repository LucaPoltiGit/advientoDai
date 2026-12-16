package com.adviento.calendario.domain.house

import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.FurnitureSource
import com.adviento.calendario.model.house.Resident

/**
 * Quién usa cada mueble: es a quien se ve en su animación. Las cosas de los gatos no las usa Dai; los muebles
 * viejos y los adornos no los usa nadie.
 */
object FurnitureUse {
    fun usersOf(kind: FurnitureKind): List<Resident> = when {
        kind.source != FurnitureSource.Machine -> emptyList()
        else -> machineUsers(kind)
    }

    private fun machineUsers(kind: FurnitureKind): List<Resident> = when (kind) {
        FurnitureKind.CatBed, FurnitureKind.CatBowls, FurnitureKind.CatTower -> listOf(Resident.Pistacho, Resident.Almendra)
        FurnitureKind.ChristmasTree -> emptyList()
        else -> listOf(Resident.Dai)
    }
}
