package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.adviento.calendario.ui.theme.EggPalette as P
import kotlin.math.sqrt

/** Abuelita parada, de frente y un poco girada a la izquierda (el bastón va aparte). */
internal fun DrawScope.drawGranny(pose: EggPose) {
    listOf(0.4f, 0.58f).forEach { x ->
        limb(linePath(u(x, 0.72f), u(x, 0.92f)), P.stocking, w(0.07f))
        shape(ovalPath(x - 0.07f, 0.9f, x + 0.06f, 0.98f), P.shoe)
    }
    val skirt = Path().apply {
        moveTo(w(0.32f), size.height * 0.52f)
        lineTo(w(0.68f), size.height * 0.52f)
        lineTo(w(0.76f), size.height * 0.78f)
        lineTo(w(0.24f), size.height * 0.78f)
        close()
    }
    shape(skirt, P.skirt)
    val cardigan = Path().apply {
        moveTo(w(0.3f), size.height * 0.33f)
        quadraticTo(w(0.5f), size.height * 0.28f, w(0.7f), size.height * 0.33f)
        lineTo(w(0.72f), size.height * 0.6f)
        lineTo(w(0.28f), size.height * 0.6f)
        close()
    }
    drawPath(cardigan, Brush.verticalGradient(listOf(P.cardigan, P.cardiganShade), startY = size.height * 0.3f, endY = size.height * 0.6f))
    shape(cardigan, Color.Transparent)
    listOf(0.4f, 0.47f, 0.54f).forEach { y -> drawCircle(P.white, w(0.015f), u(0.5f, y)) }
    limb(linePath(u(0.31f, 0.36f), u(0.26f, 0.55f)), P.cardigan, w(0.07f))
    limb(linePath(u(0.69f, 0.36f), u(0.78f, 0.5f)), P.cardigan, w(0.07f))
    shape(circlePath(u(0.79f, 0.52f), w(0.035f)), P.skin)
    shape(circlePath(u(0.26f, 0.57f), w(0.035f)), P.skin)

    val head = u(0.5f, 0.2f)
    val r = w(0.13f)
    shape(circlePath(Offset(head.x, head.y - r * 1.05f), r * 0.5f), P.hairGray)
    shape(circlePath(head, r), P.skin)
    val hair = Path().apply {
        moveTo(head.x - r * 1.02f, head.y + r * 0.1f)
        cubicTo(head.x - r * 1.1f, head.y - r * 1.2f, head.x + r * 1.1f, head.y - r * 1.2f, head.x + r * 1.02f, head.y + r * 0.1f)
        quadraticTo(head.x + r * 0.5f, head.y - r * 0.45f, head.x, head.y - r * 0.5f)
        quadraticTo(head.x - r * 0.5f, head.y - r * 0.45f, head.x - r * 1.02f, head.y + r * 0.1f)
        close()
    }
    shape(hair, P.hairGray)
    line(P.hairShade, Offset(head.x - r * 0.5f, head.y - r * 0.7f), Offset(head.x + r * 0.4f, head.y - r * 0.75f), r * 0.08f)
    val blink = pose.blink
    listOf(-1f, 1f).forEach { side ->
        val eye = Offset(head.x + side * r * 0.4f, head.y + r * 0.05f)
        drawCircle(P.glasses, r * 0.3f, eye, style = Stroke(width = r * 0.08f))
        if (blink > 0.5f) {
            line(P.ink, Offset(eye.x - r * 0.12f, eye.y), Offset(eye.x + r * 0.12f, eye.y), r * 0.07f)
        } else {
            drawCircle(P.pupil, r * 0.09f, eye)
        }
        drawCircle(P.blush, r * 0.18f, Offset(head.x + side * r * 0.62f, head.y + r * 0.45f))
    }
    line(P.glasses, Offset(head.x - r * 0.1f, head.y + r * 0.05f), Offset(head.x + r * 0.1f, head.y + r * 0.05f), r * 0.07f)
    val smile = Path().apply {
        moveTo(head.x - r * 0.25f, head.y + r * 0.5f)
        quadraticTo(head.x, head.y + r * (0.7f - pose.mouth * 0.4f), head.x + r * 0.25f, head.y + r * 0.5f)
    }
    drawPath(smile, P.ink, style = Stroke(width = r * 0.08f))
}

