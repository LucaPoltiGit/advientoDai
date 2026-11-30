package com.adviento.calendario.ui.screens.day.components.hint

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.domain.minigames.HangmanGame
import com.adviento.calendario.ui.theme.GamePalette

/**
 * El muñeco de nieve del ahorcado: con cada error pierde algo (gorro, brazos, bufanda, nariz) y
 * se va derritiendo; con el último error queda un charquito con sus cosas flotando.
 */
@Composable
fun MeltingSnowman(
    mistakes: Int,
    won: Boolean,
    description: String,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val melt by animateFloatAsState(
        targetValue = mistakes.toFloat() / HangmanGame.MAX_MISTAKES,
        animationSpec = tween(if (reducedMotion) 0 else MELT_MILLIS),
        label = "melt",
    )
    Canvas(modifier.semantics { contentDescription = description }) {
        val ground = size.height * GROUND
        drawPuddle(ground, melt)
        if (mistakes >= HangmanGame.MAX_MISTAKES) {
            drawLeftovers(ground)
        } else {
            drawFallen(ground, mistakes)
            drawSnowman(ground, melt, mistakes, won)
        }
    }
}

private fun DrawScope.drawPuddle(ground: Float, melt: Float) {
    val width = size.width * (0.42f + 0.4f * melt)
    val height = size.height * (0.05f + 0.06f * melt)
    val topLeft = Offset(center.x - width / 2, ground - height / 2)
    drawOval(GamePalette.puddle, topLeft, Size(width, height))
    drawOval(GamePalette.puddleShine, topLeft + Offset(width * 0.2f, height * 0.2f), Size(width * 0.3f, height * 0.25f))
}

private fun DrawScope.drawSnowman(ground: Float, melt: Float, mistakes: Int, won: Boolean) {
    val unit = size.minDimension
    val shrink = 1f - 0.3f * melt
    val bottom = unit * 0.2f * shrink
    val middle = bottom * 0.74f
    val head = bottom * 0.56f
    val squash = 1f + 0.35f * melt
    val stroke = Stroke(width = unit * 0.012f)

    val bottomCenter = Offset(center.x, ground - bottom / squash)
    val middleCenter = Offset(center.x, bottomCenter.y - bottom / squash - middle * 0.8f)
    val headCenter = Offset(center.x, middleCenter.y - middle - head * 0.75f)

    // Brazos: el izquierdo se cae con el segundo error y el derecho con el tercero.
    val arm = middle * 1.5f
    if (mistakes < 2) drawTwig(middleCenter + Offset(-middle * 0.8f, 0f), Offset(-arm, -arm * 0.5f), unit)
    if (mistakes < 3) drawTwig(middleCenter + Offset(middle * 0.8f, 0f), Offset(arm, -arm * 0.6f), unit)

    listOf(bottomCenter to bottom * squash, middleCenter to middle, headCenter to head).forEach { (c, r) ->
        val ovalSize = Size(r * 2, if (c == bottomCenter) bottom * 2 / squash else r * 2)
        val topLeft = Offset(c.x - ovalSize.width / 2, c.y - ovalSize.height / 2)
        drawOval(GamePalette.snow, topLeft, ovalSize)
        drawOval(GamePalette.snowShade, topLeft + Offset(ovalSize.width * 0.45f, ovalSize.height * 0.5f), ovalSize * 0.45f)
        drawOval(GamePalette.ink, topLeft, ovalSize, style = stroke)
    }

    // Botones de carbón.
    repeat(3) { i ->
        drawCircle(GamePalette.coal, unit * 0.016f, middleCenter + Offset(0f, (i - 1) * middle * 0.42f))
    }

    // Bufanda: se va con el cuarto error.
    if (mistakes < 4) {
        val scarfY = headCenter.y + head * 0.85f
        drawRoundRect(
            GamePalette.scarf,
            topLeft = Offset(headCenter.x - head * 0.95f, scarfY - head * 0.14f),
            size = Size(head * 1.9f, head * 0.3f),
            cornerRadius = CornerRadius(head * 0.15f),
        )
        drawRect(
            GamePalette.scarf,
            topLeft = Offset(headCenter.x + head * 0.35f, scarfY),
            size = Size(head * 0.3f, head * 0.75f),
        )
        drawRect(
            GamePalette.scarfStripe,
            topLeft = Offset(headCenter.x + head * 0.35f, scarfY + head * 0.45f),
            size = Size(head * 0.3f, head * 0.1f),
        )
    }

    // Cara.
    val eye = unit * 0.017f
    drawCircle(GamePalette.coal, eye, headCenter + Offset(-head * 0.35f, -head * 0.2f))
    drawCircle(GamePalette.coal, eye, headCenter + Offset(head * 0.35f, -head * 0.2f))
    drawCircle(GamePalette.cheek, eye * 1.6f, headCenter + Offset(-head * 0.6f, head * 0.2f))
    drawCircle(GamePalette.cheek, eye * 1.6f, headCenter + Offset(head * 0.6f, head * 0.2f))
    if (mistakes < 5) drawCarrot(headCenter + Offset(0f, head * 0.02f), head * 0.75f, pointingDown = false)
    val mouth = Path().apply {
        val y = headCenter.y + head * 0.45f
        val curve = when {
            won || mistakes < 2 -> head * 0.25f
            mistakes < 4 -> 0f
            else -> -head * 0.2f
        }
        moveTo(headCenter.x - head * 0.32f, y)
        quadraticTo(headCenter.x, y + curve, headCenter.x + head * 0.32f, y)
    }
    drawPath(mouth, GamePalette.coal, style = Stroke(unit * 0.012f, cap = StrokeCap.Round))

    // Gorro: se cae con el primer error.
    if (mistakes < 1) drawHat(Offset(headCenter.x, headCenter.y - head * 0.75f), head, tilt = -8f)
}

