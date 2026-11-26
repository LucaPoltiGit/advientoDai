package com.adviento.calendario.ui.eastereggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.ClipSession
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.art.EggPose
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CAT_SIZE = 110.dp
private const val ROAM_AFTER_MILLIS = 4_000L
private const val STOP_TAPS = 3
private const val STOP_WINDOW_MILLIS = 1_500L

/**
 * La fiesta del gatito uiiai sobre toda la pantalla: gira con la boca abierta mientras suena su audio
 * y, si se lo deja, sale a pasearse por lugares al azar. Tres toques en la pantalla cortan todo.
 */
@Composable
fun UiiaiParty(playClip: ClipPlayer, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val finish by rememberUpdatedState(onFinished)
    val density = LocalDensity.current
    val sessionHolder = remember { arrayOfNulls<ClipSession>(1) }
    val taps = remember { ArrayDeque<Long>() }
    val infinite = rememberInfiniteTransition(label = "fiesta uiiai")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Restart),
        label = "giro",
    )
    val sing by infinite.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(260, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "canta",
    )

    DisposableEffect(Unit) { onDispose { sessionHolder[0]?.stop() } }

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures {
                    val now = System.currentTimeMillis()
                    taps.addLast(now)
                    while (taps.isNotEmpty() && now - taps.first() > STOP_WINDOW_MILLIS) taps.removeFirst()
                    if (taps.size >= STOP_TAPS) {
                        sessionHolder[0]?.stop()
                        finish()
                    }
                }
            },
    ) {
        val catPx = with(density) { CAT_SIZE.toPx() }
        val maxX = (constraints.maxWidth - catPx).coerceAtLeast(0f)
        val maxY = (constraints.maxHeight - catPx).coerceAtLeast(0f)
        val position = remember { Animatable(Offset(maxX, maxY), Offset.VectorConverter) }

        LaunchedEffect(Unit) {
            val session = playClip.start(EggClip.Uiiai)
            sessionHolder[0] = session
            launch {
                delay(ROAM_AFTER_MILLIS)
                val random = Random(System.currentTimeMillis())
                while (true) {
                    val target = Offset(random.nextFloat() * maxX, random.nextFloat() * maxY)
                    position.animateTo(target, tween(if (reduced) 1 else 900, easing = FastOutSlowInEasing))
                    delay(250)
                }
            }
            session.awaitEnd()
            finish()
        }

        EggSpriteImage(
            sprite = EggSprite.Uiiai,
            pose = EggPose(mouth = if (reduced) 0.6f else sing),
            modifier = Modifier
                .offset { IntOffset(position.value.x.roundToInt(), position.value.y.roundToInt()) }
                .size(CAT_SIZE)
                .graphicsLayer {
                    rotationY = if (reduced) 0f else spin
                    cameraDistance = 14f * density.density
                },
        )
    }
}
