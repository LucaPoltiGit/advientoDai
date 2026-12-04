package com.adviento.calendario.domain.tree

import com.adviento.calendario.core.constants.FIRST_TREE_DAY

/**
 * Un paquete por día, del 8 al 24. Cada paquete es una hoja de 5 bolitas en
 * `assets/tree/ornaments/<paquete>_<1..5>.webp`.
 */
object TreeCatalog {
    private val packs = listOf(
        "navidad", "gatitos", "fruta", "caramelo", "animales", "flores", "estaciones", "comida", "lanas",
        "deporte", "verdura", "cuadriculado", "instrumentos", "mar", "espacio", "cuadros", "navidad2",
    )

    val kits: List<TreeKit> = packs.mapIndexed { index, pack -> TreeKit(FIRST_TREE_DAY + index, pack) }

    fun kit(day: Int): TreeKit? = kits.firstOrNull { it.day == day }

    fun ornamentAsset(ornamentId: String): String = "tree/ornaments/$ornamentId.webp"
}