/** Lo que se le fue cayendo queda en el piso, al costado. */
private fun DrawScope.drawFallen(ground: Float, mistakes: Int) {
    val unit = size.minDimension
    if (mistakes >= 1) drawHat(Offset(size.width * 0.2f, ground - unit * 0.05f), unit * 0.09f, tilt = -70f)
    if (mistakes >= 2) drawTwig(Offset(size.width * 0.68f, ground - unit * 0.01f), Offset(unit * 0.16f, -unit * 0.02f), unit)
    if (mistakes >= 3) drawTwig(Offset(size.width * 0.72f, ground + unit * 0.02f), Offset(unit * 0.14f, unit * 0.01f), unit)
    if (mistakes >= 4) {
        drawRect(GamePalette.scarf, Offset(size.width * 0.12f, ground + unit * 0.015f), Size(unit * 0.2f, unit * 0.03f))
    }
    if (mistakes >= 5) drawCarrot(Offset(size.width * 0.8f, ground - unit * 0.04f), unit * 0.06f, pointingDown = true)
}

private fun DrawScope.drawLeftovers(ground: Float) {
    val unit = size.minDimension
    drawHat(Offset(center.x - unit * 0.1f, ground - unit * 0.03f), unit * 0.08f, tilt = -15f)
    drawCarrot(Offset(center.x + unit * 0.06f, ground), unit * 0.06f, pointingDown = false)
    drawCircle(GamePalette.coal, unit * 0.016f, Offset(center.x - unit * 0.2f, ground + unit * 0.01f))
    drawCircle(GamePalette.coal, unit * 0.016f, Offset(center.x + unit * 0.2f, ground - unit * 0.005f))
    drawTwig(Offset(center.x + unit * 0.24f, ground + unit * 0.02f), Offset(unit * 0.12f, -unit * 0.01f), unit)
}

private fun DrawScope.drawHat(base: Offset, head: Float, tilt: Float) {
    rotate(tilt, base) {
        val brim = Size(head * 1.6f, head * 0.2f)
        drawRect(GamePalette.hat, Offset(base.x - brim.width / 2, base.y - brim.height), brim)
        val top = Size(head * 1.05f, head * 0.9f)
        drawRect(GamePalette.hat, Offset(base.x - top.width / 2, base.y - brim.height - top.height), top)
        drawRect(GamePalette.hatBand, Offset(base.x - top.width / 2, base.y - brim.height - head * 0.25f), Size(top.width, head * 0.18f))
    }
}

private fun DrawScope.drawCarrot(tip: Offset, length: Float, pointingDown: Boolean) {
    val half = length * 0.18f
    val path = Path().apply {
        if (pointingDown) {
            moveTo(tip.x - half, tip.y - length)
            lineTo(tip.x + half, tip.y - length)
        } else {
            moveTo(tip.x, tip.y - half)
            lineTo(tip.x, tip.y + half)
        }
        lineTo(if (pointingDown) tip.x else tip.x + length, if (pointingDown) tip.y else tip.y)
        close()
    }
    drawPath(path, GamePalette.carrot)
}

private fun DrawScope.drawTwig(start: Offset, delta: Offset, unit: Float) {
    val end = start + delta
    val width = unit * 0.014f
    drawLine(GamePalette.twig, start, end, width, StrokeCap.Round)
    val fork = start + delta * 0.65f
    drawLine(GamePalette.twig, fork, fork + Offset(delta.x * 0.2f, -unit * 0.05f), width * 0.8f, StrokeCap.Round)
}

private const val GROUND = 0.88f
private const val MELT_MILLIS = 600

@Preview(showBackground = true)
@Composable
private fun SnowmanPreview() {
    Row {
        (0..6).forEach { MeltingSnowman(it, won = false, description = "", reducedMotion = true, modifier = Modifier.size(90.dp, 120.dp)) }
    }
}
