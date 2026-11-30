package com.adviento.calendario.ui.eastereggs.anim

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize

/**
 * Tira horizontal de cuadros del mismo tamaño dentro de `assets/`.
 * [facesRight] indica hacia dónde mira el personaje en el archivo original.
 * [smooth]: ilustraciones que se escalan suavizadas; si es `false`, pixel art nítido.
 */
data class SpriteSheet(
    val asset: String,
    val frames: Int,
    val frameWidth: Int,
    val frameHeight: Int,
    val fps: Int,
    val facesRight: Boolean,
    val smooth: Boolean = false,
) {
    /** Tamaño de un cuadro si cada píxel del archivo mide [pixel]: así dos tiras distintas coinciden. */
    fun size(pixel: Dp) = DpSize(pixel * frameWidth, pixel * frameHeight)
}
