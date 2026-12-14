package com.adviento.calendario.ui.screens.house.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import com.adviento.calendario.domain.house.ResidentBubble
import com.adviento.calendario.domain.house.ResidentPose
import com.adviento.calendario.domain.house.ResidentSnapshot
import com.adviento.calendario.domain.platformer.Pose
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.Resident
import com.adviento.calendario.ui.components.game16.CharacterArt
import com.adviento.calendario.ui.components.game16.artHeight
import com.adviento.calendario.ui.components.game16.drawCharacter
import com.adviento.calendario.ui.theme.HouseColors

/**
 * Tamaño de los habitantes respecto del juego: un bloque del juego mide esto en celdas de la casa. Los
 * gatos, un poco más chicos que en el juego (allá se agrandan para que se los vea saltar).
 */
private val Resident.scale: Float get() = if (isCat) 0.75f else 0.95f

/** Las poses del juego que hacen falta en la casa. */
val residentPoses = setOf(Pose.Idle, Pose.Walk, Pose.Wait)

/** Dónde pisa el habitante en pantalla (el centro de los pies). */
fun RoomGeometry.feetOf(resident: ResidentSnapshot) =
    Offset(left + resident.x * cell, floorTop + (resident.y + 0.3f) * rowHeight)

/** Rectángulo que ocupa el dibujo del habitante (para tocarlo), con un mínimo cómodo para el dedo. */
fun RoomGeometry.residentBounds(resident: ResidentSnapshot): Rect {
    val feet = feetOf(resident)
    val height = (resident.resident.character.artHeight * cell * resident.resident.scale).coerceAtLeast(cell * 0.75f)
    val width = (height * 0.55f).coerceAtLeast(cell * 0.75f)
    return Rect(feet.x - width / 2, feet.y - height, feet.x + width / 2, feet.y + rowHeight * 0.2f)
}

/** Qué tira del juego se usa: los gatos juegan con lo que usan; Dai se sienta a coser en el escritorio. */
private fun ResidentSnapshot.gamePose(using: FurnitureKind?): Pose = when (pose) {
    ResidentPose.Walk -> Pose.Walk
    ResidentPose.Idle -> Pose.Idle
    ResidentPose.Use -> when {
        resident.isCat -> Pose.Wait
        using == FurnitureKind.Bookbinding || using == FurnitureKind.Desk -> Pose.Wait
        else -> Pose.Idle
    }
}

fun DrawScope.drawResidentShadow(geometry: RoomGeometry, resident: ResidentSnapshot) {
    val feet = geometry.feetOf(resident)
    val width = geometry.cell * if (resident.resident.isCat) 0.55f else 0.45f
    drawOval(HouseColors.shadow, Offset(feet.x - width / 2, feet.y - geometry.rowHeight * 0.12f), Size(width, geometry.rowHeight * 0.24f))
}

fun DrawScope.drawResident(geometry: RoomGeometry, resident: ResidentSnapshot, art: CharacterArt?, selected: Boolean) {
    val feet = geometry.feetOf(resident)
    if (selected) {
        val width = geometry.cell * 0.8f
        drawOval(
            HouseColors.selection,
            Offset(feet.x - width / 2, feet.y - geometry.rowHeight * 0.2f),
            Size(width, geometry.rowHeight * 0.4f),
            style = Stroke(geometry.cell * 0.04f),
        )
    }
    if (art == null) {
        val r = geometry.residentBounds(resident)
        drawRoundRect(HouseColors.frameShade, r.topLeft, r.size, CornerRadius(r.width / 2))
        return
    }
    val using = (resident.bubble as? ResidentBubble.Using)?.kind
    drawCharacter(
        art = art,
        character = resident.resident.character,
        pose = resident.gamePose(using),
        poseTime = resident.poseTime,
        vy = 0f,
        centerX = feet.x,
        bottomY = feet.y,
        unit = geometry.cell * resident.resident.scale,
        facingRight = resident.facingRight,
    )
}

/**
 * Globito con [text] arriba del habitante. Aparece con un saltito y se desvanece al final ([limit] es
 * cuánto dura, en segundos).
 */
fun DrawScope.drawBubble(geometry: RoomGeometry, resident: ResidentSnapshot, text: TextLayoutResult, limit: Float) {
    val head = geometry.residentBounds(resident).top
    val grow = (resident.bubbleTime / 0.18f).coerceIn(0f, 1f)
    val fade = ((limit - resident.bubbleTime) / 0.35f).coerceIn(0f, 1f)
    val pad = geometry.cell * 0.14f
    val width = text.size.width + pad * 2
    val height = text.size.height + pad * 1.4f
    val tail = geometry.cell * 0.14f
    val bottom = head - geometry.cell * 0.05f - (1f - grow) * geometry.cell * 0.15f
    val left = (geometry.feetOf(resident).x - width / 2).coerceIn(0f, size.width - width)
    val top = bottom - tail - height
    val alpha = fade * grow
    drawRoundRect(HouseColors.bubbleShade, Offset(left, top + geometry.cell * 0.03f), Size(width, height), CornerRadius(height / 2), alpha = alpha)
    drawRoundRect(HouseColors.bubble, Offset(left, top), Size(width, height), CornerRadius(height / 2), alpha = alpha)
    val tipX = geometry.feetOf(resident).x.coerceIn(left + tail * 2, left + width - tail * 2)
    val path = Path().apply {
        moveTo(tipX - tail, top + height - 1f)
        lineTo(tipX + tail, top + height - 1f)
        lineTo(tipX, bottom)
        close()
    }
    drawPath(path, HouseColors.bubble, alpha = alpha)
    drawText(text, topLeft = Offset(left + pad, top + pad * 0.7f), alpha = alpha)
}
