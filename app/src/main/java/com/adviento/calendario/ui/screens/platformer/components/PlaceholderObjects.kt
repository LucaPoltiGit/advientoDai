package com.adviento.calendario.ui.screens.platformer.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.adviento.calendario.domain.platformer.EnemyState
import com.adviento.calendario.domain.platformer.PlatformerTuning
import com.adviento.calendario.domain.platformer.SwitchColor
import com.adviento.calendario.ui.theme.PlatformerColors as C
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Objetos dibujados en vectores hasta que lleguen sus imágenes. Todo en px: [l]/[t] esquina, [u] un bloque.

val SwitchColor.tint: Color
    get() = when (this) {
        SwitchColor.Red -> C.red
        SwitchColor.Blue -> C.blue
        SwitchColor.Yellow -> C.yellow
    }

private fun DrawScope.outlinedRect(color: Color, l: Float, t: Float, w: Float, h: Float, u: Float, radius: Float = 0.06f) {
    drawRoundRect(color, Offset(l, t), Size(w, h), CornerRadius(u * radius))
    drawRoundRect(C.ink, Offset(l, t), Size(w, h), CornerRadius(u * radius), style = Stroke(u * 0.04f))
}

fun DrawScope.drawCrate(l: Float, t: Float, u: Float) {
    outlinedRect(C.wood, l, t, u, u, u)
    val inset = u * 0.12f
    drawRect(C.woodLight, Offset(l + inset, t + inset), Size(u - 2 * inset, u - 2 * inset))
    val stroke = u * 0.09f
    drawLine(C.woodDark, Offset(l + inset, t + inset), Offset(l + u - inset, t + u - inset), stroke)
    drawLine(C.woodDark, Offset(l + u - inset, t + inset), Offset(l + inset, t + u - inset), stroke)
    drawRoundRect(C.ink, Offset(l + inset, t + inset), Size(u - 2 * inset, u - 2 * inset), style = Stroke(u * 0.03f))
}

fun DrawScope.drawFragile(l: Float, t: Float, u: Float, breakTime: Float?) {
    if (breakTime == null) {
        outlinedRect(C.cardboard, l + u * 0.04f, t + u * 0.04f, u * 0.92f, u * 0.96f, u)
        drawLine(C.tape, Offset(l + u * 0.5f, t + u * 0.06f), Offset(l + u * 0.5f, t + u * 0.98f), u * 0.12f)
        drawLine(C.tape, Offset(l + u * 0.06f, t + u * 0.5f), Offset(l + u * 0.94f, t + u * 0.5f), u * 0.12f)
        // Copita rota: el símbolo de frágil.
        val cx = l + u * 0.25f
        val cy = t + u * 0.25f
        drawLine(C.ink, Offset(cx, cy - u * 0.08f), Offset(cx, cy + u * 0.08f), u * 0.03f)
        drawLine(C.ink, Offset(cx - u * 0.07f, cy - u * 0.1f), Offset(cx + u * 0.07f, cy - u * 0.1f), u * 0.03f)
        return
    }
    // Se rompe: pedazos que salen volando y se desvanecen.
    val p = (breakTime / PlatformerTuning.BREAK_TIME).coerceIn(0f, 1f)
    val alpha = 1f - p
    for (i in 0 until 6) {
        val angle = (i / 6f) * 2 * PI.toFloat() + 0.4f
        val dist = u * 0.7f * p
        val px = l + u / 2 + cos(angle) * dist - u * 0.15f
        val py = t + u / 2 + sin(angle) * dist - u * 0.15f + u * 0.8f * p * p
        rotate(degrees = 180f * p * (if (i % 2 == 0) 1 else -1), pivot = Offset(px + u * 0.15f, py + u * 0.15f)) {
            drawRect(if (i % 3 == 0) C.tape else C.cardboard, Offset(px, py), Size(u * 0.3f, u * 0.3f), alpha = alpha)
        }
    }
}

/** Botón en la celda: [l]/[t] es la esquina de la celda. */
fun DrawScope.drawSwitchButton(l: Float, t: Float, u: Float, color: SwitchColor, pressed: Boolean) {
    val floor = t + u
    outlinedRect(C.metal, l + u * 0.08f, floor - u * 0.12f, u * 0.84f, u * 0.12f, u, 0.03f)
    val capHeight = if (pressed) u * 0.06f else u * 0.16f
    val capColor = if (pressed) color.tint else color.tint.copy(alpha = 0.75f)
    if (pressed) drawCircle(color.tint.copy(alpha = 0.3f), u * 0.45f, Offset(l + u / 2, floor - u * 0.12f))
    outlinedRect(capColor, l + u * 0.2f, floor - u * 0.12f - capHeight, u * 0.6f, capHeight, u, 0.05f)
}

