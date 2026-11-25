package com.adviento.calendario.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Formas rectas con esquinas apenas suavizadas; la curva queda para los detalles. */
internal val AdvientoShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

val DoorShape = RoundedCornerShape(8.dp)
val DoorFrameShape = RoundedCornerShape(4.dp)
val ButtonShape = RoundedCornerShape(10.dp)
