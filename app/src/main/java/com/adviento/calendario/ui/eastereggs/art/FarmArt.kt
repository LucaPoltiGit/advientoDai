package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import com.adviento.calendario.ui.theme.EggPalette as P

/** Roma, la cabrita marroncita, mirando a la izquierda; [EggPose.mouth] mueve la mandíbula. */
internal fun DrawScope.drawRoma(pose: EggPose) {
    listOf(0.4f to P.romaShade, 0.76f to P.romaShade).forEach { (x, color) ->
        limb(linePath(u(x, 0.62f), u(x, 0.9f)), color, w(0.06f))
        limb(linePath(u(x, 0.89f), u(x, 0.95f)), P.hoof, w(0.065f))
    }
    val tail = Path().apply {
        moveTo(w(0.9f), size.height * 0.46f)
        quadraticTo(w(0.99f), size.height * (0.32f + (pose.wave - 0.5f) * 0.1f), w(0.95f), size.height * 0.5f)
    }
    limb(tail, P.roma, w(0.04f))
    val body = ovalPath(0.3f, 0.36f, 0.95f, 0.76f)
    drawPath(body, Brush.verticalGradient(listOf(P.roma, P.romaShade), startY = size.height * 0.36f, endY = size.height * 0.76f))
    clipPath(body) { oval(P.romaLight, 0.4f, 0.6f, 0.86f, 0.84f, outline = false) }
    shape(body, Color.Transparent)
    listOf(0.46f, 0.82f).forEach { x ->
        limb(linePath(u(x, 0.64f), u(x, 0.9f)), P.roma, w(0.06f))
        limb(linePath(u(x, 0.89f), u(x, 0.95f)), P.hoof, w(0.065f))
    }

    val neck = Path().apply {
        moveTo(w(0.32f), size.height * 0.46f)
        lineTo(w(0.22f), size.height * 0.3f)
        lineTo(w(0.36f), size.height * 0.24f)
        lineTo(w(0.46f), size.height * 0.44f)
        close()
    }
    shape(neck, P.roma)
    listOf(0.24f, 0.33f).forEach { x ->
        val horn = Path().apply {
            moveTo(w(x), size.height * 0.16f)
            quadraticTo(w(x + 0.03f), size.height * 0.01f, w(x + 0.12f), size.height * 0.06f)
        }
        limb(horn, P.horn, w(0.035f))
    }
    val ear = Path().apply {
        moveTo(w(0.33f), size.height * 0.19f)
        quadraticTo(w(0.48f), size.height * 0.14f, w(0.5f), size.height * 0.26f)
        quadraticTo(w(0.42f), size.height * 0.27f, w(0.33f), size.height * 0.23f)
        close()
    }
    shape(ear, P.romaShade)
    val head = Path().apply {
        moveTo(w(0.36f), size.height * 0.16f)
        cubicTo(w(0.4f), size.height * 0.34f, w(0.2f), size.height * 0.46f, w(0.08f), size.height * 0.38f)
        cubicTo(w(0.02f), size.height * 0.3f, w(0.12f), size.height * 0.12f, w(0.36f), size.height * 0.16f)
        close()
    }
    drawPath(head, P.roma)
    clipPath(head) { oval(P.romaLight, 0.02f, 0.26f, 0.2f, 0.46f, outline = false) }
    shape(head, Color.Transparent)
    val jaw = 0.38f + pose.mouth * 0.04f
    val beard = Path().apply {
        moveTo(w(0.16f), size.height * jaw)
        lineTo(w(0.2f), size.height * (jaw + 0.13f))
        lineTo(w(0.25f), size.height * (jaw - 0.01f))
        close()
    }
    shape(beard, P.romaLight)
    drawOval(P.goatEye, topLeft = u(0.2f, 0.21f), size = sizeOf(0.07f, 0.06f))
    line(P.pupil, u(0.21f, 0.24f), u(0.26f, 0.24f), w(0.018f))
    drawCircle(P.nose, w(0.018f), u(0.07f, 0.33f))
    drawCircle(P.blush, w(0.03f), u(0.2f, 0.33f))
}

internal fun DrawScope.drawHay() {
    val bale = Path().apply {
        addRoundRect(RoundRect(u(0.04f, 0.2f).x, u(0.04f, 0.2f).y, w(0.96f), size.height * 0.9f, CornerRadius(w(0.14f))))
    }
    drawPath(bale, Brush.verticalGradient(listOf(P.hay, P.hayDark), startY = size.height * 0.2f, endY = size.height * 0.9f))
    clipPath(bale) {
        listOf(0.3f, 0.45f, 0.6f, 0.75f).forEach { y ->
            line(P.hayDark, u(0.06f, y), u(0.94f, y + 0.05f), size.height * 0.025f)
        }
        listOf(0.3f, 0.7f).forEach { x -> line(P.twine, u(x, 0.18f), u(x, 0.92f), w(0.06f)) }
    }
    shape(bale, Color.Transparent)
}

/** Plato para gato; [EggPose.fill] lo llena de alimento. */
internal fun DrawScope.drawBowl(pose: EggPose) {
    if (pose.fill > 0f) {
        val top = 0.5f - 0.2f * pose.fill
        val mound = Path().apply {
            moveTo(w(0.14f), size.height * 0.52f)
            quadraticTo(w(0.5f), size.height * (top - 0.12f), w(0.86f), size.height * 0.52f)
            close()
        }
        drawPath(mound, P.kibble)
        clipPath(mound) {
            listOf(0.25f, 0.4f, 0.55f, 0.7f, 0.33f, 0.48f, 0.63f).forEachIndexed { i, x ->
                drawCircle(P.kibbleShade, w(0.035f), u(x, if (i < 4) 0.48f else 0.4f))
            }
        }
    }
    val bowl = Path().apply {
        moveTo(w(0.06f), size.height * 0.5f)
        lineTo(w(0.94f), size.height * 0.5f)
        lineTo(w(0.82f), size.height * 0.9f)
        lineTo(w(0.18f), size.height * 0.9f)
        close()
    }
    drawPath(bowl, Brush.verticalGradient(listOf(P.bowl, P.bowlShade), startY = size.height * 0.5f, endY = size.height * 0.9f))
    shape(bowl, Color.Transparent)
    oval(P.bowlShade, 0.06f, 0.44f, 0.94f, 0.56f)
    if (pose.fill > 0f) {
        oval(P.kibble, 0.1f, 0.46f, 0.9f, 0.54f, outline = false)
    }
    drawCircle(P.white, w(0.04f), Offset(w(0.5f), size.height * 0.72f))
}
