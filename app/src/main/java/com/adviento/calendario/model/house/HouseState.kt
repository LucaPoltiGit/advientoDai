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
 * entrando); achicarlo no. Los nombres se guardan: no renombrar.
 */
enum class RoomId(val defaultSize: RoomSize, val defaultFloor: FloorStyle, val outdoor: Boolean = false) {
    Bedroom(RoomSize(14, 4), FloorStyle.WoodLight),
    Living(RoomSize(18, 4), FloorStyle.WoodDark),
    Study(RoomSize(14, 4), FloorStyle.WoodLight),
    Bathroom(RoomSize(11, 4), FloorStyle.TileWhite),
    Yard(RoomSize(18, 4), FloorStyle.Grass, outdoor = true),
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

/** Un mueble puesto: su esquina de arriba a la izquierda en la cuadrícula del ambiente. */
@Serializable
data class PlacedFurniture(
    val id: Long,
    val kind: FurnitureKind,
    val room: RoomId,
    val x: Int,
    val y: Int,
    val facing: Facing = Facing.Front,
)

/** La casa decorada. Se guarda en su propio archivo, sin tocar el progreso. */
@Serializable
data class HouseState(
    val placements: List<PlacedFurniture> = emptyList(),
    val floors: Map<RoomId, FloorStyle> = emptyMap(),
    val nextId: Long = 1,
    /** Los ambientes que cambiaron de tamaño. */
    val sizes: Map<RoomId, RoomSize> = emptyMap(),
) {
    fun sizeOf(room: RoomId): RoomSize = sizes[room]?.limited() ?: room.defaultSize

    fun floorOf(room: RoomId): FloorStyle = floors[room] ?: room.defaultFloor
}
