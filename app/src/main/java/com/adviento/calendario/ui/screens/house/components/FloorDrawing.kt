package com.adviento.calendario.ui.screens.house.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.ui.theme.HouseColors
import kotlin.math.roundToInt
import kotlin.random.Random

/** Todo el piso del ambiente, celda por celda. */
fun DrawScope.drawFloor(geometry: RoomGeometry, style: FloorStyle, texture: ImageBitmap?) {
    for (y in 0 until geometry.room.rows) for (x in 0 until geometry.room.columns) {
        drawFloorCell(geometry.cellRect(x, y), style, texture, x, y)
    }
}

/**
 * Una celda de piso. Con [texture] se estira la imagen a la celda (es cuadrada y se achica de alto,
 * como el resto del piso); sin ella, se dibuja el piso de reemplazo de [style].
 */
fun DrawScope.drawFloorCell(rect: Rect, style: FloorStyle, texture: ImageBitmap?, x: Int, y: Int) {
    if (texture != null) {
        val l = rect.left.roundToInt()
        val t = rect.top.roundToInt()
        drawImage(
            texture,
            dstOffset = IntOffset(l, t),
            dstSize = IntSize(rect.right.roundToInt() - l, rect.bottom.roundToInt() - t),
        )
        return
    }
    when (style) {
        FloorStyle.WoodLight -> planks(rect, x, y, HouseColors.woodLight, HouseColors.woodLightSeam)
        FloorStyle.WoodDark -> planks(rect, x, y, HouseColors.woodDark, HouseColors.woodDarkSeam)
        FloorStyle.TileWhite -> tile(rect, HouseColors.tileWhite)
        FloorStyle.TileChecker -> tile(rect, if ((x + y) % 2 == 0) HouseColors.checkerLight else HouseColors.checkerDark)
        FloorStyle.CarpetPink -> speckled(rect, x, y, HouseColors.carpetPink, HouseColors.carpetFleck, blades = false)
        FloorStyle.Stone -> tile(rect, if ((x * 7 + y * 3) % 3 == 0) HouseColors.stoneAlt else HouseColors.stone, HouseColors.stoneJoint)
        FloorStyle.Grass -> speckled(rect, x, y, HouseColors.grass, HouseColors.grassBlade, blades = true)
    }
}

/** Tablas a lo ancho: tres por celda, con las juntas corridas entre filas. */
private fun DrawScope.planks(rect: Rect, x: Int, y: Int, base: Color, seam: Color) {
    drawRect(base, rect.topLeft, rect.size)
    val line = (rect.height * 0.04f).coerceAtLeast(1f)
    for (i in 0..2) {
        val top = rect.top + rect.height * i / 3
        drawLine(seam, Offset(rect.left, top), Offset(rect.right, top), line)
        val cut = rect.left + rect.width * (((x + y * 2 + i) % 3) / 3f + 0.17f)
        drawLine(seam, Offset(cut, top), Offset(cut, top + rect.height / 3), line)
    }
}

private fun DrawScope.tile(rect: Rect, color: Color, grout: Color = HouseColors.tileGrout) {
    drawRect(grout, rect.topLeft, rect.size)
    val gap = (rect.width * 0.025f).coerceAtLeast(1f)
    drawRect(color, Offset(rect.left + gap, rect.top + gap), Size(rect.width - gap * 2, rect.height - gap * 2))
}

/** Alfombra con pelusitas o pasto con hojitas, siempre igual en la misma celda. */
private fun DrawScope.speckled(rect: Rect, x: Int, y: Int, base: Color, mark: Color, blades: Boolean) {
    drawRect(base, rect.topLeft, rect.size)
    val random = Random(x * 31 + y * 17 + 5)
    repeat(if (blades) 9 else 14) {
        val p = Offset(rect.left + random.nextFloat() * rect.width, rect.top + random.nextFloat() * rect.height)
        if (blades) {
            val h = rect.height * 0.22f
            drawLine(mark, p, Offset(p.x - h * 0.3f, p.y - h), rect.width * 0.025f)
            drawLine(mark, p, Offset(p.x + h * 0.3f, p.y - h * 0.8f), rect.width * 0.025f)
        } else {
            drawCircle(mark, rect.width * 0.025f, p)
        }
    }
}
