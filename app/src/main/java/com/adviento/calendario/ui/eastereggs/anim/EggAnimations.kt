package com.adviento.calendario.ui.eastereggs.anim

/**
 * Catálogo de las animaciones de `assets/eggs/anim/`. Para reemplazar una, se deja el archivo
 * nuevo con el mismo nombre y, si cambia la cantidad o el tamaño de los cuadros, se ajusta acá.
 */
object EggAnimations {
    private const val FOLDER = "eggs/anim"

    val PistachoIdle = SpriteSheet("$FOLDER/pistacho_quieto.png", frames = 12, frameWidth = 48, frameHeight = 48, fps = 8, facesRight = true)
    val PistachoRun = SpriteSheet("$FOLDER/pistacho_corre.png", frames = 6, frameWidth = 48, frameHeight = 48, fps = 12, facesRight = true)
    val AlmendraIdle = SpriteSheet("$FOLDER/almendra_quieta.png", frames = 12, frameWidth = 48, frameHeight = 48, fps = 8, facesRight = true)
    val AlmendraRun = SpriteSheet("$FOLDER/almendra_corre.png", frames = 6, frameWidth = 48, frameHeight = 48, fps = 12, facesRight = true)
    val PigeonPeck = SpriteSheet("$FOLDER/palomita_picotea.png", frames = 4, frameWidth = 48, frameHeight = 32, fps = 6, facesRight = true)
    val PigeonWalk = SpriteSheet("$FOLDER/palomita_camina.png", frames = 24, frameWidth = 32, frameHeight = 32, fps = 14, facesRight = false)

    /** Lottie de Pistacho asomándose (extraído del `.lottie` original, que es un zip). */
    const val PISTACHO_PEEKING_LOTTIE = "$FOLDER/pistacho_asomado.json"

    /** GIF del gatito uiiai con fondo transparente. */
    const val UIIAI_GIF = "$FOLDER/uiiai.gif"

    /** Gato que aplaude: WebP animado con el fondo verde ya quitado (sacado de `gatoMemeAplauso.gif`). */
    const val CLAP_CAT = "$FOLDER/gato_aplauso.webp"
}
