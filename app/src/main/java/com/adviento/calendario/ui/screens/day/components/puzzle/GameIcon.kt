package com.adviento.calendario.ui.screens.day.components.puzzle

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.theme.GamePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Dibujitos de las cartas del memotest y los botones del Simón. */
enum class GameIcon(@StringRes val label: Int) {
    CatBlack(R.string.icon_cat_black),
    CatOrange(R.string.icon_cat_orange),
    Heart(R.string.icon_heart),
    Star(R.string.icon_star),
    Mate(R.string.icon_mate),
    Hay(R.string.icon_hay),
    Tree(R.string.icon_tree),
    Gift(R.string.icon_gift),
    Bell(R.string.icon_bell),
    Snowflake(R.string.icon_snowflake),
    ;

    companion object {
        /** Los del memotest, en orden: con 6 pares se usan los primeros 6. */
        val memory = listOf(CatBlack, CatOrange, Heart, Star, Mate, Hay, Tree, Gift)

        /** Uno por botón del Simón. */
        val simon = listOf(Tree, Heart, Bell, Snowflake)
    }
}

@Composable
fun GameIconImage(icon: GameIcon, modifier: Modifier = Modifier, tint: Color? = null) {
    Canvas(modifier) { drawGameIcon(icon, tint) }
}

/** Dibuja [icon] ocupando el lienzo; con [tint] sale de un solo color (botones del Simón). */
fun DrawScope.drawGameIcon(icon: GameIcon, tint: Color? = null) {
    val u = size.minDimension
    val c = center
    fun col(color: Color) = tint ?: color
    when (icon) {
        GameIcon.CatBlack -> drawCatFace(c, u, col(GamePalette.catBlack), tint ?: GamePalette.catBlackEye, tint == null)
        GameIcon.CatOrange -> drawCatFace(c, u, col(GamePalette.catOrange), tint ?: GamePalette.catBlack, tint == null)
        GameIcon.Heart -> drawPath(heartPath(c, u * 0.8f), col(GamePalette.heart))
        GameIcon.Star -> drawPath(starPath(c, u * 0.42f, u * 0.18f), col(GamePalette.star))
        GameIcon.Mate -> drawMate(c, u, tint)
        GameIcon.Hay -> drawHay(c, u, tint)
        GameIcon.Tree -> drawTree(c, u, tint)
        GameIcon.Gift -> drawGift(c, u, tint)
        GameIcon.Bell -> drawBell(c, u, col(GamePalette.bell))
        GameIcon.Snowflake -> drawSnowflake(c, u, col(GamePalette.bulbBlue))
    }
}

private fun DrawScope.drawCatFace(c: Offset, u: Float, fur: Color, eye: Color, details: Boolean) {
    val r = u * 0.32f
    val ears = Path().apply {
        moveTo(c.x - r * 0.95f, c.y - r * 0.2f)
        lineTo(c.x - r * 0.8f, c.y - r * 1.25f)
        lineTo(c.x - r * 0.2f, c.y - r * 0.85f)
        moveTo(c.x + r * 0.95f, c.y - r * 0.2f)
        lineTo(c.x + r * 0.8f, c.y - r * 1.25f)
        lineTo(c.x + r * 0.2f, c.y - r * 0.85f)
    }
    drawPath(ears, fur)
    drawCircle(fur, r, c + Offset(0f, r * 0.1f))
    if (fur == GamePalette.catOrange && details) {
        drawCircle(GamePalette.catWhite, r * 0.45f, c + Offset(0f, r * 0.45f))
    }
    drawCircle(eye, r * 0.16f, c + Offset(-r * 0.4f, 0f))
    drawCircle(eye, r * 0.16f, c + Offset(r * 0.4f, 0f))
    if (details) {
        drawCircle(GamePalette.catNose, r * 0.1f, c + Offset(0f, r * 0.3f))
    }
}

private fun heartPath(c: Offset, w: Float) = Path().apply {
    val h = w * 0.9f
    moveTo(c.x, c.y + h * 0.42f)
    cubicTo(c.x - w * 0.6f, c.y, c.x - w * 0.45f, c.y - h * 0.5f, c.x, c.y - h * 0.22f)
    cubicTo(c.x + w * 0.45f, c.y - h * 0.5f, c.x + w * 0.6f, c.y, c.x, c.y + h * 0.42f)
    close()
}

private fun starPath(c: Offset, outer: Float, inner: Float) = Path().apply {
    repeat(10) { i ->
        val r = if (i % 2 == 0) outer else inner
        val a = -PI / 2 + i * PI / 5
        val p = Offset(c.x + (r * cos(a)).toFloat(), c.y + (r * sin(a)).toFloat())
        if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
    }
    close()
}

