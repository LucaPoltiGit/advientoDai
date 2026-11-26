package com.adviento.calendario.ui.eastereggs

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.adviento.calendario.ui.theme.EggPalette as P

/**
 * Dibujos de reemplazo hechos con formas simples. Si existe `assets/eggs/<archivo>.webp`,
 * se usa esa imagen en su lugar. [frame] va de 0 a 1 y su sentido depende del personaje.
 */
fun DrawScope.drawEggSprite(sprite: EggSprite, frame: Float) = when (sprite) {
    EggSprite.BlackCat -> drawBlackCat(blink = frame)
    EggSprite.OrangeCat -> drawOrangeCat(step = frame)
    EggSprite.Pigeon -> drawPigeon()
    EggSprite.Wire -> drawWire(spark = frame)
    EggSprite.Roma -> drawRoma(chew = frame)
    EggSprite.Hay -> drawHay()
    EggSprite.Uiiai -> drawUiiaiCat()
}

private fun DrawScope.u(x: Float, y: Float) = Offset(size.width * x, size.height * y)

private fun DrawScope.oval(color: Color, left: Float, top: Float, right: Float, bottom: Float) = drawOval(
    color,
    topLeft = u(left, top),
    size = Size(size.width * (right - left), size.height * (bottom - top)),
)

private fun DrawScope.triangle(color: Color, a: Offset, b: Offset, c: Offset) =
    drawPath(Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close() }, color)

/** Mira hacia la izquierda, asomado: el cuerpo sigue fuera de la pantalla. */
private fun DrawScope.drawBlackCat(blink: Float) {
    oval(P.catBlack, 0.38f, 0.5f, 1.3f, 1.15f)
    triangle(P.catBlack, u(0.16f, 0.32f), u(0.2f, 0.02f), u(0.42f, 0.2f))
    triangle(P.catBlack, u(0.5f, 0.18f), u(0.72f, 0.02f), u(0.76f, 0.34f))
    triangle(P.nose, u(0.23f, 0.27f), u(0.24f, 0.1f), u(0.36f, 0.2f))
    triangle(P.nose, u(0.56f, 0.2f), u(0.69f, 0.1f), u(0.7f, 0.28f))
    drawCircle(P.catBlack, size.width * 0.31f, u(0.46f, 0.47f))
    val eyeHeight = 0.13f * (1f - blink).coerceAtLeast(0.08f)
    listOf(0.34f, 0.58f).forEach { x ->
        oval(P.catEye, x - 0.07f, 0.45f - eyeHeight / 2, x + 0.07f, 0.45f + eyeHeight / 2)
        if (blink < 0.5f) oval(P.pupil, x - 0.022f, 0.45f - eyeHeight / 2, x + 0.022f, 0.45f + eyeHeight / 2)
    }
    triangle(P.nose, u(0.42f, 0.55f), u(0.5f, 0.55f), u(0.46f, 0.6f))
    oval(P.catBlack, 0.12f, 0.82f, 0.36f, 0.98f)
    oval(P.catBlack, 0.4f, 0.84f, 0.62f, 1f)
}

/** De perfil, corriendo hacia la derecha. */
private fun DrawScope.drawOrangeCat(step: Float) {
    val tail = Path().apply {
        moveTo(size.width * 0.16f, size.height * 0.52f)
        quadraticTo(size.width * 0.0f, size.height * 0.45f, size.width * 0.04f, size.height * 0.18f)
    }
    drawPath(tail, P.orange, style = Stroke(width = size.height * 0.08f, cap = StrokeCap.Round))
    val swing = (step - 0.5f) * 0.12f
    listOf(0.24f + swing, 0.36f - swing, 0.58f + swing, 0.7f - swing).forEach { x ->
        oval(P.white, x - 0.04f, 0.68f, x + 0.04f, 0.95f)
    }
    oval(P.white, 0.12f, 0.38f, 0.8f, 0.78f)
    oval(P.orange, 0.16f, 0.36f, 0.64f, 0.6f)
    triangle(P.orange, u(0.7f, 0.28f), u(0.74f, 0.06f), u(0.84f, 0.24f))
    triangle(P.orange, u(0.86f, 0.24f), u(0.94f, 0.06f), u(0.98f, 0.3f))
    drawCircle(P.orange, size.width * 0.15f, u(0.84f, 0.4f))
    drawCircle(P.white, size.width * 0.07f, u(0.9f, 0.48f))
    drawCircle(P.pupil, size.width * 0.022f, u(0.88f, 0.36f))
    drawCircle(P.nose, size.width * 0.015f, u(0.96f, 0.45f))
}

/** Mira hacia la izquierda. */
private fun DrawScope.drawPigeon() {
    listOf(0.42f, 0.56f).forEach { x ->
        drawLine(P.legs, u(x, 0.72f), u(x, 0.95f), strokeWidth = size.width * 0.03f, cap = StrokeCap.Round)
        drawLine(P.legs, u(x - 0.06f, 0.95f), u(x + 0.04f, 0.95f), strokeWidth = size.width * 0.025f, cap = StrokeCap.Round)
    }
    triangle(P.pigeonWing, u(0.75f, 0.5f), u(1f, 0.62f), u(0.78f, 0.72f))
    oval(P.pigeonBody, 0.22f, 0.38f, 0.86f, 0.8f)
    oval(P.pigeonWing, 0.42f, 0.44f, 0.84f, 0.7f)
    oval(P.pigeonNeck, 0.2f, 0.3f, 0.42f, 0.56f)
    drawCircle(P.pigeonBody, size.width * 0.13f, u(0.27f, 0.28f))
    triangle(P.beak, u(0.15f, 0.27f), u(0.04f, 0.31f), u(0.15f, 0.33f))
    drawCircle(P.pupil, size.width * 0.022f, u(0.23f, 0.25f))
}

