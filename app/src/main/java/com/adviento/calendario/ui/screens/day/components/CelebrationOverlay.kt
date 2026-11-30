package com.adviento.calendario.ui.screens.day.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.theme.AdvientoThemeExtras
import kotlin.random.Random

private data class Piece(
    val x: Float,
    val delay: Float,
    val speed: Float,
    val drift: Float,
    val size: Float,
    val spin: Float,
    val color: Color,
    val round: Boolean,
)

private const val PIECES = 90
private const val MILLIS = 2800
private const val SEED = 24

/** Lluvia de papelitos dorados, rojos y verdes al revelar el dibujo. Con animaciones reducidas termina enseguida. */
@Composable
fun CelebrationOverlay(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val reducedMotion = rememberReducedMotion()
    val finished by rememberUpdatedState(onFinished)
    val colors = AdvientoThemeExtras.doorColors
    val pieces = remember {
        val palette = listOf(colors.ribbon, colors.red, colors.green, colors.paper)
        val random = Random(SEED)
        List(PIECES) {
            Piece(
                x = random.nextFloat(),
                delay = random.nextFloat() * 0.35f,
                speed = 0.9f + random.nextFloat() * 0.8f,
                drift = random.nextFloat() * 0.16f - 0.08f,
                size = 6f + random.nextFloat() * 8f,
                spin = random.nextFloat() * 720f - 360f,
                color = palette[random.nextInt(palette.size)],
                round = random.nextBoolean(),
            )
        }
    }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            progress.animateTo(1f, tween(MILLIS, easing = LinearEasing))
        }
        finished()
    }

    if (!reducedMotion) {
        Canvas(modifier.fillMaxSize()) {
            pieces.forEach { piece ->
                val t = ((progress.value - piece.delay) / (1f - piece.delay)).coerceIn(0f, 1f)
                if (t <= 0f || t >= 1f) return@forEach
                val center = Offset(
                    x = (piece.x + piece.drift * t) * size.width,
                    y = (-0.05f + t * piece.speed) * size.height,
                )
                val side = piece.size * density
                if (piece.round) {
                    drawCircle(piece.color, radius = side / 2.5f, center = center)
                } else {
                    rotate(piece.spin * t, center) {
                        drawRect(piece.color, Offset(center.x - side / 2, center.y - side / 4), Size(side, side / 2))
                    }
                }
            }
        }
    }
}
