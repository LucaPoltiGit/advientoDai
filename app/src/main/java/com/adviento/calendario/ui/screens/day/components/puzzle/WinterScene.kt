package com.adviento.calendario.ui.screens.day.components.puzzle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.ui.theme.GamePalette

/**
 * La ilustración del rompecabezas: noche de nieve con la casita, el arbolito, los regalos y los
 * dos gatos. Cada zona tiene algo distinto para que se pueda reconocer cada pieza.
 */
fun DrawScope.drawWinterScene() {
    val w = size.width
    val h = size.height
    fun p(x: Float, y: Float) = Offset(w * x, h * y)

    drawRect(Brush.verticalGradient(listOf(GamePalette.night, GamePalette.nightLow), endY = h * 0.75f))

    // Luna con un mordisco y estrellas.
    drawCircle(GamePalette.moon, w * 0.09f, p(0.82f, 0.15f))
    drawCircle(GamePalette.night, w * 0.075f, p(0.86f, 0.12f))
    STARS.forEachIndexed { i, (x, y) -> drawCircle(GamePalette.star, w * (0.008f + 0.004f * (i % 3)), p(x, y)) }

    // Guirnalda de lucecitas que cruza el cielo.
    val garland = Path().apply {
        moveTo(0f, h * 0.06f)
        quadraticTo(w * 0.25f, h * 0.2f, w * 0.5f, h * 0.08f)
        quadraticTo(w * 0.62f, h * 0.02f, w * 0.68f, h * 0.05f)
    }
    drawPath(garland, GamePalette.pineDark, style = Stroke(w * 0.008f))
    listOf(0.08f to 0.1f, 0.2f to 0.14f, 0.32f to 0.135f, 0.44f to 0.1f, 0.58f to 0.05f).forEachIndexed { i, (x, y) ->
        drawCircle(listOf(GamePalette.bulbRed, GamePalette.bulbGold, GamePalette.bulbBlue)[i % 3], w * 0.017f, p(x, y + 0.02f))
    }

    // Lomas de nieve.
    drawOval(GamePalette.hillShade, p(-0.2f, 0.58f), Size(w * 0.9f, h * 0.5f))
    drawOval(GamePalette.hill, p(0.3f, 0.62f), Size(w * 0.95f, h * 0.5f))
    drawRect(GamePalette.hill, p(0f, 0.8f), Size(w, h * 0.2f))

    // Casita con ventana encendida.
    drawRect(GamePalette.house, p(0.06f, 0.42f), Size(w * 0.26f, h * 0.22f))
    val roof = Path().apply {
        moveTo(w * 0.02f, h * 0.43f)
        lineTo(w * 0.19f, h * 0.29f)
        lineTo(w * 0.36f, h * 0.43f)
        close()
    }
    drawPath(roof, GamePalette.roof)
    drawRect(GamePalette.snow, p(0.08f, 0.31f), Size(w * 0.04f, h * 0.06f))
    drawRect(GamePalette.window, p(0.1f, 0.47f), Size(w * 0.08f, h * 0.07f))
    drawLine(GamePalette.house, p(0.14f, 0.47f), p(0.14f, 0.54f), w * 0.008f)
    drawRect(GamePalette.roof, p(0.22f, 0.52f), Size(w * 0.06f, h * 0.12f))

    // Arbolito con luces, estrella y regalos.
    drawRect(GamePalette.trunk, p(0.62f, 0.66f), Size(w * 0.06f, h * 0.07f))
    listOf(0.22f to 0.42f, 0.34f to 0.55f, 0.46f to 0.68f).forEachIndexed { i, (top, bottom) ->
        val half = 0.1f + i * 0.05f
        val layer = Path().apply {
            moveTo(w * 0.65f, h * top)
            lineTo(w * (0.65f + half), h * bottom)
            lineTo(w * (0.65f - half), h * bottom)
            close()
        }
        drawPath(layer, if (i % 2 == 0) GamePalette.pine else GamePalette.pineDark)
    }
    TREE_BULBS.forEachIndexed { i, (x, y) ->
        drawCircle(listOf(GamePalette.bulbRed, GamePalette.bulbGold, GamePalette.bulbBlue)[i % 3], w * 0.015f, p(x, y))
    }
    drawGameIcon(GameIcon.Star, p(0.65f, 0.2f), w * 0.12f)
    drawGameIcon(GameIcon.Gift, p(0.53f, 0.74f), w * 0.13f)
    drawGameIcon(GameIcon.Gift, p(0.78f, 0.75f), w * 0.11f, GamePalette.giftGreen)

    drawSittingCat(p(0.2f, 0.86f), w * 0.11f, GamePalette.catBlack, GamePalette.catBlackEye, tailRight = false)
    drawSittingCat(p(0.9f, 0.88f), w * 0.1f, GamePalette.catOrange, GamePalette.catBlack, tailRight = true)

    // Huellitas en la nieve entre los gatos.
    listOf(0.32f to 0.9f, 0.38f to 0.93f, 0.44f to 0.9f, 0.5f to 0.93f).forEach { (x, y) ->
        drawCircle(GamePalette.hillShade, w * 0.012f, p(x, y))
    }
    FLAKES.forEach { (x, y) -> drawCircle(GamePalette.snow.copy(alpha = 0.85f), w * 0.01f, p(x, y)) }
}