/** Cable que entra por la izquierda con la punta de cobre al aire. */
private fun DrawScope.drawWire(spark: Float) {
    val cable = Path().apply {
        moveTo(0f, size.height * 0.7f)
        cubicTo(size.width * 0.25f, size.height * 0.75f, size.width * 0.4f, size.height * 0.4f, size.width * 0.62f, size.height * 0.48f)
    }
    drawPath(cable, P.cable, style = Stroke(width = size.height * 0.16f, cap = StrokeCap.Round))
    val tip = u(0.64f, 0.48f)
    listOf(0.3f, 0.45f, 0.6f).forEach { y ->
        drawLine(P.copper, tip, u(0.84f, y), strokeWidth = size.height * 0.045f, cap = StrokeCap.Round)
    }
    if (spark > 0f) {
        val center = u(0.9f, 0.45f)
        val radius = size.height * 0.18f * spark
        listOf(0f, 60f, 120f, 180f, 240f, 300f).forEach { degrees ->
            val radians = Math.toRadians(degrees.toDouble())
            val end = Offset(center.x + radius * kotlin.math.cos(radians).toFloat(), center.y + radius * kotlin.math.sin(radians).toFloat())
            drawLine(P.spark, center, end, strokeWidth = size.height * 0.035f, cap = StrokeCap.Round)
        }
    }
}

/** Roma, la cabrita, mirando hacia la izquierda. [chew] mueve la boca. */
private fun DrawScope.drawRoma(chew: Float) {
    listOf(0.36f, 0.48f, 0.72f, 0.84f).forEach { x ->
        drawLine(P.goat, u(x, 0.68f), u(x, 0.92f), strokeWidth = size.width * 0.06f, cap = StrokeCap.Round)
        drawLine(P.hoof, u(x, 0.9f), u(x, 0.96f), strokeWidth = size.width * 0.065f, cap = StrokeCap.Round)
    }
    triangle(P.goat, u(0.9f, 0.42f), u(1f, 0.32f), u(0.94f, 0.5f))
    oval(P.goat, 0.3f, 0.38f, 0.95f, 0.76f)
    oval(P.goatSpot, 0.56f, 0.44f, 0.76f, 0.6f)
    val horn = Path().apply {
        moveTo(size.width * 0.26f, size.height * 0.18f)
        quadraticTo(size.width * 0.32f, size.height * 0.02f, size.width * 0.42f, size.height * 0.1f)
    }
    drawPath(horn, P.horn, style = Stroke(width = size.width * 0.04f, cap = StrokeCap.Round))
    oval(P.goat, 0.34f, 0.2f, 0.5f, 0.28f)
    oval(P.goat, 0.08f, 0.16f, 0.4f, 0.44f)
    val mouth = 0.4f + chew * 0.03f
    triangle(P.goat, u(0.14f, mouth), u(0.2f, mouth + 0.12f), u(0.24f, mouth))
    drawCircle(P.pupil, size.width * 0.022f, u(0.22f, 0.27f))
    drawCircle(P.nose, size.width * 0.018f, u(0.1f, 0.34f))
}

private fun DrawScope.drawHay() {
    drawRoundRect(
        P.hay,
        topLeft = u(0.04f, 0.2f),
        size = Size(size.width * 0.92f, size.height * 0.7f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width * 0.12f),
    )
    listOf(0.32f, 0.5f, 0.68f).forEach { y ->
        drawLine(P.hayDark, u(0.1f, y), u(0.9f, y + 0.04f), strokeWidth = size.height * 0.03f)
    }
    listOf(0.3f, 0.7f).forEach { x ->
        drawLine(P.twine, u(x, 0.2f), u(x, 0.9f), strokeWidth = size.width * 0.06f)
    }
}

/** Gatito sentado de frente, ojos grandes. */
private fun DrawScope.drawUiiaiCat() {
    oval(P.uiiaiFur, 0.2f, 0.45f, 0.8f, 1f)
    oval(P.white, 0.34f, 0.55f, 0.66f, 0.98f)
    triangle(P.uiiaiFur, u(0.24f, 0.28f), u(0.28f, 0.04f), u(0.46f, 0.18f))
    triangle(P.uiiaiFur, u(0.54f, 0.18f), u(0.72f, 0.04f), u(0.76f, 0.28f))
    triangle(P.nose, u(0.3f, 0.22f), u(0.31f, 0.1f), u(0.41f, 0.17f))
    triangle(P.nose, u(0.59f, 0.17f), u(0.69f, 0.1f), u(0.7f, 0.22f))
    drawCircle(P.uiiaiFur, size.width * 0.27f, u(0.5f, 0.38f))
    oval(P.white, 0.36f, 0.42f, 0.64f, 0.58f)
    listOf(0.4f, 0.6f).forEach { x ->
        oval(P.pupil, x - 0.06f, 0.3f, x + 0.06f, 0.44f)
        drawCircle(P.white, size.width * 0.018f, u(x + 0.02f, 0.34f))
    }
    triangle(P.nose, u(0.47f, 0.46f), u(0.53f, 0.46f), u(0.5f, 0.5f))
    oval(P.white, 0.3f, 0.88f, 0.46f, 1f)
    oval(P.white, 0.54f, 0.88f, 0.7f, 1f)
}
