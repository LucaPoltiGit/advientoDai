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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.theme.EggPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val LOOP_MILLIS = 9_000
private const val LIGHTS = 3

/**
 * Luz melancólica sobre toda la pantalla: un filtro tenue que va variando entre celestes y azules,
 * con manchas de luz grandes que se mueven despacio. Aparece y se va con un fundido; no tapa los toques.
 * Con animaciones reducidas queda quieta.
 */
@Composable
fun MoodLightOverlay(active: Boolean, modifier: Modifier = Modifier) {
    val alpha by animateFloatAsState(if (active) 1f else 0f, tween(900), label = "luz")
    if (alpha == 0f) return
    val reduced = rememberReducedMotion()
    val time by rememberInfiniteTransition(label = "tonos").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(LOOP_MILLIS, easing = LinearEasing), RepeatMode.Restart),
        label = "vuelta",
    )
    val colors = EggPalette.moodLight
    Canvas(modifier.fillMaxSize()) {
        val t = if (reduced) 0.2f else time
        drawRect(EggPalette.moodTint.copy(alpha = EggPalette.moodTint.alpha * alpha))
        repeat(LIGHTS) { i ->
            val phase = t + i / LIGHTS.toFloat()
            val angle = 2 * PI * phase
            val center = Offset(
                size.width * (0.5f + 0.35f * cos(angle + i * 1.7).toFloat()),
                size.height * (0.5f + 0.38f * sin(angle * 0.8 + i).toFloat()),
            )
            // El color de cada luz pasa suave de un tono al siguiente.
            val k = (phase * colors.size) % colors.size
            val color = lerp(colors[k.toInt()], colors[(k.toInt() + 1) % colors.size], k - k.toInt())
            val radius = size.maxDimension * 0.55f
            drawCircle(
                brush = Brush.radialGradient(listOf(color.copy(alpha = 0.17f * alpha), Color.Transparent), center, radius),
                radius = radius,
                center = center,
            )
        }
    }
}
