package com.adviento.calendario.ui.components.game16

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.adviento.calendario.domain.game16.GameMusic
import com.adviento.calendario.sound.GameSoundPlayer

/**
 * Pone [track] de fondo mientras la pantalla está a la vista: se calla si la app va al fondo y vuelve
 * al regresar. Al salir de la pantalla, se apaga.
 */
@Composable
fun GameMusicEffect(player: GameSoundPlayer, track: GameMusic?) {
    LaunchedEffect(track) { player.playMusic(track) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    player.stopMusic()
                    player.loop(null)
                }
                Lifecycle.Event.ON_START -> player.resumeMusic()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            player.leave()
            player.loop(null)
        }
    }
}
