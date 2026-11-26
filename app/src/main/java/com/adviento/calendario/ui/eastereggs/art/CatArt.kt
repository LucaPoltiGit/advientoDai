package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import com.adviento.calendario.ui.theme.EggPalette as P

internal data class CatColors(
    val fur: Color,
    val shade: Color,
    val eye: Color,
    /** Manchas (cabeza, lomo y cola); nulo si es de un solo color. */
    val patch: Color? = null,
    /** Hocico, pecho y patitas; nulo si son del mismo color que el pelo. */
    val light: Color? = null,
    val whisker: Color = P.ink.copy(alpha = 0.55f),
)

internal val Almendra = CatColors(P.white, P.grayLight, P.catEye, patch = P.almendra, light = P.white)
internal val Pistacho = CatColors(P.pistacho, P.pistachoShade, P.pistachoEye, whisker = P.white.copy(alpha = 0.8f))
internal val GrayCat = CatColors(P.gray, P.grayShade, P.catEye, light = P.grayLight)
internal val Uiiai = CatColors(P.uiiai, P.uiiaiShade, P.uiiaiEye, light = P.white)

/** Gato de perfil mirando a la derecha. [EggPose.step] mueve las patas; [EggPose.drop] baja la cabeza. */
internal fun DrawScope.drawSideCat(c: CatColors, pose: EggPose) {
    val legWidth = w(0.065f)
    fun leg(x: Float, phase: Float, color: Color) {
        val reach = swing(pose.step, phase) * 0.05f
        limb(linePath(u(x, 0.6f), u(x + reach, 0.9f)), color, legWidth)
    }
    leg(0.27f, 0.5f, c.shade)
    leg(0.62f, 0f, c.shade)

    val tailTip = u(0.06f + (pose.wave - 0.5f) * 0.08f, 0.12f + pose.drop * 0.3f)
    val tail = Path().apply {
        moveTo(w(0.2f), size.height * 0.5f)
        cubicTo(w(0.06f), size.height * 0.48f, w(0.02f), size.height * 0.3f, tailTip.x, tailTip.y)
    }
    limb(tail, c.patch ?: c.fur, w(0.055f))

    val body = ovalPath(0.15f, 0.36f, 0.8f, 0.74f)
    drawPath(body, c.fur)
    clipPath(body) {
        c.patch?.let { oval(it, 0.15f, 0.3f, 0.62f, 0.56f, outline = false) }
        c.light?.let { oval(it, 0.32f, 0.58f, 0.7f, 0.8f, outline = false) }
    }
    shape(body, Color.Transparent)

    leg(0.34f, 0f, c.light ?: c.fur)
    leg(0.69f, 0.5f, c.light ?: c.fur)

    val head = Offset(w(0.77f), size.height * (0.34f + pose.drop * 0.16f))
    drawCatHeadSide(c, head, w(0.15f), pose)
}