/** Puerta de persiana: [t] es el borde de arriba (ocupa 3 bloques). */
fun DrawScope.drawShutterDoor(l: Float, t: Float, u: Float, color: SwitchColor, openness: Float) {
    val h = u * 3f
    val frame = u * 0.12f
    // Persiana: sube y se mete arriba.
    val shutterHeight = (h - frame) * (1f - openness)
    if (shutterHeight > 0f) {
        drawRect(C.metalLight, Offset(l + frame, t + frame), Size(u - 2 * frame, shutterHeight))
        var y = t + frame + u * 0.2f
        while (y < t + frame + shutterHeight) {
            drawLine(C.metal, Offset(l + frame, y), Offset(l + u - frame, y), u * 0.03f)
            y += u * 0.2f
        }
        drawLine(C.ink, Offset(l + frame, t + frame + shutterHeight), Offset(l + u - frame, t + frame + shutterHeight), u * 0.05f)
    }
    drawRect(C.metalDark, Offset(l, t), Size(frame, h))
    drawRect(C.metalDark, Offset(l + u - frame, t), Size(frame, h))
    drawRect(C.metalDark, Offset(l, t), Size(u, frame))
    drawRect(C.ink, Offset(l, t), Size(u, h), style = Stroke(u * 0.04f))
    // Lamparita del color del botón: prendida cuando está abierta.
    val lamp = Offset(l + u / 2, t - u * 0.12f)
    if (openness > 0f) drawCircle(color.tint.copy(alpha = 0.35f), u * 0.24f, lamp)
    drawCircle(if (openness > 0f) color.tint else color.tint.copy(alpha = 0.45f), u * 0.12f, lamp)
    drawCircle(C.ink, u * 0.12f, lamp, style = Stroke(u * 0.03f))
}

/** La Pelusa: [l]/[t] la esquina de su cuerpo de [size] px. */
fun DrawScope.drawPelusa(l: Float, t: Float, size: Float, facingRight: Boolean, state: EnemyState, stateTime: Float, time: Float) {
    val cx = l + size / 2
    val cy = t + size * 0.55f
    val r = size * 0.45f
    when (state) {
        EnemyState.Vanishing -> {
            val p = (stateTime / PlatformerTuning.VANISH_TIME).coerceIn(0f, 1f)
            for (i in 0 until 7) {
                val a = i / 7f * 2 * PI.toFloat()
                drawCircle(C.fluffLight, r * 0.4f * (1 - p * 0.5f), Offset(cx + cos(a) * r * p * 1.4f, cy + sin(a) * r * p * 1.4f), alpha = 1 - p)
            }
            return
        }
        EnemyState.Gone -> return
        else -> Unit
    }
    val stunned = state == EnemyState.Stunned
    val bounce = if (stunned) 0f else kotlin.math.abs(sin(time * 9f)) * size * 0.06f
    val squash = if (stunned) 0.8f else 1f
    scale(1f, squash, pivot = Offset(cx, t + size)) {
        // Patitas.
        val step = if (stunned) 0f else sin(time * 9f) * size * 0.08f
        drawLine(C.ink, Offset(cx - r * 0.35f, cy + r * 0.7f), Offset(cx - r * 0.35f + step, t + size), size * 0.07f)
        drawLine(C.ink, Offset(cx + r * 0.35f, cy + r * 0.7f), Offset(cx + r * 0.35f - step, t + size), size * 0.07f)
        // Cuerpo esponjoso: círculos alrededor.
        val body = Offset(cx, cy - bounce)
        for (i in 0 until 10) {
            val a = i / 10f * 2 * PI.toFloat() + time * 0.5f
            drawCircle(C.fluffDark, r * 0.32f, body + Offset(cos(a) * r * 0.78f, sin(a) * r * 0.78f))
        }
        drawCircle(C.fluff, r * 0.86f, body)
        for (i in 0 until 10) {
            val a = i / 10f * 2 * PI.toFloat() + time * 0.5f
            drawCircle(C.fluff, r * 0.26f, body + Offset(cos(a) * r * 0.74f, sin(a) * r * 0.74f))
        }
        drawCircle(C.fluffLight, r * 0.3f, body + Offset(-r * 0.3f, -r * 0.35f))
        // Ojos.
        val look = if (facingRight) r * 0.15f else -r * 0.15f
        for (side in listOf(-1f, 1f)) {
            val eye = body + Offset(side * r * 0.3f + look, -r * 0.05f)
            drawCircle(C.eye, r * 0.2f, eye)
            drawCircle(C.ink, r * 0.2f, eye, style = Stroke(size * 0.025f))
            if (stunned) {
                drawCircle(C.ink, r * 0.1f, eye, style = Stroke(size * 0.025f))
            } else {
                drawCircle(C.ink, r * 0.09f, eye + Offset(look * 0.4f, r * 0.03f))
                // Cejas enojadas.
                drawLine(
                    C.ink,
                    eye + Offset(-side * r * 0.2f, -r * 0.3f),
                    eye + Offset(side * r * 0.15f, -r * 0.2f),
                    size * 0.04f,
                )
            }
        }
    }
    if (stunned) {
        for (i in 0 until 3) {
            val a = time * 4f + i * 2.1f
            drawStar(Offset(cx + cos(a) * r * 0.8f, t - size * 0.05f + sin(a) * r * 0.2f), size * 0.1f)
        }
    }
}

