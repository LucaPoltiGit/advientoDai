package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.adviento.calendario.ui.theme.EggPalette
import kotlin.math.PI
import kotlin.math.sin

/** Herramientas de dibujo en coordenadas relativas (0..1) del lienzo. */
internal fun DrawScope.u(x: Float, y: Float) = Offset(size.width * x, size.height * y)

internal fun DrawScope.w(x: Float) = size.width * x

internal fun DrawScope.outlineWidth() = size.minDimension * 0.022f

internal fun DrawScope.ovalPath(left: Float, top: Float, right: Float, bottom: Float) = Path().apply {
    addOval(Rect(u(left, top), u(right, bottom)))
}

internal fun DrawScope.circlePath(center: Offset, radius: Float) = Path().apply { addOval(Rect(center, radius)) }

/** Relleno con contorno suave: da el aspecto de ilustración. */
internal fun DrawScope.shape(path: Path, fill: Color, outline: Color = EggPalette.ink) {
    drawPath(path, fill)
    drawPath(path, outline, style = Stroke(width = outlineWidth(), join = StrokeJoin.Round, cap = StrokeCap.Round))
}

internal fun DrawScope.oval(fill: Color, left: Float, top: Float, right: Float, bottom: Float, outline: Boolean = true) {
    val path = ovalPath(left, top, right, bottom)
    if (outline) shape(path, fill) else drawPath(path, fill)
}

/** Trazo grueso con borde: patas, colas, bastón. */
internal fun DrawScope.limb(path: Path, color: Color, width: Float) {
    drawPath(path, EggPalette.ink, style = Stroke(width = width + outlineWidth() * 2, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

internal fun DrawScope.line(color: Color, from: Offset, to: Offset, width: Float) =
    drawLine(color, from, to, strokeWidth = width, cap = StrokeCap.Round)

internal fun linePath(from: Offset, to: Offset) = Path().apply {
    moveTo(from.x, from.y)
    lineTo(to.x, to.y)
}

internal fun DrawScope.roundedTriangle(a: Offset, tip: Offset, b: Offset) = Path().apply {
    moveTo(a.x, a.y)
    quadraticTo(tip.x - (b.x - a.x) * 0.08f, tip.y, tip.x, tip.y)
    quadraticTo(tip.x + (b.x - a.x) * 0.08f, tip.y, b.x, b.y)
    close()
}

/** Oscilación de -1 a 1 para un valor de fase de 0 a 1. */
internal fun swing(phase: Float, offset: Float = 0f) = sin((phase + offset) * 2 * PI).toFloat()

internal fun DrawScope.sizeOf(widthFraction: Float, heightFraction: Float) =
    Size(size.width * widthFraction, size.height * heightFraction)