private fun DrawScope.drawMate(c: Offset, u: Float, tint: Color?) {
    drawLine(tint ?: GamePalette.bombilla, c + Offset(u * 0.05f, -u * 0.05f), c + Offset(u * 0.22f, -u * 0.4f), u * 0.05f, StrokeCap.Round)
    drawOval(tint ?: GamePalette.mateGourd, Offset(c.x - u * 0.27f, c.y - u * 0.18f), Size(u * 0.54f, u * 0.56f))
    drawOval(tint ?: GamePalette.mateHerb, Offset(c.x - u * 0.2f, c.y - u * 0.2f), Size(u * 0.4f, u * 0.12f))
}

private fun DrawScope.drawHay(c: Offset, u: Float, tint: Color?) {
    val size = Size(u * 0.66f, u * 0.44f)
    val topLeft = Offset(c.x - size.width / 2, c.y - size.height / 2)
    drawRect(tint ?: GamePalette.hay, topLeft, size)
    if (tint == null) {
        repeat(4) { i ->
            val y = topLeft.y + size.height * (i + 1) / 5
            drawLine(GamePalette.hayShade, Offset(topLeft.x, y), Offset(topLeft.x + size.width, y), u * 0.02f)
        }
        drawLine(GamePalette.twig, Offset(topLeft.x + size.width * 0.3f, topLeft.y), Offset(topLeft.x + size.width * 0.3f, topLeft.y + size.height), u * 0.03f)
        drawLine(GamePalette.twig, Offset(topLeft.x + size.width * 0.7f, topLeft.y), Offset(topLeft.x + size.width * 0.7f, topLeft.y + size.height), u * 0.03f)
    }
}

private fun DrawScope.drawTree(c: Offset, u: Float, tint: Color?) {
    val tree = Path().apply {
        moveTo(c.x, c.y - u * 0.42f)
        lineTo(c.x + u * 0.32f, c.y + u * 0.26f)
        lineTo(c.x - u * 0.32f, c.y + u * 0.26f)
        close()
    }
    drawRect(tint ?: GamePalette.trunk, Offset(c.x - u * 0.06f, c.y + u * 0.24f), Size(u * 0.12f, u * 0.14f))
    drawPath(tree, tint ?: GamePalette.pine)
    if (tint == null) {
        drawCircle(GamePalette.bulbRed, u * 0.04f, c + Offset(-u * 0.1f, u * 0.08f))
        drawCircle(GamePalette.bulbGold, u * 0.04f, c + Offset(u * 0.12f, u * 0.16f))
        drawCircle(GamePalette.bulbBlue, u * 0.04f, c + Offset(u * 0.03f, -u * 0.1f))
        drawPath(starPath(Offset(c.x, c.y - u * 0.42f), u * 0.09f, u * 0.04f), GamePalette.star)
    }
}

private fun DrawScope.drawGift(c: Offset, u: Float, tint: Color?) {
    val box = Size(u * 0.6f, u * 0.46f)
    val topLeft = Offset(c.x - box.width / 2, c.y - box.height / 2 + u * 0.06f)
    drawRect(tint ?: GamePalette.giftRed, topLeft, box)
    val ribbon = tint?.copy(alpha = 0.6f) ?: GamePalette.ribbon
    drawRect(ribbon, Offset(c.x - u * 0.05f, topLeft.y), Size(u * 0.1f, box.height))
    drawCircle(ribbon, u * 0.08f, Offset(c.x - u * 0.09f, topLeft.y - u * 0.04f), style = Stroke(u * 0.04f))
    drawCircle(ribbon, u * 0.08f, Offset(c.x + u * 0.09f, topLeft.y - u * 0.04f), style = Stroke(u * 0.04f))
}

private fun DrawScope.drawBell(c: Offset, u: Float, color: Color) {
    val bell = Path().apply {
        moveTo(c.x - u * 0.3f, c.y + u * 0.22f)
        cubicTo(c.x - u * 0.22f, c.y + u * 0.1f, c.x - u * 0.26f, c.y - u * 0.36f, c.x, c.y - u * 0.36f)
        cubicTo(c.x + u * 0.26f, c.y - u * 0.36f, c.x + u * 0.22f, c.y + u * 0.1f, c.x + u * 0.3f, c.y + u * 0.22f)
        close()
    }
    drawPath(bell, color)
    drawCircle(color, u * 0.07f, c + Offset(0f, u * 0.3f))
}

private fun DrawScope.drawSnowflake(c: Offset, u: Float, color: Color) {
    repeat(3) { i ->
        rotate(i * 60f, c) {
            drawLine(color, c + Offset(0f, -u * 0.4f), c + Offset(0f, u * 0.4f), u * 0.06f, StrokeCap.Round)
            listOf(-1f, 1f).forEach { side ->
                val tip = c + Offset(0f, side * -u * 0.26f)
                drawLine(color, tip, tip + Offset(-u * 0.1f, side * -u * 0.1f), u * 0.05f, StrokeCap.Round)
                drawLine(color, tip, tip + Offset(u * 0.1f, side * -u * 0.1f), u * 0.05f, StrokeCap.Round)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GameIconsPreview() {
    Row { GameIcon.entries.forEach { GameIconImage(it, Modifier.size(40.dp)) } }
}
