package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import com.adviento.calendario.ui.theme.EggPalette as P

/** Proporción del lienzo de Oscar (ancho / alto). */
const val SHEEP_ASPECT = 1.25f

/**
 * Pose de Oscar. [step] es la fase del paso (0 a 1) y solo mueve las patas si [walking];
 * [head] baja la cabeza al pasto, [jaw] abre la boca, [blink] cierra los ojos,
 * [tuft] hace crecer la matita de pasto del piso, [grassInMouth] le pone pasto en la boca
 * y [happy] le pone cara contenta (ojitos cerrados en arco y sonrisa abierta).
 */
data class SheepPose(
    val step: Float = 0f,
    val walking: Boolean = false,
    val head: Float = 0f,
    val jaw: Float = 0f,
    val blink: Float = 0f,
    val tuft: Float = 0f,
    val grassInMouth: Boolean = false,
    val happy: Boolean = false,
)

private const val HEAD_DOWN_DEGREES = 75f
private const val HEAD_DOWN_DROP = 0.08f
private const val PIVOT_X = 0.52f
private const val PIVOT_Y = 0.44f
private const val HEAD_SCALE = 1.15f

/**
 * Oscar, la oveja de boina azul y bufanda a cuadros negra y rosa, mirando a la izquierda.
 * Coordenadas en "altos": x de 0 a [SHEEP_ASPECT], y de 0 a 1 (el piso está en 0,95).
 */
internal fun DrawScope.drawOscar(pose: SheepPose) {
    val pen = SheepPen(this)
    val cycle = pose.step * 2 * PI.toFloat()
    val bob = if (pose.walking) -0.012f * (0.5f + 0.5f * cos(cycle * 2)) else 0f
    val sway = if (pose.walking) sin(cycle) else 0f

    // Patas de atrás del dibujo (las del otro lado), más oscuras.
    pen.leg(0.6f, bob, phase = 0.5f, pose, P.sheepLegShade)
    pen.leg(0.98f, bob, phase = 0f, pose, P.sheepLegShade)

    pen.shape(pen.wool(1.1f, 0.44f + bob + sway * 0.008f, 0.055f, 0.05f, bumps = 6), P.sheepWool)

    val body = pen.wool(0.74f, 0.5f + bob, 0.36f, 0.22f, bumps = 13)
    drawPath(body, Brush.verticalGradient(listOf(P.sheepWool, P.sheepWoolShade), startY = pen.y(0.32f), endY = pen.y(0.74f)))
    clipPath(body) {
        drawOval(P.sheepWoolShade, topLeft = pen.p(0.44f, 0.62f + bob), size = pen.size(0.62f, 0.2f))
        CURLS.forEach { (x, y) -> pen.curl(x, y + 0.03f + bob) }
    }
    pen.outline(body)

    // Patas de este lado.
    pen.leg(0.5f, bob, phase = 0f, pose, P.sheepLeg)
    pen.leg(0.88f, bob, phase = 0.5f, pose, P.sheepLeg)

    if (pose.tuft > 0f) pen.tuft(0.36f, pose.tuft)

    val pivot = pen.p(PIVOT_X, PIVOT_Y + bob)
    val angle = -HEAD_DOWN_DEGREES * pose.head
    withTransform({
        translate(top = pen.d(HEAD_DOWN_DROP * pose.head))
        rotate(angle, pivot)
        scale(HEAD_SCALE, HEAD_SCALE, pivot)
    }) {
        pen.head(pose, bob)
    }

    // La punta de la bufanda cuelga desde el nudo, siempre hacia abajo.
    val knot = rotateAround(scaleAround(pen.p(0.44f, 0.47f + bob), pivot), pivot, angle) + Offset(0f, pen.d(HEAD_DOWN_DROP * pose.head))
    pen.scarfEnd(knot, sway)
}

private val CURLS = listOf(0.6f to 0.4f, 0.79f to 0.36f, 0.93f to 0.46f, 0.7f to 0.55f, 0.55f to 0.53f, 1.0f to 0.38f, 0.84f to 0.58f)

private fun scaleAround(point: Offset, pivot: Offset) = pivot + (point - pivot) * HEAD_SCALE

private fun rotateAround(point: Offset, pivot: Offset, degrees: Float): Offset {
    val r = degrees * PI.toFloat() / 180f
    val dx = point.x - pivot.x
    val dy = point.y - pivot.y
    return Offset(pivot.x + dx * cos(r) - dy * sin(r), pivot.y + dx * sin(r) + dy * cos(r))
}

