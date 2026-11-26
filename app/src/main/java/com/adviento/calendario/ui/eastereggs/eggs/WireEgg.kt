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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.theme.EggPalette
import kotlinx.coroutines.launch

/** Un cablecito pelado que chisporrotea. Al tocarlo: destello, chispas y "tuxi". */
@Composable
fun WireEgg(onZap: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val burst = remember { Animatable(0f) }
    val idle = rememberInfiniteTransition(label = "cable")
    val sway by idle.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "vaivén",
    )
    val flicker by idle.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2600
                0f at 2200
                0.6f at 2280
                0f at 2360
                0.4f at 2440
                0f at 2520
            },
        ),
        label = "chispa",
    )
    Box(modifier.size(width = 170.dp, height = 110.dp)) {
        EggSpriteImage(
            sprite = EggSprite.Wire,
            pose = EggPose(
                glow = when {
                    burst.value > 0f -> 1f - burst.value * 0.5f
                    reduced -> 0f
                    else -> flicker
                },
                spin = burst.value,
            ),
            contentDescription = stringResource(R.string.egg_wire_name),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(width = 150.dp, height = 75.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0.7f)
                    rotationZ = if (reduced) 0f else sway * 3f
                }
                .eggClickable(stringResource(R.string.egg_touch)) {
                    onZap()
                    scope.launch {
                        burst.snapTo(0.01f)
                        burst.animateTo(1f, tween(if (reduced) 400 else 900))
                        burst.snapTo(0f)
                    }
                },
        )
        if (burst.value > 0f) {
            Text(
                text = stringResource(R.string.egg_wire_word),
                style = MaterialTheme.typography.headlineMedium,
                color = EggPalette.copper,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .graphicsLayer {
                        val t = burst.value
                        val pop = if (t < 0.2f) t / 0.2f else 1f
                        scaleX = 0.6f + 0.4f * pop
                        scaleY = scaleX
                        alpha = if (t > 0.7f) (1f - t) / 0.3f else 1f
                        translationY = -t * 18.dp.toPx()
                    },
            )
        }
    }
}