private fun DrawScope.drawCatHeadSide(c: CatColors, center: Offset, r: Float, pose: EggPose) {
    val earBack = roundedTriangle(
        Offset(center.x - r * 0.9f, center.y - r * 0.3f),
        Offset(center.x - r * 0.7f, center.y - r * 1.35f),
        Offset(center.x - r * 0.05f, center.y - r * 0.85f),
    )
    val earFront = roundedTriangle(
        Offset(center.x + r * 0.05f, center.y - r * 0.9f),
        Offset(center.x + r * 0.7f, center.y - r * 1.4f),
        Offset(center.x + r * 0.9f, center.y - r * 0.35f),
    )
    shape(earBack, c.patch ?: c.fur)
    shape(earFront, c.patch ?: c.fur)
    drawPath(
        roundedTriangle(
            Offset(center.x + r * 0.25f, center.y - r * 0.85f),
            Offset(center.x + r * 0.66f, center.y - r * 1.2f),
            Offset(center.x + r * 0.75f, center.y - r * 0.45f),
        ),
        P.innerEar,
    )
    val head = circlePath(center, r)
    drawPath(head, c.fur)
    clipPath(head) {
        c.patch?.let { drawRect(it, topLeft = Offset(center.x - r, center.y - r), size = sizeOf(1f, 0f).copy(width = r * 2, height = r * 0.95f)) }
        c.light?.let { drawOval(it, topLeft = Offset(center.x + r * 0.1f, center.y + r * 0.05f), size = sizeOf(0f, 0f).copy(width = r * 1.1f, height = r * 0.9f)) }
    }
    shape(head, Color.Transparent)

    val eye = Offset(center.x + r * 0.42f, center.y - r * 0.12f)
    val sad = pose.drop > 0.6f
    val open = (1f - pose.blink) * if (sad) 0.55f else 1f
    drawOval(c.eye, topLeft = Offset(eye.x - r * 0.2f, eye.y - r * 0.24f * open), size = sizeOf(0f, 0f).copy(width = r * 0.4f, height = r * 0.48f * open))
    if (open > 0.2f) {
        drawOval(P.pupil, topLeft = Offset(eye.x - r * 0.07f, eye.y - r * 0.22f * open), size = sizeOf(0f, 0f).copy(width = r * 0.16f, height = r * 0.44f * open))
        drawCircle(P.white, r * 0.06f, Offset(eye.x + r * 0.05f, eye.y - r * 0.1f * open))
    }
    drawCircle(P.blush, r * 0.2f, Offset(center.x + r * 0.35f, center.y + r * 0.42f))
    drawPath(
        Path().apply {
            moveTo(center.x + r * 0.86f, center.y + r * 0.12f)
            lineTo(center.x + r * 1.02f, center.y + r * 0.1f)
            lineTo(center.x + r * 0.95f, center.y + r * 0.26f)
            close()
        },
        P.nose,
    )
    listOf(0.18f, 0.36f).forEach { dy ->
        line(c.whisker, Offset(center.x + r * 0.7f, center.y + r * (0.3f + dy * 0.4f)), Offset(center.x + r * 1.5f, center.y + r * (0.18f + dy)), r * 0.05f)
    }
}

/** Cara de frente: la usan Pistacho asomado y el gatito uiiai. */
internal fun DrawScope.drawCatFace(c: CatColors, center: Offset, r: Float, pose: EggPose, stripes: Boolean = false) {
    listOf(-1f, 1f).forEach { side ->
        val ear = roundedTriangle(
            Offset(center.x + side * r * 0.95f, center.y - r * 0.15f),
            Offset(center.x + side * r * 0.78f, center.y - r * 1.35f),
            Offset(center.x + side * r * 0.12f, center.y - r * 0.85f),
        )
        shape(ear, c.fur)
        drawPath(
            roundedTriangle(
                Offset(center.x + side * r * 0.78f, center.y - r * 0.35f),
                Offset(center.x + side * r * 0.72f, center.y - r * 1.12f),
                Offset(center.x + side * r * 0.32f, center.y - r * 0.82f),
            ),
            P.innerEar,
        )
    }
    val head = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(Offset(center.x, center.y + r * 0.05f), r))
        addOval(androidx.compose.ui.geometry.Rect(Offset(center.x - r * 0.72f, center.y + r * 0.42f), r * 0.38f))
        addOval(androidx.compose.ui.geometry.Rect(Offset(center.x + r * 0.72f, center.y + r * 0.42f), r * 0.38f))
    }
    drawPath(head, c.fur)
    clipPath(head) {
        c.light?.let { drawOval(it, topLeft = Offset(center.x - r * 0.55f, center.y + r * 0.2f), size = sizeOf(0f, 0f).copy(width = r * 1.1f, height = r * 1f)) }
    }
    if (stripes) {
        listOf(-0.25f, 0f, 0.25f).forEach { dx ->
            line(c.shade, Offset(center.x + r * dx, center.y - r * 0.85f), Offset(center.x + r * dx * 0.8f, center.y - r * 0.55f), r * 0.09f)
        }
    }
    shape(head, Color.Transparent)

    val open = 1f - pose.blink
    listOf(-1f, 1f).forEach { side ->
        val eye = Offset(center.x + side * r * 0.4f, center.y - r * 0.05f)
        if (open < 0.2f) {
            line(P.ink, Offset(eye.x - r * 0.16f, eye.y), Offset(eye.x + r * 0.16f, eye.y), r * 0.06f)
        } else {
            drawOval(c.eye, topLeft = Offset(eye.x - r * 0.2f, eye.y - r * 0.24f * open), size = sizeOf(0f, 0f).copy(width = r * 0.4f, height = r * 0.48f * open))
            drawOval(P.pupil, topLeft = Offset(eye.x - r * 0.12f, eye.y - r * 0.2f * open), size = sizeOf(0f, 0f).copy(width = r * 0.24f, height = r * 0.4f * open))
            drawCircle(P.white, r * 0.07f, Offset(eye.x + r * 0.06f, eye.y - r * 0.1f * open))
        }
        drawCircle(P.blush, r * 0.16f, Offset(center.x + side * r * 0.62f, center.y + r * 0.35f))
        listOf(0.2f, 0.38f).forEach { dy ->
            line(c.whisker, Offset(center.x + side * r * 0.45f, center.y + r * (0.3f + dy * 0.3f)), Offset(center.x + side * r * 1.25f, center.y + r * (0.15f + dy)), r * 0.04f)
        }
    }
    drawPath(
        Path().apply {
            moveTo(center.x - r * 0.1f, center.y + r * 0.2f)
            lineTo(center.x + r * 0.1f, center.y + r * 0.2f)
            lineTo(center.x, center.y + r * 0.32f)
            close()
        },
        P.nose,
    )
    if (pose.mouth > 0.05f) {
        val h = r * 0.34f * pose.mouth
        drawOval(P.mouth, topLeft = Offset(center.x - r * 0.15f, center.y + r * 0.36f), size = sizeOf(0f, 0f).copy(width = r * 0.3f, height = h))
        drawOval(P.tongue, topLeft = Offset(center.x - r * 0.09f, center.y + r * 0.36f + h * 0.5f), size = sizeOf(0f, 0f).copy(width = r * 0.18f, height = h * 0.45f))
    } else {
        val mouth = Path().apply {
            moveTo(center.x - r * 0.16f, center.y + r * 0.4f)
            quadraticTo(center.x - r * 0.08f, center.y + r * 0.48f, center.x, center.y + r * 0.34f)
            quadraticTo(center.x + r * 0.08f, center.y + r * 0.48f, center.x + r * 0.16f, center.y + r * 0.4f)
        }
        drawPath(mouth, P.ink, style = androidx.compose.ui.graphics.drawscope.Stroke(width = r * 0.05f))
    }
}

