package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggBubble
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CALM_ANGER = 0.45f
private const val BUBBLE_MILLIS = 2_800L

/**
 * Búho verde enojado porque no estás estudiando: golpetea el piso con la pata. Cada toque lo
 * enoja más, ulula y te reta con otra frase.
 */
@Composable
fun OwlEgg(onSound: (SoundEffect) -> Unit, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val lines = stringArrayResource(R.array.egg_owl_lines)
    val anger = remember { Animatable(CALM_ANGER) }
    val shake = remember { Animatable(0f) }
    var line by remember { mutableStateOf<String?>(null) }
    var taps by remember { mutableIntStateOf(0) }
    var job by remember { mutableStateOf<Job?>(null) }
    val idle = rememberInfiniteTransition(label = "buho")
    val tap by idle.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 1_200
                1f at 150
                0f at 300
                1f at 450
                0f at 600
            },
        ),
        label = "pata",
    )
    val blink by idle.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3_600
                0f at 3_300
                1f at 3_400
                0f at 3_500
            },
        ),
        label = "parpadeo",
    )
    Box(modifier.size(width = 260.dp, height = 140.dp)) {
        EggSpriteImage(
            sprite = EggSprite.Owl,
            pose = EggPose(drop = anger.value, wave = if (reduced) 0f else tap, blink = if (reduced) 0f else blink),
            contentDescription = stringResource(R.string.egg_owl_name),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(width = 110.dp, height = 124.dp)
                .graphicsLayer { translationX = shake.value * 5.dp.toPx() }
                .eggClickable(stringResource(R.string.egg_touch)) {
                    onSound(SoundEffect.Hoot)
                    onFound()
                    line = lines[taps % lines.size]
                    taps++
                    job?.cancel()
                    job = scope.launch {
                        launch { anger.animateTo(1f, tween(200)) }
                        if (!reduced) {
                            repeat(6) { i -> shake.animateTo(if (i % 2 == 0) 1f else -1f, tween(45)) }
                            shake.animateTo(0f, tween(45))
                        }
                        delay(BUBBLE_MILLIS)
                        line = null
                        anger.animateTo(CALM_ANGER, tween(700))
                    }
                },
        )
        line?.let {
            EggBubble(
                it,
                Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 8.dp)
                    .widthIn(max = 150.dp),
            )
        }
    }
}
