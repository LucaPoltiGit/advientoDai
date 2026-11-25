package com.adviento.calendario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.AdvientoThemeExtras
import com.adviento.calendario.ui.theme.DoorColors
import com.adviento.calendario.ui.theme.DoorShape
import com.adviento.calendario.ui.theme.Spacing

private enum class Paper { Red, Green, White }
private enum class Motif { Snow, Stripes, Stars }

/**
 * Alterna papeles para que, en la grilla de [CALENDAR_COLUMNS] del calendario, ninguna puerta tenga
 * al lado ni arriba otra del mismo color. Cada día conserva su papel en todas las pantallas.
 */
private fun paperFor(day: Int, columns: Int = CALENDAR_COLUMNS): Paper {
    val row = (day - 1) / columns
    val column = (day - 1) % columns
    return Paper.entries[(row + column) % Paper.entries.size]
}

private fun motifFor(day: Int): Motif = Motif.entries[(day * 2 + day / 4) % Motif.entries.size]

const val CALENDAR_COLUMNS = 4

private const val LOCKED_ALPHA = 0.38f

/**
 * Cajita del calendario: cuadrada, con número arriba a la izquierda y un motivo suave.
 * El estado se lee en los detalles: apagada si está bloqueada, esquina doblada si se abrió
 * y cinta dorada cuando el código reveló el contenido.
 */
@Composable
fun AdventDoor(
    day: Int,
    status: DoorStatus,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    showNumber: Boolean = true,
) {
    val paper = paperFor(day)
    val colors = AdvientoThemeExtras.doorColors
    val (container, content) = when (paper) {
        Paper.Red -> colors.red to colors.onRed
        Paper.Green -> colors.green to colors.onGreen
        Paper.White -> colors.paper to colors.onPaper
    }
    val border = when {
        selected -> BorderStroke(2.5.dp, MaterialTheme.colorScheme.onBackground)
        paper == Paper.White -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        else -> null
    }
    val body: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawMotif(motifFor(day), content.copy(alpha = 0.16f))
                    when (status) {
                        DoorStatus.Opened -> drawFold(colors)
                        DoorStatus.Revealed -> drawRibbon(colors.ribbon)
                        else -> Unit
                    }
                },
        ) {
            if (showNumber) {
                Text(
                    "$day",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = Spacing.sm, top = Spacing.xs),
                )
            }
        }
    }
    val doorModifier = modifier
        .aspectRatio(1f)
        .alpha(if (status == DoorStatus.Locked) LOCKED_ALPHA else 1f)
    if (onClick != null) {
        Surface(
            selected = selected,
            onClick = onClick,
            shape = DoorShape,
            color = container,
            contentColor = content,
            border = border,
            modifier = doorModifier,
            content = body,
        )
    } else {
        Surface(shape = DoorShape, color = container, contentColor = content, border = border, modifier = doorModifier) {
            body()
        }
    }
}

private fun DrawScope.drawMotif(motif: Motif, color: Color) {
    val unit = size.minDimension / 6
    when (motif) {
        Motif.Snow -> for (row in 0..6) {
            for (col in 0..6) {
                val shift = if (row % 2 == 0) 0f else unit / 2
                drawCircle(color, radius = unit * 0.09f, center = Offset(col * unit + shift, row * unit))
            }
        }
        Motif.Stripes -> clipRect {
            rotate(-35f) {
                var x = -size.width
                while (x < size.width * 2) {
                    drawRect(color, topLeft = Offset(x, -size.height), size = Size(unit * 0.35f, size.height * 3))
                    x += unit * 1.1f
                }
            }
        }
        Motif.Stars -> listOf(0.72f to 0.3f, 0.3f to 0.72f, 0.8f to 0.78f).forEach { (fx, fy) ->
            drawSparkle(Offset(size.width * fx, size.height * fy), unit * 0.45f, color)
        }
    }
}

/** Estrellita de cuatro puntas con lados curvos. */
private fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    val (x, y) = center
    val path = Path().apply {
        moveTo(x, y - radius)
        quadraticTo(x, y, x + radius, y)
        quadraticTo(x, y, x, y + radius)
        quadraticTo(x, y, x - radius, y)
        quadraticTo(x, y, x, y - radius)
        close()
    }
    drawPath(path, color)
}

/** Esquina superior derecha doblada, como una solapa ya levantada. */
private fun DrawScope.drawFold(colors: DoorColors) {
    val fold = size.minDimension * 0.32f
    val corner = Path().apply {
        moveTo(size.width - fold, 0f)
        lineTo(size.width, fold)
        lineTo(size.width - fold, fold)
        close()
    }
    drawPath(corner, colors.fold)
    drawPath(corner, colors.ribbon, style = Stroke(width = 1.dp.toPx()))
}

/** Cinta de regalo cruzada con un moño de dos lazos curvos. */
private fun DrawScope.drawRibbon(color: Color) {
    val band = size.minDimension * 0.11f
    val cx = size.width * 0.68f
    val cy = size.height * 0.68f
    drawRect(color, topLeft = Offset(cx - band / 2, 0f), size = Size(band, size.height))
    drawRect(color, topLeft = Offset(0f, cy - band / 2), size = Size(size.width, band))
    val loop = size.minDimension * 0.15f
    listOf(-1f, 1f).forEach { side ->
        val path = Path().apply {
            moveTo(cx, cy)
            cubicTo(cx + side * loop * 1.6f, cy - loop * 1.4f, cx + side * loop * 1.8f, cy + loop * 0.2f, cx, cy)
        }
        drawPath(path, color, style = Stroke(width = band * 0.7f))
    }
    drawCircle(color, radius = band * 0.7f, center = Offset(cx, cy))
}

@Preview(showBackground = true)
@Composable
private fun AdventDoorPreview() {
    AdvientoTheme {
        androidx.compose.foundation.layout.Row {
            DoorStatus.entries.forEachIndexed { index, status ->
                AdventDoor(day = index + 1, status = status, modifier = Modifier.size(72.dp))
            }
        }
    }
}
