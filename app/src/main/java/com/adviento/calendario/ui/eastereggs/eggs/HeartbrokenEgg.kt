package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val BOY_HEIGHT = 150.dp
private val BOY_WIDTH = BOY_HEIGHT * (157f / 230f)

/** Dónde empieza cada parte en la tira (8 cuadros cada una): pestañeando, el golpe, llorando y cantando. */
private const val BLINK = 0
private const val HIT = 8
private const val CRY = 16
private const val SING = 24

private enum class HeartbrokenStage { Calm, Hit, Singing, Crying }

/**
 * Cuando alguien me amaba: un chico pestañea contento. Al tocarlo suena un golpe, se larga a llorar y después
 * canta lo que dura `cuando_alguien.mp3`. Cuando termina queda llorando; si se lo toca, vuelve a cantar.
 */
@Composable
fun HeartbrokenEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    var stage by remember { mutableStateOf(HeartbrokenStage.Calm) }
    var frame by remember { mutableIntStateOf(BLINK) }

    LaunchedEffect(stage, reduced) {
        when (stage) {
            HeartbrokenStage.Calm -> {
                frame = BLINK
                while (!reduced) {
                    delay(Random.nextLong(1_200, 3_000))
                    playFrames(BLINK + 1..BLINK + 7, 90) { frame = it }
                    frame = BLINK
                }
            }
            HeartbrokenStage.Singing -> {
                frame = SING + 2
                while (!reduced) playFrames(listOf(1, 2, 3, 2, 1, 2, 4, 5), 330) { frame = SING + it }
            }
            HeartbrokenStage.Crying -> {
                frame = CRY + 3
                while (!reduced) playFrames(listOf(2, 3, 2, 3, 4, 4, 3, 5, 6, 7), 380) { frame = CRY + it }
            }
            // Los cuadros del golpe los pasa el toque, junto con el sonido.
            HeartbrokenStage.Hit -> Unit
        }
    }

    SpriteFrame(
        sheet = EggAnimations.Heartbroken,
        frame = frame,
        contentDescription = stringResource(R.string.egg_heartbroken_boy),
        modifier = modifier
            .size(width = BOY_WIDTH, height = BOY_HEIGHT)
            .eggClickable(stringResource(R.string.egg_heartbroken_name)) {
                val first = stage == HeartbrokenStage.Calm
                if (!first && stage != HeartbrokenStage.Crying) return@eggClickable
                onFound()
                stage = if (first) HeartbrokenStage.Hit else HeartbrokenStage.Singing
                scope.launch {
                    if (first) {
                        launch { clips.play(EggClip.Golpe) }
                        if (reduced) {
                            frame = CRY + 3
                            delay(2_000)
                        } else {
                            playFrames(HIT + 1..HIT + 7, 170) { frame = it }
                            playFrames(CRY + 1..CRY + 7, 340) { frame = it }
                        }
                        stage = HeartbrokenStage.Singing
                    }
                    clips.play(EggClip.CuandoAlguien).awaitEnd()
                    stage = HeartbrokenStage.Crying
                }
            },
    )
}