private fun DrawScope.drawStar(center: Offset, radius: Float) {
    val path = Path()
    for (i in 0 until 10) {
        val a = -PI.toFloat() / 2 + i * PI.toFloat() / 5
        val rr = if (i % 2 == 0) radius else radius * 0.45f
        val p = center + Offset(cos(a) * rr, sin(a) * rr)
        if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
    }
    path.close()
    drawPath(path, C.star)
}

/** Caja de muebles (meta), de 2×2 bloques: [l]/[t] su esquina. [wonTime] la abre. */
fun DrawScope.drawGoalBox(l: Float, t: Float, u: Float, time: Float, wonTime: Float?) {
    val w = u * 2f
    val pulse = if (wonTime == null) 1f + sin(time * 3f) * 0.015f else 1f
    scale(pulse, pulse, pivot = Offset(l + w / 2, t + w)) {
        if (wonTime != null) {
            val glow = (wonTime / 0.6f).coerceIn(0f, 1f)
            drawCircle(C.glow.copy(alpha = 0.45f * glow), u * 1.6f * glow, Offset(l + w / 2, t + u * 0.2f))
        }
        outlinedRect(C.cardboard, l + u * 0.05f, t + u * 0.35f, w - u * 0.1f, w - u * 0.35f, u)
        drawLine(C.cardboardDark, Offset(l + w / 2, t + u * 0.35f), Offset(l + w / 2, t + w), u * 0.14f)
        // Solapas: se abren al ganar.
        val open = ((wonTime ?: 0f) / 0.5f).coerceIn(0f, 1f)
        rotate(-110f * open, pivot = Offset(l + u * 0.05f, t + u * 0.35f)) {
            outlinedRect(C.cardboardDark, l + u * 0.05f, t + u * 0.2f, w / 2 - u * 0.05f, u * 0.16f, u, 0.03f)
        }
        rotate(110f * open, pivot = Offset(l + w - u * 0.05f, t + u * 0.35f)) {
            outlinedRect(C.cardboardDark, l + w / 2, t + u * 0.2f, w / 2 - u * 0.05f, u * 0.16f, u, 0.03f)
        }
        if (wonTime == null) {
            // Moño.
            val knot = Offset(l + w / 2, t + u * 0.25f)
            drawOval(C.bow, Offset(knot.x - u * 0.5f, knot.y - u * 0.22f), Size(u * 0.48f, u * 0.36f))
            drawOval(C.bow, Offset(knot.x + u * 0.02f, knot.y - u * 0.22f), Size(u * 0.48f, u * 0.36f))
            drawCircle(C.bowDark, u * 0.12f, knot)
        }
        // Siluetas de muebles en el costado.
        val sofaTop = t + u * 1.1f
        drawRoundRect(C.cardboardDark, Offset(l + u * 0.3f, sofaTop), Size(u * 0.55f, u * 0.3f), CornerRadius(u * 0.06f))
        drawRoundRect(C.cardboardDark, Offset(l + u * 0.25f, sofaTop + u * 0.18f), Size(u * 0.65f, u * 0.2f), CornerRadius(u * 0.05f))
        drawLine(C.cardboardDark, Offset(l + u * 1.45f, t + u * 0.95f), Offset(l + u * 1.45f, t + u * 1.6f), u * 0.05f)
        drawOval(C.cardboardDark, Offset(l + u * 1.28f, t + u * 0.8f), Size(u * 0.34f, u * 0.22f))
    }
    if (wonTime == null) {
        val sparkle = ((time * 0.7f) % 1f)
        if (sparkle < 0.3f) drawStar(Offset(l + u * (0.3f + sparkle * 4f), t + u * 0.6f), u * 0.12f * (1 - sparkle / 0.3f))
    }
}

