package com.adviento.calendario.ui.components.tree

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.domain.tree.TreeGeometry
import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.model.TreeItem
import com.adviento.calendario.model.TreePoint
import com.adviento.calendario.ui.theme.TreeColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

fun TreePoint.toOffset(size: Size) = Offset(x * size.width, y * size.height)

/** Curva suave que pasa por los puntos medios del trazo. */
fun smoothPath(points: List<Offset>): Path = Path().apply {
    if (points.isEmpty()) return@apply
    moveTo(points[0].x, points[0].y)
    if (points.size < 3) {
        points.drop(1).forEach { lineTo(it.x, it.y) }
        return@apply
    }
    for (i in 1 until points.size - 1) {
        val mid = (points[i] + points[i + 1]) / 2f
        quadraticTo(points[i].x, points[i].y, mid.x, mid.y)
    }
    points.last().let { lineTo(it.x, it.y) }
}

/** Puntos cada [spacing] píxeles sobre el camino, con el ángulo de la tangente en grados. */
private fun samples(path: Path, spacing: Float, startAt: Float = spacing / 2): List<Pair<Offset, Float>> {
    val measure = PathMeasure().apply { setPath(path, false) }
    val length = measure.length
    if (length <= 0f) return emptyList()
    val result = ArrayList<Pair<Offset, Float>>()
    var distance = startAt.coerceAtMost(length)
    while (distance <= length) {
        val tangent = measure.getTangent(distance)
        val angle = (atan2(tangent.y, tangent.x) * 180 / PI).toFloat()
        result += measure.getPosition(distance) to angle
        distance += spacing
    }
    return result
}

/** Guirnalda de lamé: cordón de base y flecos cortos en tres tonos, con brillitos. */
fun DrawScope.drawGarland(points: List<TreePoint>, width: GarlandWidth, colors: List<Color>, seed: Long) {
    val thickness = TreeGeometry.garlandWidth(width) * size.width
    val path = smoothPath(points.map { it.toOffset(size) })
    val random = Random(seed)
    val baseColor = colors.first()
    drawPath(
        path,
        lerp(baseColor, TreeColors.shade, 0.35f),
        style = Stroke(width = thickness * 0.45f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    val step = (thickness * 0.16f).coerceAtLeast(1.5f)
    samples(path, step).forEachIndexed { index, (center, _) ->
        val color = colors[(index / COLOR_RUN) % colors.size]
        repeat(2) {
            val angle = random.nextFloat() * 2 * PI.toFloat()
            val reach = thickness * (0.3f + random.nextFloat() * 0.22f)
            val end = center + Offset(cos(angle) * reach, sin(angle) * reach)
            val tone = when (random.nextInt(3)) {
                0 -> lerp(color, TreeColors.highlight, 0.4f)
                1 -> lerp(color, TreeColors.shade, 0.25f)
                else -> color
            }
            drawLine(tone, center, end, strokeWidth = (thickness * 0.07f).coerceAtLeast(1f), cap = StrokeCap.Round)
        }
        if (index % SPARKLE_EVERY == 0) {
            val offset = Offset((random.nextFloat() - 0.5f) * thickness * 0.6f, (random.nextFloat() - 0.5f) * thickness * 0.6f)
            drawCircle(TreeColors.sparkle.copy(alpha = 0.85f), radius = thickness * 0.06f, center = center + offset)
        }
    }
}

/** Una lamparita de una tira: dónde cuelga, hacia dónde se inclina, su color y su ritmo de titileo. */
data class LightBulb(val anchor: Offset, val tilt: Float, val color: Color, val phase: Float, val speed: Int)

/** Lamparitas a distancia fija sobre el trazo, colgando hacia abajo con una leve inclinación alternada. */
fun lightBulbs(item: TreeItem.Lights, size: Size): List<LightBulb> {
    val colors = TreeColors.lights(item.colorDay)
    val path = smoothPath(item.points.map { it.toOffset(size) })
    val random = Random(item.id)
    return samples(path, TreeGeometry.LIGHT_SPACING * size.width).mapIndexed { index, (anchor, _) ->
        LightBulb(
            anchor = anchor,
            tilt = if (index % 2 == 0) -18f else 18f,
            color = colors[index % colors.size],
            phase = random.nextFloat(),
            speed = 1 + random.nextInt(3),
        )
    }
}

/** El cable de la tira. */
fun DrawScope.drawLightsWire(points: List<TreePoint>) {
    drawPath(
        smoothPath(points.map { it.toOffset(size) }),
        TreeColors.wire,
        style = Stroke(width = TreeGeometry.LIGHTS_WIDTH * size.width * 0.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

/**
 * Lamparita: casquillo y bulbo. [glow] va de 0 (apagada) a 1 (a pleno); con brillo se dibuja
 * además el halo, más grande y fuerte en [night].
 */
fun DrawScope.drawBulb(bulb: LightBulb, glow: Float, night: Boolean) {
    val unit = size.width
    val bulbWidth = 0.02f * unit
    val bulbHeight = 0.03f * unit
    val capHeight = 0.009f * unit
    val center = bulb.anchor + Offset(0f, capHeight + bulbHeight / 2)
    if (glow > 0f) {
        val radius = (if (night) 0.085f else 0.045f) * unit
        val alpha = (if (night) 0.7f else 0.4f) * glow
        drawCircle(
            Brush.radialGradient(listOf(bulb.color.copy(alpha = alpha), bulb.color.copy(alpha = 0f)), center, radius),
            radius = radius,
            center = center,
        )
    }
    rotate(bulb.tilt, pivot = bulb.anchor) {
        drawRect(
            TreeColors.bulbCap,
            topLeft = bulb.anchor + Offset(-bulbWidth * 0.3f, 0f),
            size = Size(bulbWidth * 0.6f, capHeight + 1f),
        )
        val body = if (glow > 0f) lerp(bulb.color, TreeColors.highlight, 0.3f * glow) else lerp(bulb.color, TreeColors.bulbOff, 0.55f)
        drawOval(body, topLeft = bulb.anchor + Offset(-bulbWidth / 2, capHeight), size = Size(bulbWidth, bulbHeight))
        drawOval(
            TreeColors.highlight.copy(alpha = if (glow > 0f) 0.55f else 0.25f),
            topLeft = bulb.anchor + Offset(-bulbWidth * 0.25f, capHeight + bulbHeight * 0.15f),
            size = Size(bulbWidth * 0.22f, bulbHeight * 0.35f),
        )
    }
}

/** Bolita centrada en su punto, con una sombrita suave debajo. */
fun DrawScope.drawOrnament(bitmap: ImageBitmap?, at: TreePoint) {
    val side = TreeGeometry.ORNAMENT_SIZE * size.width
    val center = at.toOffset(size)
    drawCircle(TreeColors.shade.copy(alpha = 0.18f), radius = side * 0.4f, center = center + Offset(side * 0.05f, side * 0.1f))
    if (bitmap == null) {
        drawCircle(TreeColors.star, radius = side * 0.42f, center = center)
        return
    }
    val px = side.roundToInt()
    drawImage(
        bitmap,
        dstOffset = IntOffset((center.x - side / 2).roundToInt(), (center.y - side / 2).roundToInt()),
        dstSize = IntSize(px, px),
    )
}

private const val COLOR_RUN = 10
private const val SPARKLE_EVERY = 7
