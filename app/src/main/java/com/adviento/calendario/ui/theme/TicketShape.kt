package com.adviento.calendario.ui.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Rectángulo de vale con dos muescas redondas a los costados, como un ticket troquelado. */
class TicketShape(private val notchRadius: Dp = 10.dp, private val corner: Dp = 10.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radius = with(density) { notchRadius.toPx() }
        val cornerPx = with(density) { corner.toPx() }
        val base = Path().apply {
            addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(cornerPx)))
        }
        val notches = Path().apply {
            addOval(Rect(Offset(0f, size.height / 2), radius))
            addOval(Rect(Offset(size.width, size.height / 2), radius))
        }
        return Outline.Generic(Path.combine(PathOperation.Difference, base, notches))
    }
}
