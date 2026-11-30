package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.adviento.calendario.ui.theme.EggPalette as P

/** Contorno de la piedra en coordenadas relativas, en sentido horario. */
private val OUTLINE = listOf(
    0.06f to 0.8f, 0.14f to 0.5f, 0.32f to 0.28f, 0.58f to 0.2f, 0.8f to 0.32f,
    0.95f to 0.6f, 0.92f to 0.9f, 0.52f to 0.97f, 0.14f to 0.95f,
)
private val CENTER = 0.52f to 0.64f

/** Pedazos en los que se parte: cada uno toma vértices seguidos del contorno. */
private val SHARDS = listOf(listOf(0, 1, 2), listOf(2, 3, 4), listOf(4, 5, 6), listOf(6, 7), listOf(7, 8, 0))

private fun DrawScope.polygon(points: List<Pair<Float, Float>>) = Path().apply {
    points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(w(x), size.height * y) else lineTo(w(x), size.height * y) }
    close()
}

private fun DrawScope.rockFill() = Brush.linearGradient(
    listOf(P.rockLight, P.rock, P.rockShade),
    start = u(0.3f, 0.2f),
    end = u(0.8f, 1f),
)

/** Piedra entera; [EggPose.drop] dibuja las grietas antes de romperse. */
internal fun DrawScope.drawRock(pose: EggPose) {
    val outline = polygon(OUTLINE)
    drawPath(outline, rockFill())
    shape(outline, androidx.compose.ui.graphics.Color.Transparent)
    // Manchitas y brillo para que no sea un polígono liso.
    oval(P.rockShade, 0.6f, 0.62f, 0.7f, 0.7f, outline = false)
    oval(P.rockShade, 0.3f, 0.7f, 0.36f, 0.75f, outline = false)
    oval(P.rockLight, 0.36f, 0.34f, 0.5f, 0.4f, outline = false)
    if (pose.drop > 0f) {
        val crack = Path().apply {
            moveTo(w(0.56f), size.height * 0.22f)
            lineTo(w(0.5f), size.height * (0.22f + 0.2f * pose.drop))
            lineTo(w(0.58f), size.height * (0.22f + 0.38f * pose.drop))
            lineTo(w(0.5f), size.height * (0.22f + 0.6f * pose.drop))
        }
        limb(crack, P.rockShade, w(0.02f))
    }
}

/** Los pedazos volando hacia afuera y cayendo; [progress] de 0 a 1. */
internal fun DrawScope.drawRockShards(progress: Float) {
    if (progress >= 1f) return
    SHARDS.forEachIndexed { index, vertices ->
        val points = listOf(CENTER) + vertices.map { OUTLINE[it] }
        val cx = points.map { it.first }.average().toFloat()
        val cy = points.map { it.second }.average().toFloat()
        val dx = (cx - CENTER.first) * 2.4f * progress
        val dy = (cy - CENTER.second) * 2.4f * progress + 0.5f * progress * progress
        val spin = (if (index % 2 == 0) 1 else -1) * 160f * progress
        val alpha = 1f - progress * progress
        translate(w(dx), size.height * dy) {
            rotate(spin, Offset(w(cx), size.height * cy)) {
                val path = polygon(points)
                drawPath(path, rockFill(), alpha = alpha)
                drawPath(path, P.ink, alpha = alpha, style = androidx.compose.ui.graphics.drawscope.Stroke(outlineWidth()))
            }
        }
    }
}