/** Lápiz en unidades de alto, centrado en el ancho del lienzo. */
private class SheepPen(val scope: DrawScope) {
    val unit = min(scope.size.height, scope.size.width / SHEEP_ASPECT)
    private val left = (scope.size.width - unit * SHEEP_ASPECT) / 2
    private val top = scope.size.height - unit

    fun x(v: Float) = left + v * unit
    fun y(v: Float) = top + v * unit
    fun p(x: Float, y: Float) = Offset(x(x), y(y))
    fun d(v: Float) = v * unit
    fun size(w: Float, h: Float) = Size(d(w), d(h))
    private val stroke get() = d(0.02f)

    fun shape(path: Path, fill: Color) {
        scope.drawPath(path, fill)
        outline(path)
    }

    fun outline(path: Path) = scope.drawPath(path, P.ink, style = Stroke(width = stroke, cap = StrokeCap.Round))

    /** Óvalo con borde de motas de lana. */
    fun wool(cx: Float, cy: Float, rx: Float, ry: Float, bumps: Int, start: Float = 0.3f) = Path().apply {
        val stepAngle = 2 * PI.toFloat() / bumps
        for (i in 0..bumps) {
            val a = start + i * stepAngle
            val point = p(cx + rx * cos(a), cy + ry * sin(a))
            if (i == 0) {
                moveTo(point.x, point.y)
            } else {
                val m = a - stepAngle / 2
                val control = p(cx + rx * 1.32f * cos(m), cy + ry * 1.32f * sin(m))
                quadraticTo(control.x, control.y, point.x, point.y)
            }
        }
        close()
    }

    fun curl(cx: Float, cy: Float) {
        scope.drawArc(
            P.sheepCurl,
            startAngle = 160f,
            sweepAngle = 220f,
            useCenter = false,
            topLeft = p(cx - 0.028f, cy - 0.022f),
            size = size(0.056f, 0.044f),
            style = Stroke(width = d(0.011f), cap = StrokeCap.Round),
        )
    }

    /** Una pata desde la cadera en [hipX]; con [SheepPose.walking] se adelanta y levanta según su [phase]. */
    fun leg(hipX: Float, bob: Float, phase: Float, pose: SheepPose, color: Color) {
        val a = (pose.step + phase) * 2 * PI.toFloat()
        val forward = if (pose.walking) sin(a) else 0f
        val lift = if (pose.walking) max(0f, cos(a)) * 0.035f else 0f
        val hip = p(hipX, 0.66f + bob)
        val foot = p(hipX - 0.055f * forward, 0.95f - lift)
        val knee = p(hipX - 0.03f * forward + 0.012f, 0.83f - lift * 0.5f)
        val path = Path().apply {
            moveTo(hip.x, hip.y)
            quadraticTo(knee.x, knee.y, foot.x, foot.y)
        }
        with(scope) {
            limb(path, color, d(0.055f))
            limb(linePath(foot - Offset(0f, d(0.022f)), foot), P.hoof, d(0.06f))
        }
    }

    /** Matita de pasto en el piso, delante de las patas; [grow] de 0 a 1. */
    fun tuft(cx: Float, grow: Float) {
        val blades = listOf(-0.05f to 0.07f, -0.025f to 0.1f, 0f to 0.12f, 0.025f to 0.09f, 0.05f to 0.065f)
        blades.forEachIndexed { i, (dx, h) ->
            val base = p(cx + dx * 0.6f, 0.97f)
            val tip = p(cx + dx * 1.4f, 0.97f - h * grow)
            val path = Path().apply {
                moveTo(base.x, base.y)
                quadraticTo(base.x, (base.y + tip.y) / 2, tip.x, tip.y)
            }
            scope.drawPath(path, P.grassDark, style = Stroke(width = d(0.026f), cap = StrokeCap.Round))
            scope.drawPath(path, if (i % 2 == 0) P.grass else P.leaf, style = Stroke(width = d(0.014f), cap = StrokeCap.Round))
        }
    }

