package com.adviento.calendario.ui.theme

import androidx.compose.ui.graphics.Color
import com.adviento.calendario.core.constants.FIRST_TREE_DAY

/** Colores del arbolito y su living; iguales en modo claro y oscuro (el modo noche es propio). */
object TreeColors {
    val pineShadow = Color(0xFF143620)
    val pineDeep = Color(0xFF1E4A2A)
    val pineMid = Color(0xFF2D6A34)
    val pineLeaf = Color(0xFF4A8A38)
    val pineTip = Color(0xFF86B94B)
    val pineFrost = Color(0xFFB2D872)
    val trunk = Color(0xFF6B3F25)
    val trunkLight = Color(0xFF94603A)
    val star = Color(0xFFF2C14E)
    val starLight = Color(0xFFFFEAA8)
    val starEdge = Color(0xFFB98A22)

    val wallTop = Color(0xFFEAF1EC)
    val wallBottom = Color(0xFFD6E3DA)
    val wallStripe = Color(0x0D1E4A3B)
    val floor = Color(0xFFC9A57E)
    val floorEdge = Color(0xFFB08A63)
    val nightTop = Color(0xFF0F1A30)
    val nightBottom = Color(0xFF1B2A48)
    val nightFloor = Color(0xFF0B1222)
    val nightFloorEdge = Color(0xFF16213A)
    /** Lo que se superpone al pino y sus adornos con el modo noche. */
    val nightVeil = Color(0xFF07101F)
    val groundShadow = Color(0x33000000)
    /** Íconos y textos sobre el cuarto a oscuras. */
    val nightInk = Color(0xFFE8EEF8)

    val wire = Color(0xFF1B3423)
    val bulbCap = Color(0xFF8D8A80)
    val bulbOff = Color(0xFF4A4A4E)
    val sparkle = Color(0xFFFFFFFF)

    /** Un color de guirnalda por paquete, del día 8 al 24; el 24 es arcoíris. */
    private val garlands = listOf(
        listOf(Color(0xFFE2B347)), listOf(Color(0xFFD4344A)), listOf(Color(0xFFC9D1D9)),
        listOf(Color(0xFF3FA65A)), listOf(Color(0xFFF28DB2)), listOf(Color(0xFF6EC3EF)),
        listOf(Color(0xFF9B6BD3)), listOf(Color(0xFFC8743A)), listOf(Color(0xFFF4F6F8)),
        listOf(Color(0xFF2FB8AC)), listOf(Color(0xFFF28A2E)), listOf(Color(0xFFC9A8EE)),
        listOf(Color(0xFF96DDB9)), listOf(Color(0xFFE0399A)), listOf(Color(0xFF3456C8)),
        listOf(Color(0xFFE9D3A0)),
        listOf(Color(0xFFE5484D), Color(0xFFF5A524), Color(0xFFF2D94E), Color(0xFF46B36B), Color(0xFF3E86C6), Color(0xFF9B6BD3)),
    )

    /** Un color de luces por paquete, del día 8 al 24; el 24 son luces de colores. */
    private val lights = listOf(
        listOf(Color(0xFFFFE3A3)), listOf(Color(0xFFFF4D5E)), listOf(Color(0xFF4CDB6E)),
        listOf(Color(0xFF4D8DFF)), listOf(Color(0xFFFFD93D)), listOf(Color(0xFFFF7EC3)),
        listOf(Color(0xFFFF9A3C)), listOf(Color(0xFFB07CFF)), listOf(Color(0xFF9FE8FF)),
        listOf(Color(0xFFB8F04A)), listOf(Color(0xFFFF7F6B)), listOf(Color(0xFFEAF4FF)),
        listOf(Color(0xFFF04FD8)), listOf(Color(0xFFFFB627)), listOf(Color(0xFF3DE0C8)),
        listOf(Color(0xFFCDB6FF)),
        listOf(Color(0xFFFF4D5E), Color(0xFF4CDB6E), Color(0xFF4D8DFF), Color(0xFFFFD93D), Color(0xFFFF7EC3)),
    )

    fun garland(colorDay: Int): List<Color> = garlands[(colorDay - FIRST_TREE_DAY).coerceIn(garlands.indices)]

    fun lights(colorDay: Int): List<Color> = lights[(colorDay - FIRST_TREE_DAY).coerceIn(lights.indices)]
}
