package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import com.adviento.calendario.ui.theme.EggPalette
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private val ROMA_SIZE = 118.dp
private val HAY_SIZE = 44.dp
private const val BALES = 3

/**
 * Roma, la cabrita, con farditos al lado. Se le dan tocándolos o arrastrándolos hasta ella:
 * salta contenta y le salen corazones. Al terminar los farditos queda encontrada.
 */
@Composable
fun RomaEgg(onEat: () -> Unit, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val remaining = remember { mutableStateListOf(*Array(BALES) { it }) }
    val happy = remember { Animatable(0f) }
    var fedAll by remember { mutableStateOf(false) }
    val chew by rememberInfiniteTransition(label = "roma").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "mastica",
    )
    val density = LocalDensity.current

    BoxWithConstraints(modifier.fillMaxWidth().height(ROMA_SIZE + 24.dp)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val romaSize = with(density) { ROMA_SIZE.toPx() }
        val haySize = with(density) { HAY_SIZE.toPx() }
        val mouth = Offset(width - romaSize * 0.92f, height - romaSize * 0.7f)

        fun feed(bale: Int, from: Animatable<Offset, *>, scope: CoroutineScope) {
            scope.launch {
                from.animateTo(mouth, tween(if (reduced) 1 else 320))
                remaining.remove(bale)
                onEat()
                happy.snapTo(0f)
                happy.animateTo(1f, tween(if (reduced) 1 else 700))
                if (remaining.isEmpty() && !fedAll) {
                    fedAll = true
                    onFound()
                }
            }
        }

        EggSpriteImage(
            sprite = EggSprite.Roma,
            pose = EggPose(mouth = if (reduced) 0f else chew * happy.value.let { if (it in 0.01f..0.99f) 1f else 0.3f }),
            contentDescription = stringResource(R.string.egg_roma_name),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(ROMA_SIZE)
                .graphicsLayer {
                    val h = happy.value
                    translationY = if (h in 0.01f..0.99f) -kotlin.math.sin(h * Math.PI * 2).toFloat().coerceAtLeast(0f) * 14.dp.toPx() else 0f
                },
        )
        if (happy.value in 0.01f..0.99f) {
            Text(
                text = stringResource(R.string.egg_heart),
                color = EggPalette.heart,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset { IntOffset(-(romaSize * 0.55f).roundToInt(), -(romaSize + happy.value * 30f * density.density).roundToInt()) }
                    .graphicsLayer { alpha = 1f - happy.value },
            )
        }

        remaining.toList().forEach { bale ->
            val home = Offset(width - romaSize - haySize * (bale + 1) * 1.15f - 8f * density.density, height - haySize)
            val position = remember(bale) { Animatable(home, Offset.VectorConverter) }
            val label = stringResource(R.string.egg_roma_feed)
            EggSpriteImage(
                sprite = EggSprite.Hay,
                contentDescription = stringResource(R.string.egg_roma_hay),
                modifier = Modifier
                    .offset { IntOffset(position.value.x.roundToInt(), position.value.y.roundToInt()) }
                    .size(HAY_SIZE)
                    .pointerInput(bale) {
                        detectDragGestures(
                            onDragEnd = {
                                val near = (position.value - mouth).getDistance() < romaSize * 0.9f
                                if (near) {
                                    feed(bale, position, scope)
                                } else {
                                    scope.launch { position.animateTo(home, tween(250)) }
                                }
                            },
                        ) { change, drag ->
                            change.consume()
                            scope.launch { position.snapTo(position.value + drag) }
                        }
                    }
                    .eggClickable(label) { feed(bale, position, scope) },
            )
        }
    }
}
