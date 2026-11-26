package com.adviento.calendario.ui.eastereggs

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.theme.EggPalette
import kotlin.random.Random

private data class Drop(val x: Float, val offset: Float, val speed: Float, val length: Float)

private const val DROPS = 90

/** Lluvia sobre toda la pantalla; aparece y se va con un fundido. */
@Composable
fun RainOverlay(active: Boolean, modifier: Modifier = Modifier) {
    val alpha by animateFloatAsState(if (active) 1f else 0f, tween(700), label = "lluvia")
    if (alpha == 0f) return
    val reduced = rememberReducedMotion()
    val drops = remember {
        val random = Random(5)
        List(DROPS) { Drop(random.nextFloat(), random.nextFloat(), 0.8f + random.nextFloat() * 0.6f, 0.03f + random.nextFloat() * 0.03f) }
    }
    val fall by rememberInfiniteTransition(label = "gotas").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "caída",
    )
    Canvas(modifier.fillMaxSize()) {
        drawRect(EggPalette.rainTint.copy(alpha = EggPalette.rainTint.alpha * alpha))
        drops.forEach { drop ->
            val t = if (reduced) drop.offset else (drop.offset + fall * drop.speed) % 1f
            val start = Offset(size.width * drop.x + t * size.height * 0.12f, size.height * (t * 1.1f - 0.05f))
            val end = Offset(start.x + size.height * drop.length * 0.3f, start.y + size.height * drop.length)
            drawLine(EggPalette.rain.copy(alpha = EggPalette.rain.alpha * alpha), start, end, strokeWidth = 3f, cap = StrokeCap.Round)
        }
    }
}
