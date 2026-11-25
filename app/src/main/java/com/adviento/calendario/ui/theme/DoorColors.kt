package com.adviento.calendario.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colores de las cajitas del calendario, inspirados en papel de regalo. */
@Immutable
data class DoorColors(
    val red: Color,
    val onRed: Color,
    val green: Color,
    val onGreen: Color,
    val paper: Color,
    val onPaper: Color,
    val ribbon: Color,
    val fold: Color,
)

internal val LightDoorColors = DoorColors(
    red = Color(0xFFB8323F),
    onRed = Color(0xFFFFF8F0),
    green = Color(0xFF1F5C3F),
    onGreen = Color(0xFFFFF8F0),
    paper = Color(0xFFFBF6EC),
    onPaper = Color(0xFFB8323F),
    ribbon = Color(0xFFD8B04F),
    fold = Color(0xFFF1E6CF),
)

internal val DarkDoorColors = DoorColors(
    red = Color(0xFFA42C39),
    onRed = Color(0xFFFFF1E6),
    green = Color(0xFF235E43),
    onGreen = Color(0xFFFFF1E6),
    paper = Color(0xFFEDE5D6),
    onPaper = Color(0xFF9E2A37),
    ribbon = Color(0xFFE2BE63),
    fold = Color(0xFFD9CDB5),
)

val LocalDoorColors = staticCompositionLocalOf { LightDoorColors }
