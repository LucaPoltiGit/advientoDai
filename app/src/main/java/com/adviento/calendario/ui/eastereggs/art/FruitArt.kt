package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.adviento.calendario.ui.theme.EggPalette as P

/** Naranja redonda con su hojita. */
internal fun DrawScope.drawOrange() {
    val center = u(0.5f, 0.58f)
    val r = w(0.38f)
    drawCircle(
        Brush.radialGradient(listOf(P.orangeShine, P.orange, P.orangeShade), Offset(center.x - r * 0.35f, center.y - r * 0.35f), r * 1.5f),
        r,
        center,
    )
    shape(circlePath(center, r), androidx.compose.ui.graphics.Color.Transparent)
    // Poros de la cáscara.
    listOf(-0.4f to 0.1f, 0.3f to 0.35f, 0.1f to -0.2f, -0.15f to 0.5f, 0.5f to -0.05f).forEach { (dx, dy) ->
        drawCircle(P.orangeShade, r * 0.04f, Offset(center.x + r * dx, center.y + r * dy))
    }
    drawCircle(P.white.copy(alpha = 0.5f), r * 0.14f, Offset(center.x - r * 0.45f, center.y - r * 0.45f))
    val top = Offset(center.x, center.y - r)
    line(P.twine, top, Offset(top.x + r * 0.05f, top.y - r * 0.2f), w(0.03f))
    val leaf = Path().apply {
        moveTo(top.x + r * 0.05f, top.y - r * 0.12f)
        quadraticTo(top.x + r * 0.4f, top.y - r * 0.55f, top.x + r * 0.75f, top.y - r * 0.3f)
        quadraticTo(top.x + r * 0.4f, top.y + r * 0.05f, top.x + r * 0.05f, top.y - r * 0.12f)
        close()
    }
    shape(leaf, P.leaf)
}

/** Lugar de cada ojo de la mosca, relativo a su lienzo (ahí van las naranjas). */
internal val FLY_EYES = listOf(0.38f to 0.3f, 0.62f to 0.3f)

/** Mosquita de frente, sin ojos (los pone la naranja). [EggPose.wave] aletea. */
internal fun DrawScope.drawFly(pose: EggPose) {
    val flap = 0.55f + 0.45f * swing(pose.wave)
    listOf(-1f, 1f).forEach { side ->
        val wing = ovalPath(0.5f + side * 0.08f - 0.2f, 0.18f, 0.5f + side * 0.08f + 0.2f, 0.18f + 0.36f * flap)
        val shifted = Path().apply { addPath(wing, Offset(side * w(0.16f), 0f)) }
        drawPath(shifted, P.flyWing)
        drawPath(shifted, P.ink.copy(alpha = 0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(outlineWidth() * 0.7f))
    }
    listOf(0.5f, 0.6f, 0.7f).forEach { y ->
        listOf(-1f, 1f).forEach { side ->
            val from = u(0.5f + side * 0.1f, y)
            val to = u(0.5f + side * 0.28f, y + 0.12f)
            line(P.flyShade, from, to, w(0.025f))
        }
    }
    shape(ovalPath(0.36f, 0.4f, 0.64f, 0.9f), P.fly)
    listOf(0.55f, 0.66f, 0.77f).forEach { y ->
        line(P.flyShade, u(0.39f, y), u(0.61f, y), w(0.02f))
    }
    shape(circlePath(u(0.5f, 0.32f), w(0.16f)), P.fly)
    // Trompita.
    line(P.flyShade, u(0.5f, 0.42f), u(0.5f, 0.5f), w(0.03f))
}
