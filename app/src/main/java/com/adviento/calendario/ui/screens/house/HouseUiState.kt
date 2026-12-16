package com.adviento.calendario.ui.screens.house

import androidx.annotation.StringRes
import com.adviento.calendario.domain.house.BoxItem
import com.adviento.calendario.domain.house.HouseRules
import com.adviento.calendario.domain.house.ResidentSnapshot
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.model.house.PlacedFurniture
import com.adviento.calendario.model.house.Resident
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.model.house.RoomSize

enum class HousePanel { Furniture, Room }

/** [resident] usando [kind]: lo que muestra la ventanita. */
data class FurnitureInUse(val kind: FurnitureKind, val resident: Resident)

/** Los habitantes del ambiente que se ve y cuál está elegido. */
data class ResidentsUiState(
    val residents: List<ResidentSnapshot> = emptyList(),
    val selected: Resident? = null,
)

data class HouseUiState(
    val loading: Boolean = true,
    val house: HouseState = HouseState(),
    val room: RoomId = RoomId.Bedroom,
    /** Muebles ganados que no están puestos en ningún ambiente. */
    val box: List<BoxItem> = emptyList(),
    /** Si ya se ganó algún mueble (si no, la caja invita a jugar en vez de decir que están todos puestos). */
    val hasFurniture: Boolean = true,
    val selectedId: Long? = null,
    val panel: HousePanel = HousePanel.Furniture,
    @StringRes val notice: Int? = null,
    /** Quién está usando qué, si la ventanita está abierta. */
    val using: FurnitureInUse? = null,
) {
    val roomSize: RoomSize get() = house.sizeOf(room)

    val floor: FloorStyle get() = house.floorOf(room)

    /** Los muebles de este ambiente, en el orden en que se dibujan. */
    val placements: List<PlacedFurniture> get() = HouseRules.drawOrder(house.placements.filter { it.room == room })

    val selected: PlacedFurniture? get() = house.placements.find { it.id == selectedId && it.room == room }

    /** Para pintar de verde o rojo el lugar mientras se arrastra un mueble. */
    fun fits(item: PlacedFurniture, x: Int, y: Int): Boolean =
        HouseRules.fits(house, item.room, item.kind, x, y, item.facing, ignoreId = item.id)
}
