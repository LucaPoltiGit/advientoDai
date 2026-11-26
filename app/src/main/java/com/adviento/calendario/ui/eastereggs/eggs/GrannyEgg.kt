package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.ClipSession
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlinx.coroutines.launch

/**
 * Una abuelita con bastón, tambaleándose apenas. Al tocarla se caen el bastón y ella, y suena
 * `mala_persona.mp3` una sola vez. Después queda en el piso: no se repite.
 */
@Composable
fun GrannyEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val fall = remember { Animatable(0f) }
    var started by remember { mutableStateOf(false) }
    val session = remember { arrayOfNulls<ClipSession>(1) }
    DisposableEffect(Unit) { onDispose { session[0]?.stop() } }

    val idle = rememberInfiniteTransition(label = "abuela")
    val sway by idle.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tambalea",
    )
    val blink by idle.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 4000
                0f at 3600
                1f at 3750
                0f at 3900
            },
        ),
        label = "parpadeo",
    )
    val f = fall.value
    Box(modifier.size(width = 180.dp, height = 150.dp)) {
        EggSpriteImage(
            sprite = EggSprite.Cane,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = 34.dp)
                .size(width = 30.dp, height = 80.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    rotationZ = if (started) 80f * f else if (reduced) 0f else sway * 2f
                    translationX = 18.dp.toPx() * f
                },
        )
        EggSpriteImage(
            sprite = EggSprite.Granny,
            pose = EggPose(blink = if (started && f > 0.6f) 1f else if (reduced) 0f else blink, mouth = if (started) 1f else 0f),
            contentDescription = stringResource(R.string.egg_granny_name),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(width = 96.dp, height = 140.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.25f, 1f)
                    rotationZ = if (started) -82f * f else if (reduced) 0f else sway * 1.5f
                }
                .eggClickable(stringResource(R.string.egg_touch)) {
                    if (started) return@eggClickable
                    started = true
                    scope.launch {
                        launch { fall.animateTo(1f, tween(if (reduced) 1 else 650, easing = FastOutSlowInEasing)) }
                        val clip = playClip.start(EggClip.MalaPersona)
                        session[0] = clip
                        clip.awaitEnd()
                        onFound()
                    }
                },
        )
    }
}
