package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.launch

private const val SQUISH_MILLIS = 450f

/** Una hamburguesa. Al tocarla suena `pefeto.mp3` y se aplasta y estira al ritmo hasta que termina. */
@Composable
fun BurgerEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    var elapsed by remember { mutableStateOf<Long?>(null) }
    val idle by rememberInfiniteTransition(label = "hamburguesa").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "respira",
    )
    Box(modifier.size(130.dp), contentAlignment = Alignment.BottomCenter) {
        Text(
            stringResource(R.string.emoji_burger),
            fontSize = 64.sp,
            modifier = Modifier
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    val t = elapsed
                    val squish = when {
                        reduced -> 0f
                        t == null -> idle * 0.03f
                        else -> 0.14f * sin(2 * PI.toFloat() * t / SQUISH_MILLIS)
                    }
                    scaleX = 1f + squish
                    scaleY = 1f - squish
                    rotationZ = if (t == null || reduced) 0f else 7f * sin(PI.toFloat() * t / SQUISH_MILLIS)
                }
                .eggClickable(stringResource(R.string.egg_touch)) {
                    if (elapsed != null) return@eggClickable
                    elapsed = 0L
                    onFound()
                    scope.launch {
                        clips.playTimed(EggClip.Perfecto) { elapsed = it }
                        elapsed = null
                    }
                },
        )
    }
}
