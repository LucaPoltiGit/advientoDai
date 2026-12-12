package com.adviento.calendario.ui.screens.platformer.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.theme.PlatformerColors as C

private enum class ControlIcon { Left, Right, Jump, Attack }

/** Flechas abajo a la izquierda; saltar y golpear abajo a la derecha. Cada botón avisa al apretar y al soltar. */
@Composable
fun GameControls(
    onLeft: (Boolean) -> Unit,
    onRight: (Boolean) -> Unit,
    onJump: (Boolean) -> Unit,
    onAttack: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            HoldButton(ControlIcon.Left, stringResource(R.string.platformer_left), onLeft)
            HoldButton(ControlIcon.Right, stringResource(R.string.platformer_right), onRight)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Bottom) {
            HoldButton(ControlIcon.Attack, stringResource(R.string.platformer_attack), onAttack, size = 68.dp)
            HoldButton(ControlIcon.Jump, stringResource(R.string.platformer_jump), onJump, size = 84.dp)
        }
    }
}

@Composable
private fun HoldButton(icon: ControlIcon, label: String, onPress: (Boolean) -> Unit, size: Dp = 76.dp) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(size)
            .semantics {
                contentDescription = label
                role = Role.Button
            }
            .pointerInput(onPress) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPress(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onPress(false)
                }
            },
    ) {
        Canvas(Modifier.size(size)) {
            val r = this.size.minDimension / 2
            drawCircle(if (pressed) C.controlPressed else C.controlFill, r)
            drawCircle(C.controlEdge, r - 1.5f, style = Stroke(3f))
            drawIcon(icon, r)
        }
    }
}

private fun DrawScope.drawIcon(icon: ControlIcon, r: Float) {
    val c = center
    val s = r * 0.42f
    when (icon) {
        ControlIcon.Left, ControlIcon.Right -> {
            val dir = if (icon == ControlIcon.Right) 1f else -1f
            val path = Path().apply {
                moveTo(c.x + dir * s, c.y)
                lineTo(c.x - dir * s * 0.7f, c.y - s)
                lineTo(c.x - dir * s * 0.7f, c.y + s)
                close()
            }
            drawPath(path, C.ink)
        }
        ControlIcon.Jump -> {
            val path = Path().apply {
                moveTo(c.x, c.y - s)
                lineTo(c.x + s, c.y + s * 0.2f)
                lineTo(c.x + s * 0.4f, c.y + s * 0.2f)
                lineTo(c.x + s * 0.4f, c.y + s)
                lineTo(c.x - s * 0.4f, c.y + s)
                lineTo(c.x - s * 0.4f, c.y + s * 0.2f)
                lineTo(c.x - s, c.y + s * 0.2f)
                close()
            }
            drawPath(path, C.ink)
        }
        ControlIcon.Attack -> {
            // Estrella de impacto.
            val path = Path()
            for (i in 0 until 16) {
                val a = (i / 16f) * 2 * Math.PI.toFloat()
                val rr = if (i % 2 == 0) s * 1.05f else s * 0.5f
                val p = c + Offset(kotlin.math.cos(a) * rr, kotlin.math.sin(a) * rr)
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            drawPath(path, C.ink)
        }
    }
}

@Preview(widthDp = 800, heightDp = 200)
@Composable
private fun GameControlsPreview() {
    GameControls({}, {}, {}, {})
}
