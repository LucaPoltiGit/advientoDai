package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlinx.coroutines.launch

/** Pistacho se asoma desde el borde derecho, respira y parpadea; al tocarlo sale corriendo. */
@Composable
fun BlackCatEgg(onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val run = remember { Animatable(0f) }
    var gone by rememberSaveable { mutableStateOf(false) }
    if (gone) return

    val idle = rememberInfiniteTransition(label = "pistacho")
    val breath by idle.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "respira",
    )
    val blink by idle.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3600
                0f at 3200
                1f at 3350
                0f at 3500
            },
        ),
        label = "parpadeo",
    )
    val running = run.value > 0f
    EggSpriteImage(
        sprite = EggSprite.PistachoPeeking,
        pose = EggPose(blink = if (reduced || running) 0f else blink),
        contentDescription = stringResource(R.string.egg_black_cat_name),
        modifier = modifier
            .size(100.dp)
            .graphicsLayer {
                translationX = size.width * (0.28f + run.value * 1.4f)
                translationY = if (reduced || running) 0f else -breath * 3.dp.toPx()
            }
            .eggClickable(stringResource(R.string.egg_touch)) {
                if (!running) {
                    scope.launch {
                        run.animateTo(1f, tween(if (reduced) 1 else 420, easing = FastOutLinearInEasing))
                        gone = true
                        onFound()
                    }
                }
            },
    )
}
