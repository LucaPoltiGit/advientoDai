package com.adviento.calendario.ui.screens.machine.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.R
import com.adviento.calendario.domain.game16.PachinkoBoard
import com.adviento.calendario.domain.game16.PachinkoDrop
import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.ui.components.game16.HouseArt
import androidx.compose.ui.graphics.ImageBitmap
import com.adviento.calendario.ui.components.game16.drawCoinIcon
import com.adviento.calendario.ui.screens.machine.MachinePhase
import com.adviento.calendario.ui.screens.machine.MachineUiState
import com.adviento.calendario.ui.theme.MachineColors
import kotlin.math.min

/** Marco alrededor del tablero y alto del riel del lanzador, en unidades del tablero. */
private const val FRAME = 0.45f
private const val RAIL = 0.25f

/**
 * El tablero dibujado: mueble rojo con borde dorado, clavitos, el lanzador arriba, la moneda y los
 * casilleros con su mueble abajo. Tocarlo tira la moneda.
 */
@Composable
fun MachineBoard(
    uiState: MachineUiState,
    board: PachinkoBoard,
    art: HouseArt,
    coin: ImageBitmap?,
    onDrop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.machine_board_description)
    Canvas(
        modifier
            .aspectRatio((board.width + FRAME * 2) / (board.height + FRAME * 2))
            .semantics { contentDescription = description }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDrop),
    ) {
        val unit = min(size.width / (board.width + FRAME * 2), size.height / (board.height + FRAME * 2))
        val origin = Offset(FRAME * unit, FRAME * unit)
        fun at(x: Float, y: Float) = origin + Offset(x * unit, y * unit)

        drawCabinet(board, unit, origin)
        drawSlots(uiState, board, art, unit, origin)
        for (peg in board.pegs) {
            val center = at(peg.x, peg.y)
            val r = PachinkoDrop.PEG_RADIUS * unit * 1.25f
            drawCircle(MachineColors.pegShade, r, center + Offset(r * 0.25f, r * 0.35f))
            drawCircle(MachineColors.peg, r, center)
            drawCircle(MachineColors.pegShine, r * 0.35f, center - Offset(r * 0.3f, r * 0.3f))
        }
        for (ramp in board.ramps) {
            val wedge = Path().apply {
                moveTo(at(ramp.x0, ramp.y0).x, at(ramp.x0, ramp.y0).y)
                lineTo(at(ramp.x1, ramp.y1).x, at(ramp.x1, ramp.y1).y)
                lineTo(at(ramp.x0, ramp.y1 + 0.12f).x, at(ramp.x0, ramp.y1 + 0.12f).y)
                close()
            }
            drawPath(wedge, MachineColors.slotWall)
            drawLine(MachineColors.peg, at(ramp.x0, ramp.y0), at(ramp.x1, ramp.y1), unit * 0.08f, StrokeCap.Round)
        }
        // Riel y lanzador.
        drawRoundRect(
            MachineColors.rail,
            topLeft = at(0f, 0.08f),
            size = Size(board.width * unit, RAIL * unit * 0.4f),
            cornerRadius = CornerRadius(unit * 0.05f),
        )
        val coinSize = PachinkoDrop.RADIUS * 2 * unit
        if (uiState.phase == MachinePhase.Ready && uiState.coins > 0 && uiState.slots.isNotEmpty()) {
            drawCoinIcon(coin, at(uiState.launcherX, 0.4f), coinSize, full = true)
        } else {
            drawLauncher(at(uiState.launcherX, 0.12f), unit)
        }
        uiState.ball?.let { drawCoinIcon(coin, at(it.x, it.y), coinSize, full = true) }
    }
}

private fun DrawScope.drawCabinet(board: PachinkoBoard, unit: Float, origin: Offset) {
    val corner = CornerRadius(unit * 0.35f)
    drawRoundRect(Brush.verticalGradient(listOf(MachineColors.cabinet, MachineColors.cabinetDark)), cornerRadius = corner)
    drawRoundRect(MachineColors.rim, cornerRadius = corner, style = Stroke(unit * 0.08f))
    drawRoundRect(
        Brush.verticalGradient(listOf(MachineColors.boardTop, MachineColors.boardBottom), startY = origin.y, endY = origin.y + board.height * unit),
        topLeft = origin,
        size = Size(board.width * unit, board.height * unit),
        cornerRadius = CornerRadius(unit * 0.15f),
    )
}

private fun DrawScope.drawSlots(
    uiState: MachineUiState,
    board: PachinkoBoard,
    art: HouseArt,
    unit: Float,
    origin: Offset,
) {
    val top = origin.y + board.dividerTop * unit
    val bottom = origin.y + board.height * unit
    val won = (uiState.phase as? MachinePhase.Won)?.kind
    drawRect(MachineColors.slotFloor, Offset(origin.x, top), Size(board.width * unit, bottom - top))
    for (i in 0 until board.slots) {
        val left = origin.x + i * board.slotWidth * unit
        val kind = uiState.slots.getOrNull(i) ?: continue
        val landed = uiState.ball?.landedSlot == i || (won == kind && uiState.ball != null)
        if (landed) drawRect(MachineColors.slotGlow, Offset(left, top), Size(board.slotWidth * unit, bottom - top))
        val image = art.furniture(kind, Facing.Front) ?: continue
        val box = board.slotWidth * unit * 0.82f
        val scale = min(box / image.width, (bottom - top) * 0.85f / image.height)
        val w = image.width * scale
        val h = image.height * scale
        drawImage(
            image,
            dstOffset = IntOffset((left + (board.slotWidth * unit - w) / 2).toInt(), (bottom - h - unit * 0.06f).toInt()),
            dstSize = IntSize(w.toInt(), h.toInt()),
        )
    }
    for (wall in board.dividers) {
        val x = origin.x + wall * unit
        drawLine(MachineColors.slotWall, Offset(x, top), Offset(x, bottom), strokeWidth = unit * 0.07f)
    }
    drawLine(MachineColors.slotWall, Offset(origin.x, top), Offset(origin.x + board.width * unit, top), strokeWidth = unit * 0.02f)
}

private fun DrawScope.drawLauncher(center: Offset, unit: Float) {
    drawRoundRect(
        MachineColors.rim,
        topLeft = center - Offset(unit * 0.3f, unit * 0.06f),
        size = Size(unit * 0.6f, unit * 0.2f),
        cornerRadius = CornerRadius(unit * 0.08f),
    )
}
