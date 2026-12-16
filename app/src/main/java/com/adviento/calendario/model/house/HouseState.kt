package com.adviento.calendario.model.house

import kotlinx.serialization.Serializable

/** Cuánto mide un ambiente, en celdas: [columns] de ancho por [rows] de fondo. */
@Serializable
data class RoomSize(val columns: Int, val rows: Int) {
    /** El mismo tamaño, dentro de lo permitido. */
    fun limited() = RoomSize(columns.coerceIn(MIN_COLUMNS, MAX_COLUMNS), rows.coerceIn(MIN_ROWS, MAX_ROWS))

    companion object {
        const val MIN_COLUMNS = 8
        const val MAX_COLUMNS = 22
        const val MIN_ROWS = 3
        const val MAX_ROWS = 6
    }
}

/**
 * Los ambientes de la casa, con el tamaño y el piso con los que arrancan (los dos se pueden cambiar). Son
 * más anchos que la pantalla: se recorren de costado. Agrandar [defaultSize] es seguro (lo guardado sigue
 * entrando); achicarlo no. El patrón de su pared, si está, es `house/walls/<key>.webp`. Los nombres se
 * guardan: no renombrar.
 */
enum class RoomId(val key: String, val defaultSize: RoomSize, val defaultFloor: FloorStyle, val outdoor: Boolean = false) {
    Bedroom("bedroom", RoomSize(14, 4), FloorStyle.WoodLight),
    Living("living", RoomSize(18, 4), FloorStyle.WoodDark),
    Study("study", RoomSize(14, 4), FloorStyle.WoodLight),
    Bathroom("bathroom", RoomSize(11, 4), FloorStyle.TileWhite),
    Yard("yard", RoomSize(18, 4), FloorStyle.Grass, outdoor = true),
}

/**
 * Pisos que se pueden elegir en cada ambiente. [key] es el nombre de su textura
 * (`house/floors/<key>.webp`); mientras no esté, la app lo dibuja. Los nombres se guardan: no renombrar.
 */
enum class FloorStyle(val key: String) {
    WoodLight("wood_light"),
    WoodDark("wood_dark"),
    TileWhite("tile_white"),
    TileChecker("tile_checker"),
    CarpetPink("carpet_pink"),
    Stone("stone"),
    Grass("grass"),
}

/**
 * Un mueble puesto: su esquina de arriba a la izquierda en la cuadrícula del ambiente. En la pared, [y] es la
 * fila de abajo, contada desde el piso. Si está apoyado en otro ([on] es su id), va en el lugar [spot] de
 * ese y [x] e [y] no cuentan.
 */
@Serializable
data class PlacedFurniture(
    val id: Long,
    val kind: FurnitureKind,
    val room: RoomId,
    val x: Int,
    val y: Int,
    val facing: Facing = Facing.Front,
    val on: Long? = null,
    val spot: Int = 0,
)

/** La casa decorada. Se guarda en su propio archivo, sin tocar el progreso. */
@Serializable
data class HouseState(
    val placements: List<PlacedFurniture> = emptyList(),
    val floors: Map<RoomId, FloorStyle> = emptyMap(),
    val nextId: Long = 1,
    /** Los ambientes que cambiaron de tamaño. */
    val sizes: Map<RoomId, RoomSize> = emptyMap(),
    /** Si ya se pusieron los muebles viejos con los que empieza la casa. */
    val furnished: Boolean = false,
) {
    fun sizeOf(room: RoomId): RoomSize = sizes[room]?.limited() ?: room.defaultSize

    fun floorOf(room: RoomId): FloorStyle = floors[room] ?: room.defaultFloor
}
