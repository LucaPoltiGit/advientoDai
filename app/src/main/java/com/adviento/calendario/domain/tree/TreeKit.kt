package com.adviento.calendario.domain.tree

/**
 * Lo que trae la puerta [day]: las 5 bolitas de un paquete, un color de guirnalda y uno de luces.
 * Los colores se identifican por el mismo [day].
 */
data class TreeKit(val day: Int, val pack: String) {
    val ornaments: List<String> = (1..ORNAMENTS_PER_KIT).map { "${pack}_$it" }

    companion object {
        const val ORNAMENTS_PER_KIT = 5
    }
}
