package com.adviento.calendario.ui.screens.platformer.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.domain.platformer.CheckpointView
import com.adviento.calendario.domain.platformer.EffectKind
import com.adviento.calendario.domain.platformer.EffectView
import com.adviento.calendario.domain.platformer.EnemyState
import com.adviento.calendario.domain.platformer.EnemyView
import com.adviento.calendario.domain.platformer.PlatformerScene
import com.adviento.calendario.domain.platformer.PlatformerTuning
import com.adviento.calendario.domain.platformer.SwitchColor
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import com.adviento.calendario.ui.components.game16.StripArt
import com.adviento.calendario.ui.components.game16.drawCoinFrame
import com.adviento.calendario.ui.components.game16.drawCoinIcon

// Objetos del juego con sus imágenes (tiras de game16/objects). Si falta una, se usa el dibujo vectorial.
// Todo en px: [u] es un bloque.

/** Dibuja el cuadro [frame] de [strip] en el rectángulo dado (todo el cuadro, no solo el dibujo). */
private fun DrawScope.drawFrame(
    strip: StripArt,
    frame: Int,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    alpha: Float = 1f,
    mirror: Boolean = false,
) {
    val f = frame.coerceIn(0, strip.frames - 1)
    val l = floor(left).toInt()
    val t = floor(top).toInt()
    val r = ceil(left + width).toInt()
    val b = ceil(top + height).toInt()
    val draw = {
        drawImage(
            image = strip.bitmap,
            srcOffset = IntOffset(f * strip.frameWidth, 0),
            srcSize = IntSize(strip.frameWidth, strip.frameHeight),
            dstOffset = IntOffset(l, t),
            dstSize = IntSize((r - l).coerceAtLeast(1), (b - t).coerceAtLeast(1)),
            alpha = alpha,
            filterQuality = FilterQuality.Medium,
        )
    }
    if (mirror) scale(-1f, 1f, pivot = Offset((l + r) / 2f, (t + b) / 2f)) { draw() } else draw()
}

/**
 * Dibuja el cuadro [frame] escalado para que el dibujo del primer cuadro mida [width] de ancho y
 * [height] de alto (si es `null`, mantiene la proporción), centrado en [centerX] y apoyado en [bottom].
 */
private fun DrawScope.drawFitted(
    strip: StripArt,
    frame: Int,
    centerX: Float,
    bottom: Float,
    width: Float,
    height: Float? = null,
    alpha: Float = 1f,
    mirror: Boolean = false,
) {
    val sx = width / strip.boxWidth
    val sy = height?.let { it / strip.boxHeight } ?: sx
    val boxCenter = strip.boxLeft + strip.boxWidth / 2f
    val boxBottom = strip.boxTop + strip.boxHeight
    // Al espejar, el centro del dibujo queda del otro lado del cuadro.
    val anchorX = if (mirror) strip.frameWidth - boxCenter else boxCenter
    drawFrame(
        strip, frame,
        left = centerX - anchorX * sx, top = bottom - boxBottom * sy,
        width = strip.frameWidth * sx, height = strip.frameHeight * sy,
        alpha = alpha, mirror = mirror,
    )
}

/** Ancho de la frágil en bloques: sale un poco de su celda para que en una torre casi no queden huecos. */
private const val FRAGILE_WIDTH = 1.28f

private fun loop(time: Float, fps: Float, frames: Int) = ((time * fps).toInt()).mod(frames)

private fun crateName(scene: PlatformerScene) = when (scene) {
    PlatformerScene.Yard -> "crate_snow"
    PlatformerScene.Warehouse -> "crate_box"
    PlatformerScene.Rooftops -> "crate_wood"
}

fun DrawScope.drawCrateArt(objects: Map<String, StripArt>, scene: PlatformerScene, l: Float, t: Float, u: Float) {
    val strip = objects[crateName(scene)] ?: return drawCrate(l, t, u)
    drawFitted(strip, 0, l + u / 2, t + u, u * 1.02f, u * 1.02f)
}

fun DrawScope.drawFragileArt(objects: Map<String, StripArt>, l: Float, t: Float, u: Float, breakTime: Float?) {
    val strip = objects["fragile"] ?: return drawFragile(l, t, u, breakTime)
    val frame = breakTime?.let { 1 + (it / PlatformerTuning.BREAK_TIME * (strip.frames - 1)).toInt() } ?: 0
    // Con su proporción (es más ancha que alta): estirada a un cuadrado se veía angosta.
    drawFitted(strip, frame, l + u / 2, t + u, u * FRAGILE_WIDTH)
}

fun DrawScope.drawButtonArt(objects: Map<String, StripArt>, l: Float, t: Float, u: Float, color: SwitchColor, pressed: Boolean) {
    val name = when (color) {
        SwitchColor.Red -> "button_red"
        SwitchColor.Blue -> "button_blue"
        SwitchColor.Yellow -> "button_yellow"
    }
    val strip = objects[name] ?: return drawSwitchButton(l, t, u, color, pressed)
    drawFitted(strip, if (pressed) 1 else 0, l + u / 2, t + u, u * 0.95f)
}

