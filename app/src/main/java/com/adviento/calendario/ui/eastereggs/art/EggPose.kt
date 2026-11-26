package com.adviento.calendario.ui.eastereggs.art

/**
 * Parámetros de dibujo de un personaje, todos entre 0 y 1. Cada dibujo usa los que le sirven:
 * [step] patas, [wave] cola o antenas, [blink] ojos, [mouth] boca, [drop] cabeza gacha,
 * [fill] plato lleno, [glow] luz de Alexa, [spin] giro de la luz.
 */
data class EggPose(
    val step: Float = 0f,
    val wave: Float = 0.5f,
    val blink: Float = 0f,
    val mouth: Float = 0f,
    val drop: Float = 0f,
    val fill: Float = 0f,
    val glow: Float = 0f,
    val spin: Float = 0f,
)
