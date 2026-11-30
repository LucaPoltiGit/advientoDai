package com.adviento.calendario.sound

enum class SoundEffect {
    /** Calendario: solapa de una puerta que se abre, golpecitos en una cerrada, puerta impaciente y sonido prendido. */
    DoorFlap, LockedKnock, Boing, SoundOn,

    /** Detalle del día: primera apertura, código correcto e incorrecto. */
    DoorOpened, CodeRevealed, WrongCode,

    /** Caja de vales: se rompe el papel, la ruleta hace clic, frena con fanfarria y salen los vales. */
    BoxOpened, RouletteTick, RouletteWin, VoucherPop1, VoucherPop2, VoucherPop3,

    /** Pestaña Vales: sello al canjear y besito para los infinitos. */
    Stamp, Kiss,

    /** Easter eggs. */
    Zap, Munch, UiiaiMusic, Hoot, Buzz,

    /** Minijuegos de las pistas: un tono por botón del Simón, acierto, error y pista resuelta. */
    Tone1, Tone2, Tone3, Tone4, Match, Miss, HintSolved,
    ;

    companion object {
        val simonTones = listOf(Tone1, Tone2, Tone3, Tone4)
        val voucherPops = listOf(VoucherPop1, VoucherPop2, VoucherPop3)
    }
}

/** Reproduce efectos cortos; quien llama decide si el sonido está habilitado. */
fun interface SoundEffects {
    fun play(effect: SoundEffect)
}

/** Reproduce un efecto solo si el sonido de la app está prendido. */
fun interface AppSound {
    suspend fun play(effect: SoundEffect)
}
