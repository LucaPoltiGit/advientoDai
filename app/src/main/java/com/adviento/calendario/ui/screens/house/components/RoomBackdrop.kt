package com.adviento.calendario.ui.screens.house.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.ui.theme.HouseColors
import kotlin.math.roundToInt

/** El corte de la casita: marco crema, losa abajo y la pared del fondo de cada ambiente. */
fun DrawScope.drawRoomBackdrop(geometry: RoomGeometry, wallTexture: ImageBitmap?) {
    val g = geometry
    val outer = Offset(g.left - g.frame, g.wallTop - g.frame)
    val outerSize = Size(g.right - g.left + g.frame * 2, g.floorBottom - g.wallTop + g.frame * 2)
    if (!g.room.outdoor) {
        drawRoundRect(HouseColors.frameShade, outer + Offset(0f, g.frame * 0.25f), outerSize, CornerRadius(g.frame * 0.4f))
        drawRoundRect(HouseColors.frame, outer, outerSize, CornerRadius(g.frame * 0.4f))
    }
    drawRect(HouseColors.slab, Offset(g.left - g.frame, g.floorBottom), Size(outerSize.width, g.frame * 0.6f))
    clipRect(g.left, g.wallTop, g.right, g.floorTop) { drawWall(g.room, g.wall, g.cell, wallTexture) }
}

/** Lado de una repetición del patrón de pared, en celdas: entran dos a lo alto. */
private const val WALL_TILE_CELLS = 1.35f

/**
 * La pared del fondo de [room] llenando [wall]; [cell] es lo que mide una celda, para los dibujos. Con
 * [texture] se repite ese patrón en vez del dibujado (el patio no: ahí se ve el cielo).
 */
fun DrawScope.drawWall(room: RoomId, wall: Rect, cell: Float, texture: ImageBitmap?) {
    if (texture != null && !room.outdoor) drawWallPattern(wall, cell, texture) else when (room) {
        RoomId.Bedroom -> {
            drawRect(HouseColors.bedroomWall, wall.topLeft, wall.size)
            var x = wall.left + cell * 0.25f
            while (x < wall.right) {
                drawRect(HouseColors.bedroomStripe, Offset(x, wall.top), Size(cell * 0.22f, wall.height))
                x += cell * 0.6f
            }
        }
        RoomId.Living -> {
            drawRect(HouseColors.livingWall, wall.topLeft, wall.size)
            val step = cell * 0.55f
            var row = 0
            var y = wall.top + step / 2
            while (y < wall.bottom) {
                var x = wall.left + step / 2 + if (row % 2 == 1) step / 2 else 0f
                while (x < wall.right) {
                    drawCircle(HouseColors.livingDot, cell * 0.05f, Offset(x, y))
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
            drawLine(HouseColors.baseboard, Offset(wall.left, wainscot), Offset(wall.right, wainscot), cell * 0.06f)
        }
        RoomId.Bathroom -> {
            drawRect(HouseColors.bathroomWall, wall.topLeft, wall.size)
            val step = cell * 0.42f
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
            drawFence(wall, cell)
            return
        }
    }
    val board = cell * 0.16f
    drawRect(HouseColors.baseboard, Offset(wall.left, wall.bottom - board), Size(wall.width, board))
    drawRect(HouseColors.baseboardShade, Offset(wall.left, wall.bottom - board * 0.25f), Size(wall.width, board * 0.25f))
}

/** El patrón repetido desde el zócalo hacia arriba, en píxeles enteros para que no queden rayitas. */
private fun DrawScope.drawWallPattern(wall: Rect, cell: Float, texture: ImageBitmap) {
    val side = (cell * WALL_TILE_CELLS).roundToInt().coerceAtLeast(1)
    var y = wall.bottom.roundToInt() - side
    while (y + side > wall.top) {
        var x = wall.left.roundToInt()
        while (x < wall.right) {
            drawImage(texture, dstOffset = IntOffset(x, y), dstSize = IntSize(side, side), filterQuality = FilterQuality.Medium)
            x += side
        }
        y -= side
    }
}

/** Cerca de tablitas al fondo del patio. */
private fun DrawScope.drawFence(wall: Rect, cell: Float) {
    val top = wall.bottom - cell * 1.1f
    val rail = cell * 0.12f
    drawRect(HouseColors.fenceShade, Offset(wall.left, top + cell * 0.3f), Size(wall.right - wall.left, rail))
    drawRect(HouseColors.fenceShade, Offset(wall.left, wall.bottom - cell * 0.35f), Size(wall.right - wall.left, rail))
    val picket = cell * 0.26f
    var x = wall.left + cell * 0.05f
    while (x < wall.right) {
        drawRoundRect(HouseColors.fence, Offset(x, top), Size(picket, wall.bottom - top), CornerRadius(picket / 2))
        x += picket * 1.45f
    }
}
