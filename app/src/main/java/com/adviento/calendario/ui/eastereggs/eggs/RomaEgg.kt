package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.material3.MaterialTheme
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
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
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
    val burst = remember { Animatable(0f) }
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
                    if (!reduced) burst.animateTo(1f, tween(BURST_MILLIS, easing = LinearEasing))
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

        if (burst.value in 0.001f..0.999f) {
            HeartBurst(
                progress = burst.value,
                origin = Offset(width - romaSize * 0.55f, height - romaSize * 0.9f),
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

private const val BURST_MILLIS = 1_800
private const val BURST_HEARTS = 9

/** Corazones que suben desde [origin] y se abren en abanico mientras se desvanecen. */
@Composable
private fun HeartBurst(progress: Float, origin: Offset) {
    val density = LocalDensity.current
    val rise = with(density) { 110.dp.toPx() }
    val spread = with(density) { 70.dp.toPx() }
    repeat(BURST_HEARTS) { i ->
        // Salen casi juntos, cada uno con su dirección y su velocidad: se abren en abanico.
        val start = (i % 3) * 0.04f
        val t = ((progress - start) / (1f - start)).coerceIn(0f, 1f)
        if (t <= 0f) return@repeat
        val side = (i - (BURST_HEARTS - 1) / 2f) / ((BURST_HEARTS - 1) / 2f)
        val speed = 0.7f + ((i * 37) % 10) / 30f
        val x = origin.x + side * spread * t + sin(t * 9f + i) * 6f * density.density
        val y = origin.y - rise * speed * t * (1f - 0.35f * abs(side))
        Text(
            text = stringResource(R.string.egg_heart),
            color = EggPalette.heart,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                .graphicsLayer {
                    alpha = 1f - t * t
                    val grow = 0.7f + t * 0.6f
                    scaleX = grow
                    scaleY = grow
                },
        )
    }
}
