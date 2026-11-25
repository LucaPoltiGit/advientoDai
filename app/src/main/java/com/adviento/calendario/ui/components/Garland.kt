package com.adviento.calendario.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.adviento.calendario.ui.theme.AdvientoTheme

/** Guirnalda de arcos con cuentas: el detalle curvo que acompaña a las formas rectas. */
@Composable
fun Garland(
    modifier: Modifier = Modifier,
    swags: Int = 4,
    color: Color = MaterialTheme.colorScheme.tertiary,
    beadColor: Color = MaterialTheme.colorScheme.secondary,
    height: Dp = 14.dp,
) {
    Canvas(modifier.fillMaxWidth().height(height)) {
        drawGarland(swags, color, beadColor, strokeWidth = 1.5.dp.toPx(), beadRadius = 2.5.dp.toPx())
    }
}

fun DrawScope.drawGarland(
    swags: Int,
    color: Color,
    beadColor: Color,
    strokeWidth: Float,
    beadRadius: Float,
    top: Float = beadRadius,
    sag: Float = size.height - beadRadius * 2,
) {
    val step = size.width / swags
    val path = Path().apply {
        moveTo(0f, top)
        repeat(swags) { i ->
            val start = i * step
            quadraticTo(start + step / 2, top + sag * 2, start + step, top)
        }
    }
    drawPath(path, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    repeat(swags + 1) { i -> drawCircle(beadColor, beadRadius, Offset(i * step, top)) }
}

@Preview(showBackground = true)
@Composable
private fun GarlandPreview() {
    AdvientoTheme { Garland() }
}