/** Persiana de 1 × 3 bloques ([t] es el borde de arriba); la lamparita de arriba lleva el color de su botón. */
fun DrawScope.drawDoorArt(objects: Map<String, StripArt>, l: Float, t: Float, u: Float, color: SwitchColor, openness: Float) {
    val strip = objects["door"] ?: return drawShutterDoor(l, t, u, color, openness)
    val frame = (openness * (strip.frames - 1)).roundToInt()
    drawFitted(strip, frame, l + u / 2, t + 3 * u, u * 1.3f, u * 3f)
    val bulb = Offset(l + u / 2, t + u * 0.06f)
    drawCircle(color.tint, u * (0.16f + 0.06f * openness), bulb, alpha = 0.35f + 0.4f * openness)
    drawCircle(color.tint, u * 0.09f, bulb)
}

/** La meta (2 × 2): brilla quieta y, al llegar, se abre. */
fun DrawScope.drawGoalArt(objects: Map<String, StripArt>, l: Float, t: Float, u: Float, time: Float, wonTime: Float?) {
    val strip = objects["goal"] ?: return drawGoalBox(l, t, u, time, wonTime)
    val frame = if (wonTime == null) loop(time, 5f, 4) else 4 + (wonTime / 0.25f).toInt().coerceAtMost(3)
    drawFitted(strip, frame, l + u, t + 2 * u, u * 1.9f)
}

fun DrawScope.drawCheckpointArt(objects: Map<String, StripArt>, cp: CheckpointView, l: Float, bottom: Float, u: Float, time: Float) {
    val strip = objects["checkpoint"] ?: return drawCheckpoint(l, bottom, u, cp.active, time)
    val frame = if (cp.active) 1 + loop(time, 6f, strip.frames - 1) else 0
    drawFitted(strip, frame, l + u / 2, bottom, u * 0.62f)
}

/** La Pelusa: camina, aturdida o deshaciéndose. Las hojas miran a la derecha. */
fun DrawScope.drawPelusaArt(objects: Map<String, StripArt>, e: EnemyView, l: Float, t: Float, size: Float, time: Float) {
    val (name, frame, widthFactor) = when (e.state) {
        EnemyState.Walking -> Triple("pelusa_walk", loop(time, 10f, 8), 1.35f)
        EnemyState.Stunned -> Triple("pelusa_stunned", loop(e.stateTime, 8f, 4), 1.75f)
        EnemyState.Vanishing -> Triple(
            "pelusa_vanish", (e.stateTime / PlatformerTuning.VANISH_TIME * 6).toInt().coerceAtMost(5), 1.6f,
        )
        EnemyState.Gone -> return
    }
    val strip = objects[name] ?: return drawPelusa(l, t, size, e.facingRight, e.state, e.stateTime, time)
    drawFitted(strip, frame, l + size / 2, t + size, size * widthFactor, mirror = !e.facingRight)
}

fun DrawScope.drawEffectArt(objects: Map<String, StripArt>, effect: EffectView, cx: Float, cy: Float, u: Float, time: Float) {
    val (name, width) = when (effect.kind) {
        EffectKind.Jump -> "fx_jump" to u * 1.3f
        EffectKind.Land -> "fx_land" to u * 1.2f
        EffectKind.Hit -> "fx_hit" to u * 0.9f
        EffectKind.Sparkle -> "fx_sparkle" to u * 0.8f
    }
    val strip = objects[name] ?: return
    val p = ((time - effect.startedAt) / PlatformerTuning.EFFECT_TIME).coerceIn(0f, 0.999f)
    val frame = (p * strip.frames).toInt()
    val dust = effect.kind == EffectKind.Jump || effect.kind == EffectKind.Land
    // El polvo se apoya en el piso; el golpe y el brillo van centrados.
    val bottom = if (dust) cy else cy + width * strip.boxHeight / strip.boxWidth / 2
    drawFitted(strip, frame, cx, bottom, width)
}

/** Corazón del contador: lleno o vacío (cuadros 0 y 1 de la tira). */
fun DrawScope.drawHeartArt(objects: Map<String, StripArt>, center: Offset, size: Float, full: Boolean) {
    val strip = objects["heart"] ?: return drawHeart(center, size, full)
    drawFitted(strip, if (full) 0 else 1, center.x, center.y + size / 2, size * 1.1f, size)
}

/** Segundos que dura la moneda subiendo y desvaneciéndose después de agarrarla. */
private const val COIN_POP = 0.5f
private const val COIN_FPS = 9f

/** Moneda que gira en su celda ([l], [t]); al agarrarla sube y se desvanece. */
fun DrawScope.drawCoin(image: ImageBitmap?, l: Float, t: Float, u: Float, time: Float, collectedAt: Float?, reducedMotion: Boolean) {
    val since = collectedAt?.let { time - it }
    if (since != null && since > COIN_POP) return
    val p = since?.let { it / COIN_POP } ?: 0f
    val bob = if (reducedMotion || since != null) 0f else sin(time * 3f) * u * 0.05f
    val center = Offset(l + u / 2, t + u / 2 + bob - p * u * 0.8f)
    if (image == null) {
        drawCoinIcon(null, center, u * 0.64f, full = true)
        return
    }
    // Cada moneda arranca en otro cuadro según su lugar: no giran todas igual.
    val frame = if (reducedMotion) 0 else (time * COIN_FPS + l / u * 0.7f).toInt()
    drawCoinFrame(image, frame, center, u * 0.72f, alpha = 1f - p)
}
