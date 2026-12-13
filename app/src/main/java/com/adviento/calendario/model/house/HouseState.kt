package com.adviento.calendario.model.house

import kotlinx.serialization.Serializable

/**
 * Los ambientes de la casa, con su cuadrícula de piso ([columns] de ancho por [rows] de fondo) y el
 * piso con el que arrancan. Son más anchos que la pantalla: se recorren de costado. Agrandar es seguro
 * (lo guardado sigue entrando); achicar no. Los nombres se guardan: no renombrar.
 */
enum class RoomId(val columns: Int, val rows: Int, val defaultFloor: FloorStyle, val outdoor: Boolean = false) {
    Bedroom(11, 4, FloorStyle.WoodLight),
    Living(14, 4, FloorStyle.WoodDark),
    Study(11, 4, FloorStyle.WoodLight),
    Bathroom(8, 3, FloorStyle.TileWhite),
    Yard(14, 4, FloorStyle.Grass, outdoor = true),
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
) {
    fun floorOf(room: RoomId): FloorStyle = floors[room] ?: room.defaultFloor
}
