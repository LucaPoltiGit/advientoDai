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

    /** Cassie: ilustraciones de frente, 5 cuadros de 210×224 con los pies abajo y la cabeza al centro. */
    val CassieWalk = SpriteSheet("$FOLDER/cassie_camina.webp", frames = 5, frameWidth = 210, frameHeight = 224, fps = 7, facesRight = true, smooth = true)
    val CassieEat = SpriteSheet("$FOLDER/cassie_come.webp", frames = 5, frameWidth = 210, frameHeight = 224, fps = 5, facesRight = true, smooth = true)
    val CassieWash = SpriteSheet("$FOLDER/cassie_lava.webp", frames = 5, frameWidth = 210, frameHeight = 224, fps = 6, facesRight = true, smooth = true)

    /** Burbuja: chica, grande y explotando. */
    val CassieBubble = SpriteSheet("$FOLDER/cassie_burbujas.webp", frames = 3, frameWidth = 192, frameHeight = 192, fps = 1, facesRight = true, smooth = true)

    /** Mosca: alas arriba y alas abajo. */
    val CassieFly = SpriteSheet("$FOLDER/cassie_mosca.webp", frames = 2, frameWidth = 96, frameHeight = 96, fps = 18, facesRight = true, smooth = true)

    /** Lottie de Pistacho asomándose (extraído del `.lottie` original, que es un zip). */
    const val PISTACHO_PEEKING_LOTTIE = "$FOLDER/pistacho_asomado.json"

    /** GIF del gatito uiiai con fondo transparente. */
    const val UIIAI_GIF = "$FOLDER/uiiai.gif"

    /** Gato que aplaude: WebP animado con el fondo verde ya quitado (sacado de `gatoMemeAplauso.gif`). */
    const val CLAP_CAT = "$FOLDER/gato_aplauso.webp"
}
