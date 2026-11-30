package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.launch

/** Momentos de `cafecito.mp3` (medidos en Ableton) en que cambia quién baila. */
private const val SMILE_AT_MILLIS = 4_450L
private const val HUG_AT_MILLIS = 9_850L
private const val BEAT_MILLIS = 500f

/**
 * Un cafecito. Al tocarlo suena `cafecito.mp3`: baila el café, a los 4,45 s lo reemplaza una
 * sonrisa bailando y a los 9,85 s un abrazo, hasta que termina el audio.
 */
@Composable
fun CoffeeEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    var elapsed by remember { mutableStateOf<Long?>(null) }
    val idle by rememberInfiniteTransition(label = "cafe").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "vapor",
    )
    val time = elapsed
    val emoji = when {
        time == null || time < SMILE_AT_MILLIS -> R.string.emoji_coffee
        time < HUG_AT_MILLIS -> R.string.emoji_smile
        else -> R.string.emoji_hug
    }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(emoji) {
        if (time == null) return@LaunchedEffect
        pop.snapTo(0.3f)
        pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }
    Box(modifier.size(140.dp), contentAlignment = Alignment.Center) {
        Text(
            stringResource(emoji),
            fontSize = 64.sp,
            modifier = Modifier
                .graphicsLayer {
                    val t = time
                    if (t == null || reduced) {
                        rotationZ = if (reduced) 0f else idle * 3f
                    } else {
                        rotationZ = 14f * sin(PI.toFloat() * t / BEAT_MILLIS)
                        translationY = -abs(sin(PI.toFloat() * t / BEAT_MILLIS)) * 14.dp.toPx()
                    }
                    scaleX = pop.value
                    scaleY = pop.value
                }
                .eggClickable(stringResource(R.string.egg_touch)) {
                    if (elapsed != null) return@eggClickable
                    elapsed = 0L
                    onFound()
                    scope.launch {
                        clips.playTimed(EggClip.Cafecito) { elapsed = it }
                        elapsed = null
                    }
                },
        )
    }
}
