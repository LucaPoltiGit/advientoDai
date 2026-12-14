package com.adviento.calendario.ui.components.game16

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.adviento.calendario.ui.theme.PlatformerColors

/** Moneda del contador: llena si ya se agarró, si no solo el contorno. */
fun DrawScope.drawCoinIcon(center: Offset, size: Float, full: Boolean) {
    val r = size / 2
    if (full) {
        drawCircle(PlatformerColors.coinDark, r, center)
        drawCircle(PlatformerColors.coin, r * 0.74f, center)
    } else {
        drawCircle(PlatformerColors.coinEmpty, r, center)
    }
    drawCircle(PlatformerColors.ink, r, center, style = Stroke(size * 0.08f))
}

/** La moneda como pieza suelta (menú, máquina). */
@Composable
fun CoinIcon(full: Boolean, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier.size(size)) { drawCoinIcon(center, this.size.minDimension * 0.92f, full) }
}
