package com.adviento.calendario.ui.eastereggs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.ClipSession
import com.adviento.calendario.sound.EggClip
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** Audios en curso de un easter egg: se cortan solos si el personaje sale de la pantalla. */
class EggClipHolder(private val player: ClipPlayer) {
    private val sessions = mutableListOf<ClipSession>()

    suspend fun play(clip: EggClip): ClipSession = player.start(clip).also { sessions += it }

    /** Reproduce [clip] e informa cuadro a cuadro los milisegundos transcurridos, hasta que termina. */
    suspend fun playTimed(clip: EggClip, onElapsed: (Long) -> Unit) = coroutineScope {
        val session = play(clip)
        val ticker = launch {
            val start = withFrameMillis { it }
            while (true) withFrameMillis { onElapsed(it - start) }
        }
        session.awaitEnd()
        ticker.cancel()
    }

    fun stopAll() {
        sessions.forEach { it.stop() }
        sessions.clear()
    }
}

@Composable
fun rememberEggClips(player: ClipPlayer): EggClipHolder {
    val holder = remember(player) { EggClipHolder(player) }
    DisposableEffect(holder) { onDispose { holder.stopAll() } }
    return holder
}
