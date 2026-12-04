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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.theme.EggPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SPOTS = 6
private const val LOOP_MILLIS = 4_800

/**
 * Luces de boliche sobre toda la pantalla: se oscurece un poco y pasan focos de colores que cambian
 * al ritmo. Aparece y se va con un fundido; no tapa los toques. Con animaciones reducidas, los focos quedan quietos.
 */
@Composable
fun DiscoOverlay(active: Boolean, modifier: Modifier = Modifier) {
    val alpha by animateFloatAsState(if (active) 1f else 0f, tween(500), label = "boliche")
    if (alpha == 0f) return
    val reduced = rememberReducedMotion()
    val time by rememberInfiniteTransition(label = "focos").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(LOOP_MILLIS, easing = LinearEasing), RepeatMode.Restart),
        label = "vuelta",
    )
    val colors = EggPalette.disco
    Canvas(modifier.fillMaxSize()) {
        val t = if (reduced) 0.1f else time
        drawRect(EggPalette.discoDark.copy(alpha = EggPalette.discoDark.alpha * alpha))
        // Cada foco da vueltas a su ritmo; el color salta cada medio compás.
        val beat = (t * 16).toInt()
        repeat(SPOTS) { i ->
            val angle = 2 * PI * (t * (if (i % 2 == 0) 1 else -1) + i / SPOTS.toFloat())
            val center = Offset(
                size.width * (0.5f + 0.38f * cos(angle + i).toFloat()),
                size.height * (0.5f + 0.4f * sin(angle * 1.3 + i * 0.7).toFloat()),
            )
            val color = colors[(i + beat) % colors.size]
            val radius = size.minDimension * (0.32f + 0.08f * ((i + beat) % 3))
            drawCircle(
                brush = Brush.radialGradient(listOf(color.copy(alpha = 0.55f * alpha), Color.Transparent), center, radius),
                radius = radius,
                center = center,
                blendMode = BlendMode.Screen,
            )
        }
        // Destellos de bola de espejos.
        repeat(18) { i ->
            val on = !reduced && (beat + i * 7) % 5 == 0
            if (!on) return@repeat
            val x = ((i * 0.618f + t * 0.3f) % 1f) * size.width
            val y = ((i * 0.377f + 0.13f) % 1f) * size.height
            drawCircle(EggPalette.flash.copy(alpha = 0.7f * alpha), radius = 4f + (i % 3) * 2f, center = Offset(x, y))
        }
    }
}
