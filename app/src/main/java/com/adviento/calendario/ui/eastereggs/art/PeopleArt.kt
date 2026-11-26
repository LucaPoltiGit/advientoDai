package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.adviento.calendario.ui.theme.EggPalette as P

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

/** Parlante inteligente redondo; [EggPose.glow] prende el anillo y [EggPose.spin] lo hace girar. */
internal fun DrawScope.drawAlexa(pose: EggPose) {
    val side = Path().apply {
        moveTo(w(0.08f), size.height * 0.36f)
        lineTo(w(0.08f), size.height * 0.8f)
        quadraticTo(w(0.5f), size.height * 1.02f, w(0.92f), size.height * 0.8f)
        lineTo(w(0.92f), size.height * 0.36f)
        close()
    }
    drawPath(side, Brush.horizontalGradient(listOf(P.speakerTop, P.speaker, P.speakerTop)))
    for (row in 0..3) {
        for (col in 0..9) {
            drawCircle(P.speakerDot, w(0.012f), u(0.14f + col * 0.08f + (row % 2) * 0.04f, 0.5f + row * 0.09f))
        }
    }
    shape(side, Color.Transparent)
    val top = ovalPath(0.08f, 0.2f, 0.92f, 0.52f)
    drawPath(top, P.speakerTop)
    shape(top, Color.Transparent)
    val ringCenter = u(0.5f, 0.36f)
    val ringSize = sizeOf(0.76f, 0.26f)
    val topLeft = Offset(ringCenter.x - ringSize.width / 2, ringCenter.y - ringSize.height / 2)
    if (pose.glow > 0f) {
        drawOval(P.alexaBlue.copy(alpha = 0.25f * pose.glow), topLeft = Offset(topLeft.x - w(0.05f), topLeft.y - w(0.03f)), size = ringSize.copy(width = ringSize.width + w(0.1f), height = ringSize.height + w(0.06f)))
        drawOval(P.alexaBlueDeep.copy(alpha = pose.glow), topLeft = topLeft, size = ringSize, style = Stroke(width = w(0.05f)))
        rotate(pose.spin * 360f, ringCenter) {
            drawArc(P.alexaBlue.copy(alpha = pose.glow), startAngle = 0f, sweepAngle = 70f, useCenter = false, topLeft = topLeft, size = ringSize, style = Stroke(width = w(0.05f)))
        }
    } else {
        drawOval(P.speakerDot, topLeft = topLeft, size = ringSize, style = Stroke(width = w(0.03f)))
    }
    drawCircle(P.speakerDot, w(0.025f), u(0.38f, 0.3f))
    drawCircle(P.speakerDot, w(0.025f), u(0.62f, 0.3f))
}