private fun DrawScope.drawGameIcon(icon: GameIcon, center: Offset, side: Float, tint: Color? = null) {
    val topLeft = center - Offset(side / 2, side / 2)
    drawContext.transform.translate(topLeft.x, topLeft.y)
    val saved = drawContext.size
    drawContext.size = Size(side, side)
    drawGameIcon(icon, tint)
    drawContext.size = saved
    drawContext.transform.translate(-topLeft.x, -topLeft.y)
}

private fun DrawScope.drawSittingCat(base: Offset, r: Float, fur: Color, eye: Color, tailRight: Boolean) {
    val side = if (tailRight) 1f else -1f
    val tail = Path().apply {
        moveTo(base.x + side * r * 0.6f, base.y)
        quadraticTo(base.x + side * r * 1.5f, base.y - r * 0.2f, base.x + side * r * 1.1f, base.y - r * 1.1f)
    }
    drawPath(tail, fur, style = Stroke(r * 0.25f, cap = StrokeCap.Round))
    drawOval(fur, Offset(base.x - r * 0.7f, base.y - r * 1.3f), Size(r * 1.4f, r * 1.5f))
    if (fur == GamePalette.catOrange) drawOval(GamePalette.catWhite, Offset(base.x - r * 0.35f, base.y - r * 1f), Size(r * 0.7f, r * 0.9f))
    val head = Offset(base.x, base.y - r * 1.55f)
    val ears = Path().apply {
        moveTo(head.x - r * 0.6f, head.y - r * 0.1f)
        lineTo(head.x - r * 0.5f, head.y - r * 0.85f)
        lineTo(head.x - r * 0.05f, head.y - r * 0.45f)
        moveTo(head.x + r * 0.6f, head.y - r * 0.1f)
        lineTo(head.x + r * 0.5f, head.y - r * 0.85f)
        lineTo(head.x + r * 0.05f, head.y - r * 0.45f)
    }
    drawPath(ears, fur)
    drawCircle(fur, r * 0.6f, head)
    drawCircle(eye, r * 0.1f, head + Offset(-r * 0.22f, -r * 0.05f))
    drawCircle(eye, r * 0.1f, head + Offset(r * 0.22f, -r * 0.05f))
    drawCircle(GamePalette.catNose, r * 0.07f, head + Offset(0f, r * 0.15f))
}

private val STARS = listOf(
    0.05f to 0.22f, 0.15f to 0.05f, 0.27f to 0.25f, 0.4f to 0.18f, 0.5f to 0.3f,
    0.58f to 0.14f, 0.7f to 0.06f, 0.94f to 0.3f, 0.38f to 0.04f, 0.9f to 0.45f,
)
private val TREE_BULBS = listOf(
    0.62f to 0.36f, 0.69f to 0.4f, 0.58f to 0.5f, 0.72f to 0.52f, 0.65f to 0.47f,
    0.55f to 0.63f, 0.66f to 0.6f, 0.77f to 0.64f,
)
private val FLAKES = listOf(
    0.1f to 0.3f, 0.35f to 0.36f, 0.45f to 0.45f, 0.86f to 0.55f, 0.95f to 0.66f,
    0.4f to 0.6f, 0.03f to 0.7f, 0.25f to 0.12f,
)

@Preview
@Composable
private fun WinterScenePreview() {
    Canvas(Modifier.size(300.dp)) { drawWinterScene() }
}