/** Bastón con mango curvo. */
internal fun DrawScope.drawCane() {
    val cane = Path().apply {
        moveTo(w(0.5f), size.height * 0.98f)
        lineTo(w(0.5f), size.height * 0.18f)
        quadraticTo(w(0.5f), size.height * 0.04f, w(0.3f), size.height * 0.06f)
        quadraticTo(w(0.18f), size.height * 0.08f, w(0.2f), size.height * 0.18f)
    }
    limb(cane, P.cane, w(0.12f))
}

/**
 * Parlante inteligente redondo y blanco. [EggPose.glow] prende el aro celeste de abajo y
 * [EggPose.spin] hace correr un brillo por el aro.
 */
internal fun DrawScope.drawAlexa(pose: EggPose) {
    val center = u(0.5f, 0.47f)
    val radius = w(0.42f)
    val ballTop = center.y - radius
    // La esfera está apenas cortada abajo, donde apoya.
    val flat = size.height * 0.86f
    val ball = Path().apply {
        addOval(Rect(center, radius))
    }
    val base = Path().apply { addRect(Rect(0f, ballTop, size.width, flat)) }
    val body = Path().apply { op(ball, base, PathOperation.Intersect) }
    drawPath(
        body,
        Brush.radialGradient(
            listOf(P.alexaWhite, P.alexaWhite, P.alexaShade),
            center = Offset(center.x - radius * 0.35f, center.y - radius * 0.45f),
            radius = radius * 1.6f,
        ),
    )
    // Tela en la mitad de arriba.
    for (row in 0..4) {
        val y = ballTop + radius * (0.35f + row * 0.17f)
        val half = sqrt((radius * radius - (y - center.y) * (y - center.y)).coerceAtLeast(0f)) * 0.82f
        var x = center.x - half + (row % 2) * radius * 0.06f
        while (x < center.x + half) {
            drawCircle(P.alexaFabric, radius * 0.022f, Offset(x, y))
            x += radius * 0.12f
        }
    }
    drawCircle(P.alexaShade, radius * 0.05f, Offset(center.x - radius * 0.22f, ballTop + radius * 0.16f))
    drawCircle(P.alexaShade, radius * 0.05f, Offset(center.x + radius * 0.22f, ballTop + radius * 0.16f))
    shape(body, Color.Transparent)

    // Aro de luz abajo, siguiendo la curva de la esfera.
    val ringTop = flat - radius * 0.16f
    // El aro no se sale de la esfera: su ancho es el de la esfera a esa altura.
    val ringHalf = sqrt((radius * radius - (ringTop - center.y) * (ringTop - center.y)).coerceAtLeast(0f)) * 0.96f
    val ringRect = Rect(center.x - ringHalf, ringTop - radius * 0.12f, center.x + ringHalf, ringTop + radius * 0.12f)
    val ringStroke = Stroke(width = radius * 0.1f, cap = StrokeCap.Round)
    drawArc(P.alexaRingOff, 15f, 150f, false, ringRect.topLeft, ringRect.size, style = ringStroke)
    if (pose.glow > 0f) {
        drawArc(P.alexaBlue.copy(alpha = pose.glow), 15f, 150f, false, ringRect.topLeft, ringRect.size, style = ringStroke)
        val sweep = 40f
        val start = 15f + (150f - sweep) * (0.5f + 0.5f * swing(pose.spin))
        drawArc(P.alexaBlueLight.copy(alpha = pose.glow), start, sweep, false, ringRect.topLeft, ringRect.size, style = ringStroke)
    }
}
