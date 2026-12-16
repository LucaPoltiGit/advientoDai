package com.adviento.calendario.sound

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Audios de los easter eggs en `assets/audios/`. Sin archivo (o en silencio) se usa [fallbackMillis].
 * [startMillis] saltea el comienzo del archivo (para que el primer golpe caiga con la animación).
 */
enum class EggClip(val file: String, val fallbackMillis: Long, val startMillis: Int = 0) {
    MalaPersona("mala_persona.mp3", 3_000),
    Melancolico("melancolico.mp3", 6_000),
    Uiiai("uiiai.mp3", 20_000),
    NoRey("no_rey.mp3", 11_000),
    Faaa("faaaa.mp3", 2_500),
    FaaaHigh("faaaa_agudo.mp3", 2_500),
    Applause("gato_aplauso.mp3", 6_630, startMillis = 170),
    Cafecito("cafecito.mp3", 13_800),
    Perfecto("pefeto.mp3", 16_300),
    CassieBubbles("cassie_burbujas.mp3", 5_510),
    CassieMunch("cassie_comiendo.mp3", 5_510),
    Pelotuda("pelotuda.mp3", 16_820),
    LeChupa("le_chupa.mp3", 1_410),
    Oscar("oscar.mp3", 12_120),
    Pedrope("pedrope.mp3", 26_800),
    Mono("mono.mp3", 10_740),
    Sorbo("sorbo.mp3", 680),
    Onini("onionioni.mp3", 26_800),
    Pato123("123pato.mp3", 24_970),

    /** El golpe del juego del 16. */
    Golpe("juego16/golpe.ogg", 300),
    CuandoAlguien("cuando_alguien.mp3", 14_110),
    JuanCarlos("juan_carlos.mp3", 13_700),
    Calabaza("calabaza.ogg", 14_210),
    Coco("coco.ogg", 13_770),
    TuSabes("tu_sabes.mp3", 2_500),
    ALosCaballos("a_los_caballos.mp3", 2_500),
    TuSabesss("tu_sabesss.mp3", 2_500),
    PerryUnOrnitorrinco("perry_un_ornitorrinco.mp3", 1_650),
    PerrySombrero("perry_sombrero.mp3", 450),
    PerryPerry("perry_perry.mp3", 1_650),
    PerryElOrnitorrinco("perry_el_ornitorrinco.mp3", 1_650),
}

/** Un audio en curso. */
interface ClipSession {
    val durationMillis: Long

    /** Vuelve cuando el audio termina o se corta con [stop]. */
    suspend fun awaitEnd()

    fun stop()
}

fun interface ClipPlayer {
    suspend fun start(clip: EggClip): ClipSession
}

/** Reemplazo mudo: dura lo mismo que el audio para que la animación no cambie. */
class SilentClipSession(override val durationMillis: Long) : ClipSession {
    private val stopped = CompletableDeferred<Unit>()

    /** Vuelve al cumplirse la duración o antes, si se corta con [stop]. */
    override suspend fun awaitEnd() {
        withTimeoutOrNull(durationMillis) { stopped.await() }
    }

    override fun stop() {
        stopped.complete(Unit)
    }
}