    fun head(pose: SheepPose, bob: Float) {
        // Cuello de lana: une la cabeza con el cuerpo y gira con ella.
        shape(wool(0.45f, 0.37f + bob, 0.12f, 0.1f, bumps = 7), P.sheepWool)

        // Oreja del otro lado, detrás de la cabeza.
        shape(ear(0.34f, 0.23f + bob, 0.44f, 0.19f + bob, 0.02f), P.sheepMuzzle)

        val face = Path().apply {
            val b = bob
            moveTo(x(0.35f), y(0.19f + b))
            cubicTo(x(0.28f), y(0.15f + b), x(0.15f), y(0.2f + b), x(0.1f), y(0.29f + b))
            cubicTo(x(0.07f), y(0.35f + b), x(0.09f), y(0.41f + b), x(0.16f), y(0.415f + b + pose.jaw * 0.015f))
            cubicTo(x(0.24f), y(0.42f + b), x(0.34f), y(0.4f + b), x(0.38f), y(0.33f + b))
            cubicTo(x(0.4f), y(0.28f + b), x(0.39f), y(0.22f + b), x(0.35f), y(0.19f + b))
            close()
        }
        scope.drawPath(face, P.sheepFace)
        scope.clipPath(face) {
            drawOval(P.sheepMuzzle, topLeft = p(0.05f, 0.29f + bob), size = size(0.15f, 0.15f))
        }
        outline(face)

        mouth(pose, bob)
        scope.drawArc(
            P.ink, startAngle = 200f, sweepAngle = 120f, useCenter = false,
            topLeft = p(0.093f, 0.305f + bob), size = size(0.03f, 0.03f),
            style = Stroke(width = d(0.012f), cap = StrokeCap.Round),
        )
        eye(0.215f, 0.275f + bob, pose.blink, pose.happy)
        scope.drawCircle(P.blush, d(if (pose.happy) 0.034f else 0.027f), p(0.25f, 0.345f + bob))

        // Oreja de este lado, caída hacia atrás.
        val near = ear(0.33f, 0.27f + bob, 0.47f, 0.31f + bob, 0.025f)
        shape(near, P.sheepFace)
        scope.clipPath(near) { drawOval(P.innerEar, topLeft = p(0.37f, 0.275f + bob), size = size(0.08f, 0.03f)) }
        outline(near)

        shape(wool(0.31f, 0.19f + bob, 0.065f, 0.04f, bumps = 6), P.sheepWool)
        beret(bob)
        scarfBand(bob)
    }

    private fun ear(x0: Float, y0: Float, x1: Float, y1: Float, thick: Float) = Path().apply {
        moveTo(x(x0), y(y0 - thick))
        quadraticTo(x((x0 + x1) / 2), y(min(y0, y1) - thick * 1.6f), x(x1), y(y1))
        quadraticTo(x((x0 + x1) / 2), y(max(y0, y1) + thick * 1.4f), x(x0), y(y0 + thick))
        close()
    }

    private fun eye(cx: Float, cy: Float, blink: Float, happy: Boolean) {
        if (happy) {
            // Ojito contento: un arco hacia arriba.
            scope.drawArc(
                P.ink, startAngle = 195f, sweepAngle = 150f, useCenter = false,
                topLeft = p(cx - 0.022f, cy - 0.012f), size = size(0.044f, 0.036f),
                style = Stroke(width = d(0.013f), cap = StrokeCap.Round),
            )
            return
        }
        if (blink > 0.5f) {
            scope.drawArc(
                P.ink, startAngle = 20f, sweepAngle = 140f, useCenter = false,
                topLeft = p(cx - 0.022f, cy - 0.018f), size = size(0.044f, 0.03f),
                style = Stroke(width = d(0.012f), cap = StrokeCap.Round),
            )
            return
        }
        scope.drawOval(P.pupil, topLeft = p(cx - 0.016f, cy - 0.021f), size = size(0.032f, 0.042f))
        scope.drawCircle(P.white, d(0.007f), p(cx - 0.005f, cy - 0.01f))
        // Párpado de arriba: le da cara tranquila.
        scope.drawArc(
            P.ink, startAngle = 200f, sweepAngle = 140f, useCenter = false,
            topLeft = p(cx - 0.025f, cy - 0.028f), size = size(0.05f, 0.04f),
            style = Stroke(width = d(0.01f), cap = StrokeCap.Round),
        )
    }

    private fun mouth(pose: SheepPose, bob: Float) {
        val mx = 0.15f
        val my = 0.385f + bob
        if (pose.happy) {
            // Sonrisa abierta: media luna con lengüita.
            val topLeft = p(mx - 0.032f, my - 0.016f)
            val smileSize = size(0.064f, 0.05f)
            scope.drawArc(P.mouth, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = topLeft, size = smileSize)
            scope.drawArc(
                P.tongue, startAngle = 40f, sweepAngle = 100f, useCenter = true,
                topLeft = p(mx - 0.02f, my), size = size(0.04f, 0.032f),
            )
            scope.drawArc(
                P.ink, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = topLeft, size = smileSize,
                style = Stroke(width = d(0.011f), cap = StrokeCap.Round),
            )
        } else if (pose.jaw > 0.05f) {
            scope.drawOval(P.mouth, topLeft = p(mx - 0.025f, my - 0.008f), size = size(0.05f, 0.012f + 0.03f * pose.jaw))
        } else {
            val smile = Path().apply {
                moveTo(x(mx - 0.03f), y(my))
                quadraticTo(x(mx), y(my + 0.018f), x(mx + 0.03f), y(my - 0.004f))
            }
            scope.drawPath(smile, P.ink, style = Stroke(width = d(0.011f), cap = StrokeCap.Round))
        }
        if (pose.grassInMouth) {
            listOf(-0.07f to 0.03f, -0.06f to 0.06f, -0.03f to 0.075f).forEach { (dx, dy) ->
                val end = p(mx + dx, my + dy)
                scope.drawLine(P.grassDark, p(mx - 0.01f, my + 0.008f), end, d(0.02f), StrokeCap.Round)
                scope.drawLine(P.grass, p(mx - 0.01f, my + 0.008f), end, d(0.01f), StrokeCap.Round)
            }
        }
    }

