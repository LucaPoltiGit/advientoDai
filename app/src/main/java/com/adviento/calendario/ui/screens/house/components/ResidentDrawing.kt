package com.adviento.calendario.ui.screens.house.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.adviento.calendario.domain.house.ResidentPose
import com.adviento.calendario.domain.house.ResidentSnapshot
import com.adviento.calendario.domain.platformer.Pose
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
val residentPoses = setOf(Pose.Idle, Pose.Walk)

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
    drawCharacter(
        art = art,
        character = resident.resident.character,
        pose = if (resident.pose == ResidentPose.Walk) Pose.Walk else Pose.Idle,
        poseTime = resident.poseTime,
        vy = 0f,
        centerX = feet.x,
        bottomY = feet.y,
        unit = geometry.cell * resident.resident.scale,
        facingRight = resident.facingRight,
    )
}
