package com.adviento.calendario.ui.screens.platformer.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.domain.platformer.PlatformerTuning
import com.adviento.calendario.domain.platformer.Pose
import kotlin.math.roundToInt

/** Alto del dibujo parado, en bloques (el cuerpo que choca es un poco más chico). */
val PlatformerCharacter.artHeight: Float
    get() = when (this) {
        PlatformerCharacter.Dai -> 1.9f
        PlatformerCharacter.Luca -> 1.95f
        PlatformerCharacter.Pistacho -> 0.85f
        PlatformerCharacter.Almendra -> 1.05f
    }

/** Qué cuadro de la tira toca según la pose, el tiempo en ella y la velocidad vertical. */
fun frameFor(pose: Pose, poseTime: Float, vy: Float, frames: Int): Int {
    fun loop(fps: Float) = (poseTime * fps).toInt() % frames
    fun once(duration: Float) = ((poseTime / duration) * frames).toInt().coerceIn(0, frames - 1)
    return when (pose) {
        Pose.Idle -> loop(7f)
        Pose.Walk -> loop(13f)
        Pose.Push -> loop(9f)
        Pose.Wait -> loop(6f)
        Pose.Attack -> once(PlatformerTuning.ATTACK_TIME)
        Pose.Hurt -> once(PlatformerTuning.HURT_TIME)
        // El festejo se hace una vez y queda en el último cuadro.
        Pose.Win -> once(1.1f)
        // Cuadros del salto: 2 despegue, 3 subiendo, 4 arriba, 5 bajando, 6 cayendo.
        Pose.Jump -> when {
            vy < -9f -> 2
            vy < -2.5f -> 3
            vy < 2.5f -> 4
            vy < 9f -> 5
            else -> 6
        }.coerceAtMost(frames - 1)
    }
}

/**
 * Dibuja al personaje con el centro del cuerpo en [centerX] y los pies en [bottomY] (px).
 * [unit] es el tamaño de un bloque en px; todas las tiras usan la escala de la de "quieto".
 */
fun DrawScope.drawCharacter(
    art: CharacterArt,
    character: PlatformerCharacter,
    pose: Pose,
    poseTime: Float,
    vy: Float,
    centerX: Float,
    bottomY: Float,
    unit: Float,
    facingRight: Boolean,
    alpha: Float = 1f,
) {
    val idle = art.idle ?: return
    val anim = art.anims[pose] ?: idle
    val pxScale = character.artHeight * unit / (idle.frameHeight - 2 * idle.bottomPad)
    val frame = frameFor(pose, poseTime, vy, anim.frames)
    val width = anim.frameWidth * pxScale
    val height = anim.frameHeight * pxScale
    val left = centerX - anim.centerX * pxScale
    val top = bottomY - (anim.frameHeight - anim.bottomPad) * pxScale
    scale(scaleX = if (facingRight) 1f else -1f, scaleY = 1f, pivot = Offset(centerX, top + height / 2)) {
        drawImage(
            image = anim.bitmap,
            srcOffset = IntOffset(frame * anim.frameWidth, 0),
            srcSize = IntSize(anim.frameWidth, anim.frameHeight),
            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
            dstSize = IntSize(width.roundToInt(), height.roundToInt()),
            alpha = alpha,
            filterQuality = FilterQuality.Medium,
        )
    }
}
