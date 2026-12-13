package com.adviento.calendario.ui.screens.house.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.ui.theme.HouseColors

/** El corte de la casita: marco crema, losa abajo y la pared del fondo de cada ambiente. */
fun DrawScope.drawRoomBackdrop(geometry: RoomGeometry) {
    val g = geometry
    val outer = Offset(g.left - g.frame, g.wallTop - g.frame)
    val outerSize = Size(g.right - g.left + g.frame * 2, g.floorBottom - g.wallTop + g.frame * 2)
    if (!g.room.outdoor) {
        drawRoundRect(HouseColors.frameShade, outer + Offset(0f, g.frame * 0.25f), outerSize, CornerRadius(g.frame * 0.4f))
        drawRoundRect(HouseColors.frame, outer, outerSize, CornerRadius(g.frame * 0.4f))
    }
    drawRect(HouseColors.slab, Offset(g.left - g.frame, g.floorBottom), Size(outerSize.width, g.frame * 0.6f))
    clipRect(g.left, g.wallTop, g.right, g.floorTop) { drawWall(g) }
}

private fun DrawScope.drawWall(g: RoomGeometry) {
    val wall = g.wall
    when (g.room) {
        RoomId.Bedroom -> {
            drawRect(HouseColors.bedroomWall, wall.topLeft, wall.size)
            var x = wall.left + g.cell * 0.25f
            while (x < wall.right) {
                drawRect(HouseColors.bedroomStripe, Offset(x, wall.top), Size(g.cell * 0.22f, wall.height))
                x += g.cell * 0.6f
            }
        }
        RoomId.Living -> {
            drawRect(HouseColors.livingWall, wall.topLeft, wall.size)
            val step = g.cell * 0.55f
            var row = 0
            var y = wall.top + step / 2
            while (y < wall.bottom) {
                var x = wall.left + step / 2 + if (row % 2 == 1) step / 2 else 0f
                while (x < wall.right) {
                    drawCircle(HouseColors.livingDot, g.cell * 0.05f, Offset(x, y))
                    x += step
                }
                y += step
                row++
            }
        }
        RoomId.Study -> {
            drawRect(HouseColors.studyWall, wall.topLeft, wall.size)
            val wainscot = wall.bottom - wall.height * 0.36f
            drawRect(HouseColors.studyPanel, Offset(wall.left, wainscot), Size(wall.width, wall.bottom - wainscot))
            drawLine(HouseColors.baseboard, Offset(wall.left, wainscot), Offset(wall.right, wainscot), g.cell * 0.06f)
        }
        RoomId.Bathroom -> {
            drawRect(HouseColors.bathroomWall, wall.topLeft, wall.size)
            val step = g.cell * 0.42f
            var y = wall.bottom
            while (y > wall.top) {
                drawLine(HouseColors.bathroomGrout, Offset(wall.left, y), Offset(wall.right, y), 2f)
                y -= step
            }
            var x = wall.left
            while (x < wall.right) {
                drawLine(HouseColors.bathroomGrout, Offset(x, wall.top), Offset(x, wall.bottom), 2f)
                x += step
            }
        }
        RoomId.Yard -> {
            drawRect(Brush.verticalGradient(listOf(HouseColors.skyTop, HouseColors.skyBottom), wall.top, wall.bottom), wall.topLeft, wall.size)
            drawFence(g)
            return
        }
    }
    val board = g.cell * 0.16f
    drawRect(HouseColors.baseboard, Offset(wall.left, wall.bottom - board), Size(wall.width, board))
    drawRect(HouseColors.baseboardShade, Offset(wall.left, wall.bottom - board * 0.25f), Size(wall.width, board * 0.25f))
}

/** Cerca de tablitas al fondo del patio. */
private fun DrawScope.drawFence(g: RoomGeometry) {
    val top = g.floorTop - g.cell * 1.1f
    val rail = g.cell * 0.12f
    drawRect(HouseColors.fenceShade, Offset(g.left, top + g.cell * 0.3f), Size(g.right - g.left, rail))
    drawRect(HouseColors.fenceShade, Offset(g.left, g.floorTop - g.cell * 0.35f), Size(g.right - g.left, rail))
    val picket = g.cell * 0.26f
    var x = g.left + g.cell * 0.05f
    while (x < g.right) {
        drawRoundRect(HouseColors.fence, Offset(x, top), Size(picket, g.floorTop - top), CornerRadius(picket / 2))
        x += picket * 1.45f
    }
}