    private fun beret(bob: Float) {
        scope.rotate(-14f, p(0.29f, 0.15f + bob)) {
            val cap = Path().apply { addOval(Rect(p(0.15f, 0.1f + bob), p(0.43f, 0.2f + bob))) }
            drawLine(P.ink, p(0.3f, 0.105f + bob), p(0.315f, 0.07f + bob), d(0.022f), StrokeCap.Round)
            drawLine(P.beretShade, p(0.3f, 0.105f + bob), p(0.315f, 0.07f + bob), d(0.01f), StrokeCap.Round)
            drawPath(cap, Brush.verticalGradient(listOf(P.beret, P.beretShade), startY = y(0.1f + bob), endY = y(0.2f + bob)))
            clipPath(cap) {
                drawOval(P.beretShine, topLeft = p(0.19f, 0.115f + bob), size = size(0.11f, 0.025f))
                drawArc(
                    P.beretShade, startAngle = 10f, sweepAngle = 160f, useCenter = false,
                    topLeft = p(0.16f, 0.12f + bob), size = size(0.26f, 0.07f),
                    style = Stroke(width = d(0.018f)),
                )
            }
            outline(cap)
        }
    }

    /** Vuelta de la bufanda alrededor del cuello. */
    private fun scarfBand(bob: Float) {
        val band = Path().apply {
            moveTo(x(0.35f), y(0.37f + bob))
            quadraticTo(x(0.44f), y(0.45f + bob), x(0.55f), y(0.39f + bob))
            lineTo(x(0.565f), y(0.46f + bob))
            quadraticTo(x(0.44f), y(0.53f + bob), x(0.345f), y(0.43f + bob))
            close()
        }
        plaid(band)
    }

    /** Punta de la bufanda que cuelga del nudo y se bambolea al caminar. */
    fun scarfEnd(knot: Offset, sway: Float) {
        val length = d(0.17f)
        val half = d(0.032f)
        val tip = knot + Offset(d(0.012f + 0.025f * sway), length)
        val end = Path().apply {
            moveTo(knot.x - half, knot.y)
            quadraticTo(knot.x - half * 1.3f + d(0.01f) * sway, knot.y + length * 0.5f, tip.x - half, tip.y)
            lineTo(tip.x + half, tip.y + d(0.008f))
            quadraticTo(knot.x + half * 1.1f + d(0.01f) * sway, knot.y + length * 0.5f, knot.x + half, knot.y)
            close()
        }
        plaid(end)
        // Flecos.
        for (i in 0..3) {
            val fx = tip.x - half + (half * 2) * (i + 0.5f) / 4
            val fy = tip.y + d(0.004f) * i / 3f
            scope.drawLine(P.ink, Offset(fx, fy), Offset(fx + d(0.004f) * sway, fy + d(0.025f)), d(0.009f), StrokeCap.Round)
        }
        scope.drawCircle(P.scarfPink, half * 0.75f, knot)
        scope.drawCircle(P.ink, half * 0.75f, knot, style = Stroke(width = stroke))
    }

    /** Cuadrillé rosa y negro: franjas negras translúcidas que se cruzan y oscurecen los cruces. */
    private fun plaid(path: Path) {
        scope.drawPath(path, P.scarfPink)
        val bounds = path.getBounds()
        val gap = d(0.034f)
        val band = d(0.013f)
        scope.clipPath(path) {
            var x = bounds.left
            while (x < bounds.right) {
                drawLine(P.scarfCheck, Offset(x, bounds.top), Offset(x, bounds.bottom), band)
                x += gap
            }
            var y = bounds.top
            while (y < bounds.bottom) {
                drawLine(P.scarfCheck, Offset(bounds.left, y), Offset(bounds.right, y), band)
                y += gap
            }
        }
        outline(path)
    }
}
