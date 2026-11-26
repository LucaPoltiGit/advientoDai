package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import com.adviento.calendario.ui.theme.EggPalette as P

/** Palomita mirando a la izquierda; [EggPose.drop] baja la cabeza para picotear. */
internal fun DrawScope.drawPigeon(pose: EggPose) {
    listOf(0.44f, 0.58f).forEach { x ->
        limb(linePath(u(x, 0.72f), u(x, 0.93f)), P.legs, w(0.03f))
        limb(linePath(u(x - 0.06f, 0.94f), u(x + 0.05f, 0.94f)), P.legs, w(0.025f))
    }
    val tail = Path().apply {
        moveTo(w(0.74f), size.height * 0.52f)
        lineTo(w(1f), size.height * 0.62f)
        lineTo(w(0.97f), size.height * 0.72f)
        lineTo(w(0.74f), size.height * 0.7f)
        close()
    }
    shape(tail, P.pigeonShade)
    val body = ovalPath(0.22f, 0.36f, 0.86f, 0.8f)
    drawPath(body, Brush.verticalGradient(listOf(P.pigeonBody, P.pigeonShade), startY = size.height * 0.36f, endY = size.height * 0.8f))
    clipPath(body) {
        oval(P.pigeonShade, 0.42f, 0.42f, 0.9f, 0.7f, outline = false)
        line(P.pigeonBar, u(0.56f, 0.5f), u(0.74f, 0.54f), w(0.035f))
        line(P.pigeonBar, u(0.6f, 0.58f), u(0.78f, 0.62f), w(0.035f))
    }
    shape(body, Color.Transparent)

    val dip = pose.drop * 0.16f
    val neck = ovalPath(0.18f, 0.28f + dip * 0.6f, 0.44f, 0.58f)
    drawPath(neck, Brush.linearGradient(listOf(P.pigeonNeckGreen, P.pigeonNeckPurple), u(0.18f, 0.3f), u(0.44f, 0.56f)))
    shape(neck, Color.Transparent)
    val head = Offset(w(0.26f), size.height * (0.26f + dip))
    shape(circlePath(head, w(0.12f)), P.pigeonBody)
    val beak = Path().apply {
        moveTo(head.x - w(0.1f), head.y - w(0.01f))
        lineTo(head.x - w(0.2f), head.y + w(0.03f))
        lineTo(head.x - w(0.1f), head.y + w(0.05f))
        close()
    }
    shape(beak, P.beak)
    drawCircle(P.cere, w(0.022f), Offset(head.x - w(0.1f), head.y))
    drawCircle(P.pigeonEye, w(0.03f), Offset(head.x - w(0.03f), head.y - w(0.02f)))
    drawCircle(P.pupil, w(0.015f), Offset(head.x - w(0.035f), head.y - w(0.02f)))
}

/** Cucaracha vista desde arriba caminando a la derecha; [EggPose.step] y [EggPose.wave] mueven patas y antenas. */
internal fun DrawScope.drawCockroach(pose: EggPose) {
    listOf(0.36f, 0.5f, 0.64f).forEachIndexed { i, x ->
        listOf(-1f, 1f).forEach { side ->
            val phase = swing(pose.step, (i + if (side > 0) 0.5f else 0f) * 0.5f) * 0.05f
            val path = Path().apply {
                moveTo(w(x), size.height * (0.5f + side * 0.12f))
                lineTo(w(x - 0.04f + phase), size.height * (0.5f + side * 0.3f))
                lineTo(w(x - 0.1f + phase), size.height * (0.5f + side * 0.42f))
            }
            limb(path, P.roachShade, w(0.022f))
        }
    }
    listOf(-1f, 1f).forEach { side ->
        val tip = u(1f, 0.5f + side * (0.36f + (pose.wave - 0.5f) * 0.1f))
        val antenna = Path().apply {
            moveTo(w(0.84f), size.height * (0.5f + side * 0.04f))
            quadraticTo(w(0.95f), size.height * (0.5f + side * 0.08f), tip.x, tip.y)
        }
        limb(antenna, P.roachShade, w(0.012f))
    }
    val body = ovalPath(0.22f, 0.3f, 0.8f, 0.7f)
    drawPath(body, Brush.horizontalGradient(listOf(P.roachShade, P.roach), startX = w(0.22f), endX = w(0.8f)))
    clipPath(body) { oval(P.roachShine, 0.4f, 0.36f, 0.66f, 0.46f, outline = false) }
    shape(body, Color.Transparent)
    line(P.roachShade, u(0.26f, 0.5f), u(0.72f, 0.5f), w(0.015f))
    oval(P.roachShade, 0.74f, 0.38f, 0.88f, 0.62f)
}

/** Cablecito pelado que entra por la izquierda; [EggPose.glow] dibuja la chispa. */
internal fun DrawScope.drawWire(pose: EggPose) {
    val cable = Path().apply {
        moveTo(0f, size.height * 0.72f)
        cubicTo(w(0.25f), size.height * 0.78f, w(0.38f), size.height * 0.42f, w(0.6f), size.height * 0.5f)
    }
    limb(cable, P.cable, size.height * 0.15f)
    val shine = Path().apply {
        moveTo(w(0.05f), size.height * 0.68f)
        cubicTo(w(0.25f), size.height * 0.72f, w(0.36f), size.height * 0.42f, w(0.56f), size.height * 0.46f)
    }
    drawPath(shine, P.cableShine, style = androidx.compose.ui.graphics.drawscope.Stroke(width = size.height * 0.03f))
    oval(P.cable, 0.56f, 0.4f, 0.66f, 0.6f)
    val tip = u(0.63f, 0.5f)
    listOf(-0.16f, 0f, 0.16f).forEach { dy ->
        val strand = Path().apply {
            moveTo(tip.x, tip.y)
            quadraticTo(w(0.74f), size.height * (0.5f + dy * 0.4f), w(0.84f), size.height * (0.5f + dy))
        }
        limb(strand, P.copper, size.height * 0.035f)
        drawPath(strand, P.copperShine, style = androidx.compose.ui.graphics.drawscope.Stroke(width = size.height * 0.012f))
    }
    if (pose.glow > 0f) {
        val center = u(0.9f, 0.48f)
        val radius = size.height * 0.22f * pose.glow
        drawCircle(P.spark.copy(alpha = 0.35f * pose.glow), radius * 1.3f, center)
        rotate(pose.spin * 90f, center) {
            listOf(0f, 45f, 90f, 135f).forEach { degrees ->
                rotate(degrees, center) {
                    line(P.spark, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), size.height * 0.035f)
                }
            }
        }
    }
}