/** Farolito de guardado: [l] es la celda y [bottom] el piso. */
fun DrawScope.drawCheckpoint(l: Float, bottom: Float, u: Float, active: Boolean, time: Float) {
    val cx = l + u / 2
    drawLine(C.ink, Offset(cx, bottom), Offset(cx, bottom - u * 1.1f), u * 0.08f)
    val lampTop = bottom - u * 1.5f
    if (active) drawCircle(C.glow.copy(alpha = 0.35f + sin(time * 12f) * 0.05f), u * 0.45f, Offset(cx, lampTop + u * 0.22f))
    outlinedRect(if (active) C.glow else C.lampOff, cx - u * 0.18f, lampTop, u * 0.36f, u * 0.42f, u)
    if (active) {
        val flicker = 1f + sin(time * 17f) * 0.12f
        drawOval(C.lanternFlame, Offset(cx - u * 0.06f, lampTop + u * 0.1f), Size(u * 0.12f, u * 0.2f * flicker))
    }
    drawLine(C.ink, Offset(cx - u * 0.22f, lampTop), Offset(cx + u * 0.22f, lampTop), u * 0.06f)
}

/** Corazón de vidas centrado en [center]. */
fun DrawScope.drawHeart(center: Offset, size: Float, full: Boolean) {
    val path = Path().apply {
        val s = size / 2
        moveTo(center.x, center.y + s * 0.9f)
        cubicTo(center.x - s * 1.4f, center.y - s * 0.1f, center.x - s * 0.7f, center.y - s * 1.2f, center.x, center.y - s * 0.4f)
        cubicTo(center.x + s * 0.7f, center.y - s * 1.2f, center.x + s * 1.4f, center.y - s * 0.1f, center.x, center.y + s * 0.9f)
        close()
    }
    drawPath(path, if (full) C.heart else C.heartEmpty)
    drawPath(path, C.ink, style = Stroke(size * 0.08f))
}

/** Segundos que dura la moneda subiendo y desvaneciéndose después de agarrarla. */
private const val COIN_POP = 0.5f

/**
 * Moneda que gira en su celda ([l], [t]); al agarrarla sube y se desvanece. Provisoria hasta que llegue
 * su hoja de animación.
 */
fun DrawScope.drawCoin(l: Float, t: Float, u: Float, time: Float, collectedAt: Float?, reducedMotion: Boolean) {
    val since = collectedAt?.let { time - it }
    if (since != null && since > COIN_POP) return
    val p = since?.let { it / COIN_POP } ?: 0f
    val bob = if (reducedMotion || since != null) 0f else sin(time * 3f) * u * 0.05f
    val center = Offset(l + u / 2, t + u / 2 + bob - p * u * 0.8f)
    // Girar es achicar el ancho; nunca del todo, para que no desaparezca de canto.
    val spin = if (reducedMotion) 1f else maxOf(0.18f, abs(cos(time * 4f + (l / u) * 0.7f)))
    val r = u * 0.32f
    val alpha = 1f - p
    val size = Size(r * 2 * spin, r * 2)
    val topLeft = Offset(center.x - size.width / 2, center.y - r)
    drawOval(C.coinDark, topLeft, size, alpha = alpha)
    val inner = Size(size.width * 0.74f, size.height * 0.74f)
    drawOval(C.coin, Offset(center.x - inner.width / 2, center.y - inner.height / 2), inner, alpha = alpha)
    drawOval(C.ink, topLeft, size, alpha = alpha, style = Stroke(u * 0.035f))
    if (spin > 0.5f) {
        drawLine(C.coinShine, Offset(center.x - inner.width * 0.18f, center.y - r * 0.4f),
            Offset(center.x - inner.width * 0.18f, center.y + r * 0.2f), u * 0.05f, alpha = alpha)
    }
}

/** Moneda del contador: llena si ya se agarró, si no solo el contorno. */
fun DrawScope.drawCoinIcon(center: Offset, size: Float, full: Boolean) {
    val r = size / 2
    if (full) {
        drawCircle(C.coinDark, r, center)
        drawCircle(C.coin, r * 0.74f, center)
    } else {
        drawCircle(C.coinEmpty, r, center)
    }
    drawCircle(C.ink, r, center, style = Stroke(size * 0.08f))
}