/** Pistacho asomado desde el borde derecho: cabeza, una patita y el lomo saliendo de pantalla. */
internal fun DrawScope.drawPeekingCat(pose: EggPose) {
    oval(Pistacho.fur, 0.45f, 0.55f, 1.35f, 1.15f)
    drawCatFace(Pistacho, u(0.44f, 0.5f), w(0.3f), pose)
    oval(Pistacho.fur, 0.12f, 0.84f, 0.36f, 1f)
}

/** Gatito uiiai sentado de frente; [EggPose.mouth] abre la boca en "O". */
internal fun DrawScope.drawUiiaiCat(pose: EggPose) {
    val tail = Path().apply {
        moveTo(w(0.66f), size.height * 0.92f)
        cubicTo(w(0.98f), size.height * 0.95f, w(0.98f), size.height * 0.6f, w(0.84f), size.height * (0.5f + (pose.wave - 0.5f) * 0.1f))
    }
    limb(tail, Uiiai.fur, w(0.07f))
    val body = Path().apply {
        moveTo(w(0.5f), size.height * 0.42f)
        cubicTo(w(0.8f), size.height * 0.45f, w(0.82f), size.height * 1f, w(0.5f), size.height * 0.98f)
        cubicTo(w(0.18f), size.height * 1f, w(0.2f), size.height * 0.45f, w(0.5f), size.height * 0.42f)
        close()
    }
    drawPath(body, Uiiai.fur)
    clipPath(body) { oval(P.white, 0.36f, 0.55f, 0.64f, 1f, outline = false) }
    shape(body, Color.Transparent)
    oval(P.white, 0.3f, 0.88f, 0.46f, 1f)
    oval(P.white, 0.54f, 0.88f, 0.7f, 1f)
    drawCatFace(Uiiai, u(0.5f, 0.36f), w(0.26f), pose, stripes = true)
}
