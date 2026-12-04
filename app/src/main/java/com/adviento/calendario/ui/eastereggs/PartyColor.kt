package com.adviento.calendario.ui.eastereggs

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.adviento.calendario.ui.theme.EggPalette

/** Fondo que va cambiando de color mientras gira el gatito uiiai. */
@Composable
fun partyColor(): Color {
    val colors = EggPalette.party
    val phase by rememberInfiniteTransition(label = "fiesta").animateFloat(
        initialValue = 0f,
        targetValue = colors.size.toFloat(),
        animationSpec = infiniteRepeatable(tween(colors.size * 600, easing = LinearEasing), RepeatMode.Restart),
        label = "color",
    )
    val index = phase.toInt() % colors.size
    return lerp(colors[index], colors[(index + 1) % colors.size], phase - phase.toInt())
}
