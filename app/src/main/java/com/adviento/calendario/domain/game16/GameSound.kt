package com.adviento.calendario.domain.game16

/**
 * Sonidos del juego del 16 (juego, casa, máquina de monedas y menú). Cada uno se busca en
 * `assets/audios/juego16/<file>` (mp3, ogg o wav con ese nombre sin extensión); si no está, suena un
 * reemplazo sintetizado parecido o nada. Si hay también `<file>_2` y `<file>_3`, cada vez suena uno al azar.
 * Los prepara `scripts/preparar_sonidos_juego16.py`.
 */
enum class GameSound(val file: String) {
    // Juego
    Jump("salto"),
    Land("caida"),
    Swing("golpe_aire"),
    Hit("golpe"),
    FragileBreak("caja_rota"),
    PushStart("empujar"),
    ButtonPress("boton"),
    DoorOpen("puerta_abre"),
    DoorClose("puerta_cierra"),
    EnemyStunned("pelusa_aturdida"),
    EnemyGone("pelusa_chau"),
    Hurt("auch"),
    LostAllHearts("sin_corazones"),
    Coin("moneda"),
    Checkpoint("farol"),
    LevelWon("nivel_ganado"),
    EnemyStep("pelusa_camina"),
    StepsYard("pasos_patio"),
    StepsWarehouse("pasos_deposito"),
    StepsRooftops("pasos_techos"),

    // Casa
    FurniturePlace("mueble_poner"),
    FurnitureRotate("mueble_girar"),
    FurnitureStore("mueble_guardar"),
    ResidentSelect("elegir"),
    CantReach("no_llego"),
    Meow("miau"),
    Purr("ronroneo"),
    UseGeneric("usar"),
    UseFridge("heladera"),
    UseToilet("inodoro"),
    UseShower("ducha"),
    UseWasher("lavarropas"),
    UseWater("agua"),
    UseTv("tele"),
    UseSleep("dormir"),
    UseEat("comer"),
    UseSplash("pileta"),
    UseMate("mate"),

    // Máquina de monedas
    CoinInsert("maquina_moneda"),
    Peg("maquina_clavito"),
    SlotHit("maquina_premio"),
    FurnitureWon("mueble_nuevo"),

    // Menú
    MenuTap("menu_tocar"),
    LevelUnlocked("nivel_nuevo"),
}

/** Música de fondo en bucle (`assets/audios/juego16/<file>`). Sin archivo, no suena nada. */
enum class GameMusic(val file: String) {
    Menu("musica_menu"),
    Yard("musica_patio"),
    Warehouse("musica_deposito"),
    Rooftops("musica_techos"),
    House("musica_casa"),
    Machine("musica_maquina"),
}

/** Quien hace sonar los efectos del juego (respeta el silencio de la app). */
fun interface GameSounds {
    fun play(sound: GameSound)

    /** Repite [sound] hasta que se pida otro o `null` (pasos, la ducha): hay uno solo a la vez. */
    fun loop(sound: GameSound?) = Unit

    companion object {
        val Silent = GameSounds {}
    }
}
