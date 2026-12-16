package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.EggGif
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.random.Random
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val DUCK_HEIGHT = 132.dp
private val DUCK_WIDTH = DUCK_HEIGHT * (211f / 220f)
private val DANCE_HEIGHT = 150.dp
private val DANCE_WIDTH = DANCE_HEIGHT * (197f / 240f)
private const val FRAME_STAND = 0

/**
 * 123 pato: un pato de gorrita come semillas. Al tocarlo baila (el video, sin la pantalla verde) lo que dura
 * `123pato.mp3` y después vuelve a comer.
 */
@Composable
fun CapDuckEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    var frame by remember { mutableIntStateOf(FRAME_STAND) }
    var dancing by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(CompletableDeferred<Unit>()) }

    LaunchedEffect(dancing, reduced) {
        frame = FRAME_STAND
        if (dancing || reduced) return@LaunchedEffect
        while (true) {
            delay(Random.nextLong(700, 1_800))
            // Baja, picotea un par de veces, sube y mastica.
            playFrames(listOf(1, 2, 3, 2, 5, 3, 4), 190) { frame = it }
            playFrames(listOf(6, 4, 6, 7, 8), 240) { frame = it }
            frame = FRAME_STAND
        }
    }

    Box(
        modifier
            .size(width = DUCK_WIDTH, height = DANCE_HEIGHT)
            .eggClickable(stringResource(R.string.egg_capduck_name)) {
                if (dancing) return@eggClickable
                onFound()
                shown = CompletableDeferred()
                dancing = true
                scope.launch {
                    shown.await()
                    clips.play(EggClip.Pato123).awaitEnd()
                    dancing = false
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (dancing) {
            EggGif(
                asset = EggAnimations.CAP_DUCK_DANCE,
                playing = true,
                contentDescription = stringResource(R.string.egg_duck_dancing),
                modifier = Modifier.size(width = DANCE_WIDTH, height = DANCE_HEIGHT),
                onShown = { shown.complete(Unit) },
            )
        } else {
            SpriteFrame(
                sheet = EggAnimations.CapDuck,
                frame = frame,
                contentDescription = stringResource(R.string.egg_capduck_name),
                modifier = Modifier.size(width = DUCK_WIDTH, height = DUCK_HEIGHT),
            )
        }
    }
}
