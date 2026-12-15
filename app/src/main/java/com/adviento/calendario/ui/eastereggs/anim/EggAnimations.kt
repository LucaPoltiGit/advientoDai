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

    /** Auriculares (ASMR): quietos, vibrando y saltando con notas. */
    val Headphones = SpriteSheet("$FOLDER/auris.webp", frames = 3, frameWidth = 232, frameHeight = 220, fps = 5, facesRight = true, smooth = true)

    /** Oscar, la oveja, caminando: 8 cuadros. Las tres tiras tienen la misma caja, así no se corre al cambiar. */
    val SheepWalk = SpriteSheet("$FOLDER/oscar_camina.webp", frames = 8, frameWidth = 240, frameHeight = 220, fps = 8, facesRight = true, smooth = true)

    /** Oscar comiendo: 0 parado, 1 se agacha, 2 arranca pasto, 3 sube, 4 a 6 mastica, 7 parado. */
    val SheepGraze = SpriteSheet("$FOLDER/oscar_come.webp", frames = 8, frameWidth = 240, frameHeight = 220, fps = 3, facesRight = true, smooth = true)

    /** Oscar contento: 0 parado, 1 toma envión, 2 a 5 salta, 6 y 7 cae parado. */
    val SheepHappy = SpriteSheet("$FOLDER/oscar_contento.webp", frames = 8, frameWidth = 240, frameHeight = 220, fps = 9, facesRight = true, smooth = true)

    /** Carpincho: 0 descansando, 1 ojos cerrados (pestañeo), 2 a 4 tomando mate. */
    val Capybara = SpriteSheet("$FOLDER/carpincho.webp", frames = 5, frameWidth = 304, frameHeight = 200, fps = 3, facesRight = true, smooth = true)

    /** Señor de galera tomando té (cortado abajo): 0 taza abajo, 1 a 3 toma, 4 y 5 baja la taza. */
    val Gentleman = SpriteSheet("$FOLDER/senor.webp", frames = 6, frameWidth = 174, frameHeight = 240, fps = 4, facesRight = true, smooth = true)

    /** El mono saltando loco: 8 cuadros. */
    val Monkey = SpriteSheet("$FOLDER/mono.webp", frames = 8, frameWidth = 204, frameHeight = 220, fps = 13, facesRight = true, smooth = true)

    /** Onini, el pato: 0 parado, 1 a 3 picotea, 4 sube, 5 y 6 parado, 7 y 8 mastica. Alineado por las patas. */
    val Duck = SpriteSheet("$FOLDER/pato.webp", frames = 9, frameWidth = 197, frameHeight = 200, fps = 6, facesRight = true, smooth = true)

    /** Onini bailando (WebP animado sacado de `pato.gif`, sin el fondo blanco y con sombra suave). */
    const val DUCK_DANCE = "$FOLDER/pato_baile.webp"

    /** Pedro, el mapache: 0 a 2 camina y 3 y 4 sentado. */
    val Raccoon = SpriteSheet("$FOLDER/pedro.webp", frames = 5, frameWidth = 220, frameHeight = 220, fps = 6, facesRight = true, smooth = true)

    /** Girasol: 0 a 2 bailando y 3 a 5 marchitándose. */
    val Sunflower = SpriteSheet("$FOLDER/girasol.webp", frames = 6, frameWidth = 171, frameHeight = 260, fps = 4, facesRight = true, smooth = true)

    /** Regadera: quieta, goteando y regando (el pico a la izquierda). */
    val WateringCan = SpriteSheet("$FOLDER/regadera.webp", frames = 3, frameWidth = 225, frameHeight = 200, fps = 4, facesRight = true, smooth = true)

    /** Gato blanco bailando (GIF con fondo transparente). */
    const val DANCING_CAT_GIF = "$FOLDER/gato_baile.gif"

    /** Pedro bailando dentro de un círculo (WebP animado sacado de `pedro_baile.gif`, sin el fondo negro). */
    const val RACCOON_DANCE = "$FOLDER/pedro_baile.webp"

    /** Lottie de Pistacho asomándose (extraído del `.lottie` original, que es un zip). */
    const val PISTACHO_PEEKING_LOTTIE = "$FOLDER/pistacho_asomado.json"

    /** GIF del gatito uiiai con fondo transparente. */
    const val UIIAI_GIF = "$FOLDER/uiiai.gif"

    /** Gato que aplaude: WebP animado con el fondo verde ya quitado (sacado de `gatoMemeAplauso.gif`). */
    const val CLAP_CAT = "$FOLDER/gato_aplauso.webp"
}
