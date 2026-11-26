package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val PIGEON_SIZE = 72.dp
private val CAT_WIDTH = 120.dp
private val CAT_HEIGHT = 92.dp
private val PIGEON_X = 20.dp

/** Una palomita picotea migas; al tocarla entra Almendra, la alcanza y se la lleva. */
@Composable
fun PigeonEgg(onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val chase = remember { Animatable(0f) }
    var taken by remember { mutableStateOf(false) }
    var gone by rememberSaveable { mutableStateOf(false) }
    if (gone) return

    val peck by rememberInfiniteTransition(label = "palomita").animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2200
                0f at 0
                1f at 180
                0f at 360
                1f at 540
                0f at 720
            },
        ),
        label = "picotea",
    )
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth().height(CAT_HEIGHT + 20.dp)) {
        val width = constraints.maxWidth.toFloat()
        val pigeonX = with(density) { PIGEON_X.toPx() }
        val catWidth = with(density) { CAT_WIDTH.toPx() }
        val reach = pigeonX - catWidth * 0.45f
        val p = chase.value
        val catX = if (p <= 1f) -catWidth + (reach + catWidth) * p else reach + (width - reach) * (p - 1f)
        val carried = p > 1f
        val pigeonOffset = if (carried) catX + catWidth * 0.72f else pigeonX

        EggSpriteImage(
            sprite = EggSprite.Pigeon,
            pose = EggPose(drop = if (reduced || taken) 0f else peck),
            contentDescription = stringResource(R.string.egg_pigeon_name),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset { IntOffset(pigeonOffset.roundToInt(), if (carried) -with(density) { 34.dp.roundToPx() } else 0) }
                .size(PIGEON_SIZE)
                .graphicsLayer {
                    scaleX = if (carried) 0.8f else 1f
                    scaleY = scaleX
                }
                .eggClickable(stringResource(R.string.egg_touch)) {
                    if (!taken) {
                        taken = true
                        scope.launch {
                            chase.animateTo(1f, tween(if (reduced) 1 else 560, easing = LinearEasing))
                            chase.animateTo(2f, tween(if (reduced) 1 else 1000, easing = LinearEasing))
                            gone = true
                            onFound()
                        }
                    }
                },
        )
        if (taken) {
            EggSpriteImage(
                sprite = EggSprite.Almendra,
                pose = EggPose(step = (p * 5f) % 1f, wave = 0.5f + 0.5f * kotlin.math.sin(p * 12f)),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset { IntOffset(catX.roundToInt(), 0) }
                    .size(width = CAT_WIDTH, height = CAT_HEIGHT),
            )
        }
    }
}
