package com.adviento.calendario.sound

import kotlinx.coroutines.delay

/** Audios de los easter eggs en `assets/audios/`. Sin archivo (o en silencio) se usa [fallbackMillis]. */
enum class EggClip(val file: String, val fallbackMillis: Long) {
    MalaPersona("mala_persona.mp3", 3_000),
    Melancolico("melancolico.mp3", 6_000),
    Uiiai("uiiai.mp3", 20_000),
    NoRey("no_rey.mp3", 11_000),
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
    private var stopped = false

    override suspend fun awaitEnd() {
        if (!stopped) delay(durationMillis)
    }

    override fun stop() {
        stopped = true
    }
}
