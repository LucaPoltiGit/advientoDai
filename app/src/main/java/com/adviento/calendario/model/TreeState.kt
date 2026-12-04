package com.adviento.calendario.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * El arbolito decorado. Se guarda en su propio archivo (`tree.json`), sin tocar el progreso.
 * Las coordenadas van de 0 a 1 respecto del lienzo del árbol, para que no se muevan entre pantallas.
 */
@Serializable
data class TreeState(
    /** En el orden en que se pusieron: lo último queda arriba. */
    val items: List<TreeItem> = emptyList(),
    val lightsOn: Boolean = true,
    val nightMode: Boolean = false,
    /** Días cuyo paquete ya se mostró con el cartel de "paquete nuevo". */
    val seenKits: Set<Int> = emptySet(),
    val nextId: Long = 1,
)

@Serializable
data class TreePoint(val x: Float, val y: Float)

@Serializable
sealed interface TreeItem {
    val id: Long

    @Serializable
    @SerialName("ornament")
    data class Ornament(override val id: Long, val ornamentId: String, val x: Float, val y: Float) : TreeItem

    /** [colorDay] es el día del paquete que trajo el color. */
    @Serializable
    @SerialName("garland")
    data class Garland(
        override val id: Long,
        val colorDay: Int,
        val width: GarlandWidth,
        val points: List<TreePoint>,
    ) : TreeItem

    @Serializable
    @SerialName("lights")
    data class Lights(override val id: Long, val colorDay: Int, val points: List<TreePoint>) : TreeItem
}

enum class GarlandWidth { Thin, Medium, Thick }
