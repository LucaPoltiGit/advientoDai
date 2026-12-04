package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val HEIGHT = 104.dp
private val WIDTH = HEIGHT * (232f / 220f)
private const val FRAME_MILLIS = 190L

/**
 * Unos auriculares rosas. Al tocarlos suena `pelotuda.mp3` y vibran y saltan con notitas (cuadros 1
 * y 2 de `auris.webp`) hasta que termina el audio.
 */
@Composable
fun HeadphonesEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    var frame by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    val bounce = remember { Animatable(0f) }
    val label = stringResource(R.string.egg_headphones_name)
    Box(
        modifier
            .size(width = WIDTH, height = HEIGHT)
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 1f)
                translationY = -bounce.value * 10.dp.toPx()
                scaleX = 1f + bounce.value * 0.04f
                scaleY = 1f - bounce.value * 0.03f
            }
            .eggClickable(label) {
                if (playing) return@eggClickable
                playing = true
                onFound()
                scope.launch {
                    coroutineScope {
                        val session = clips.play(EggClip.Pelotuda)
                        val dance = launch {
                            var step = 0
                            while (true) {
                                frame = 1 + step % 2
                                if (!reduced) launch { bounce.animateTo(if (frame == 2) 1f else 0f, tween(FRAME_MILLIS.toInt())) }
                                delay(FRAME_MILLIS)
                                step++
                            }
                        }
                        session.awaitEnd()
                        dance.cancel()
                    }
                    frame = 0
                    bounce.animateTo(0f, tween(150))
                    playing = false
                }
            },
    ) {
        SpriteFrame(EggAnimations.Headphones, frame, Modifier.matchParentSize(), contentDescription = label)
    }
}
