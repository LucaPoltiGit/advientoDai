package com.adviento.calendario.ui.components.tree

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import com.adviento.calendario.domain.tree.TreeGeometry
import com.adviento.calendario.ui.theme.TreeColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Pino de cinco pisos inspirado en un abeto pintado: cada piso es una falda de ramas caídas,
 * con plumas de agujas más claras en las puntas. Las formas se calculan una vez por tamaño.
 */
class PineTreeShapes(size: Size) {
    private val w = size.width
    private val h = size.height

    private class Tier(val skirt: Path, val top: Float, val bottom: Float, val fronds: List<Frond>)
    private class Frond(val outline: Path, val spine: Path, val base: Offset, val tip: Offset, val shade: Int)

    private val tiers: List<Tier>
    private val trunk: Path
    private val star: Path
    private val starShine: Path
    val starCenter: Offset
    val starRadius: Float
    private val trunkTop: Float
    private val trunkBottom: Float

    init {
        val random = Random(SEED)
        tiers = TreeGeometry.TIERS.mapIndexed { index, tier -> buildTier(index, tier.top, tier.bottom, tier.halfWidth, random) }
        trunkTop = TreeGeometry.TRUNK_TOP * h
        trunkBottom = TreeGeometry.TRUNK_BOTTOM * h
        trunk = Path().apply {
            moveTo((0.5f - TreeGeometry.TRUNK_HALF_WIDTH * 0.82f) * w, trunkTop)
            lineTo((0.5f + TreeGeometry.TRUNK_HALF_WIDTH * 0.82f) * w, trunkTop)
            quadraticTo(0.55f * w, 0.93f * h, 0.565f * w, trunkBottom)
            quadraticTo(0.5f * w, trunkBottom + 0.006f * h, 0.435f * w, trunkBottom)
            quadraticTo(0.45f * w, 0.93f * h, (0.5f - TreeGeometry.TRUNK_HALF_WIDTH * 0.82f) * w, trunkTop)
            close()
        }
        starCenter = Offset(0.5f * w, 0.062f * h)
        starRadius = 0.075f * w
        star = starPath(starCenter, starRadius, starRadius * 0.45f)
        starShine = starPath(starCenter + Offset(-starRadius * 0.08f, -starRadius * 0.1f), starRadius * 0.45f, starRadius * 0.2f)
    }

    /** [groundShadow]: la sombra del piso; en la casa no va porque cada mueble ya lleva la suya. */
    fun draw(scope: DrawScope, groundShadow: Boolean = true) = with(scope) {
        if (groundShadow) {
            drawOval(
                TreeColors.groundShadow,
                topLeft = Offset(0.2f * w, trunkBottom - 0.018f * h),
                size = Size(0.6f * w, 0.036f * h),
            )
        }
        drawPath(
            trunk,
            Brush.horizontalGradient(listOf(TreeColors.trunk, TreeColors.trunkLight, TreeColors.trunk), 0.43f * w, 0.57f * w),
        )
        // De abajo hacia arriba: cada piso tapa el arranque del de abajo.
        for (tier in tiers.asReversed()) {
            drawPath(
                tier.skirt,
                Brush.verticalGradient(
                    0f to TreeColors.pineShadow,
                    0.55f to TreeColors.pineDeep,
                    1f to TreeColors.pineMid,
                    startY = tier.top,
                    endY = tier.bottom,
                ),
            )
            for (frond in tier.fronds) {
                val colors = when (frond.shade) {
                    0 -> listOf(TreeColors.pineShadow, TreeColors.pineDeep, TreeColors.pineMid)
                    1 -> listOf(TreeColors.pineDeep, TreeColors.pineMid, TreeColors.pineLeaf)
                    else -> listOf(TreeColors.pineMid, TreeColors.pineLeaf, TreeColors.pineTip, TreeColors.pineFrost)
                }
                drawPath(frond.outline, Brush.linearGradient(colors, frond.base, frond.tip))
                drawPath(
                    frond.spine,
                    TreeColors.pineShadow.copy(alpha = 0.45f),
                    style = Stroke(width = 0.0035f * w, cap = StrokeCap.Round),
                )
            }
        }
        drawStar(this)
    }

    /** La estrella de la punta; [alpha] permite volver a pintarla encima, brillando, en el modo noche. */
    fun drawStar(scope: DrawScope, alpha: Float = 1f) = with(scope) {
        drawPath(star, TreeColors.starEdge, alpha = alpha, style = Stroke(width = 0.012f * w))
        drawPath(star, Brush.radialGradient(listOf(TreeColors.starLight, TreeColors.star), starCenter, starRadius), alpha = alpha)
        drawPath(starShine, TreeColors.starLight.copy(alpha = 0.7f * alpha))
    }

    private fun buildTier(index: Int, topRatio: Float, bottomRatio: Float, halfWidthRatio: Float, random: Random): Tier {
        val cx = 0.5f * w
        val top = topRatio * h
        val bottom = bottomRatio * h
        val half = halfWidthRatio * w
        val height = bottom - top
        // Las puntas de los costados quedan más altas que el centro de la falda.
        fun hemY(dx: Float) = bottom - 0.16f * height * (abs(dx) / half).pow(2)

        val scallops = 5 + index * 2
        val skirt = Path().apply {
            moveTo(cx, top)
            quadraticTo(cx - half * 0.35f, top + height * 0.45f, cx - half, hemY(-half))
            for (k in 0 until scallops) {
                val x0 = cx - half + 2 * half * k / scallops
                val x1 = cx - half + 2 * half * (k + 1) / scallops
                val mid = (x0 + x1) / 2
                quadraticTo(mid, hemY(mid - cx) + height * 0.11f, x1, hemY(x1 - cx))
            }
            quadraticTo(cx + half * 0.35f, top + height * 0.45f, cx, top)
            close()
        }

        val fronds = buildList {
            // Tres filas superpuestas: atrás oscuras y cortas, adelante largas con la punta clara.
            addRow(this, cx, half, scallops + 2, top + height * 0.3f, height * 0.4f, shade = 0, random, hemY = ::hemY)
            addRow(this, cx, half, scallops + 1, top + height * 0.48f, height * 0.42f, shade = 1, random, hemY = ::hemY)
            addRow(this, cx, half, scallops, top + height * 0.64f, height * 0.42f, shade = 2, random, hemY = ::hemY)
        }
        return Tier(skirt, top, bottom, fronds)
    }

    private fun addRow(
        into: MutableList<Frond>,
        cx: Float,
        half: Float,
        count: Int,
        baseY: Float,
        length: Float,
        shade: Int,
        random: Random,
        hemY: (Float) -> Float,
    ) {
        for (k in 0 until count) {
            val spread = (k + 0.5f + (random.nextFloat() - 0.5f) * 0.3f) / count * 2f - 1f
            val reach = 0.62f + 0.14f * shade
            val baseX = cx + spread * half * reach * 0.55f
            val tipX = cx + spread * half * reach + (random.nextFloat() - 0.5f) * half * 0.06f
            val tipY = minOf(hemY(tipX - cx) + length * 0.05f, baseY + length) - length * 0.14f * (2 - shade)
            val base = Offset(baseX, baseY - length * 0.15f * (1 - abs(spread)))
            val tip = Offset(tipX, tipY)
            val width = length * 0.19f * (0.85f + random.nextFloat() * 0.3f)
            into += frond(base, tip, width, shade, random)
        }
    }

    /** Pluma de agujas: lomo curvo con bordes en serrucho que se afinan hacia la punta. */
    private fun frond(base: Offset, tip: Offset, maxWidth: Float, shade: Int, random: Random): Frond {
        val dx = tip.x - base.x
        val dy = tip.y - base.y
        val length = sqrt(dx * dx + dy * dy)
        val dir = Offset(dx / length, dy / length)
        val normal = Offset(-dir.y, dir.x)
        // La punta se levanta un poco hacia afuera, como en las ramas de abeto.
        val curl = maxWidth * 0.5f * (if (dx >= 0) -1 else 1)
        fun spineAt(t: Float) = base + dir * (length * t) + normal * (curl * t * t)

        val steps = 12
        val left = ArrayList<Offset>()
        val right = ArrayList<Offset>()
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val profile = sin(PI * t.coerceAtMost(0.98f)).toFloat().pow(0.7f) * (1f - 0.35f * t)
            val notch = if (i % 2 == 0) 1f else 0.6f
            val wobble = 0.9f + random.nextFloat() * 0.2f
            val p = spineAt(t)
            left += p + normal * (maxWidth * profile * notch * wobble)
            right += p - normal * (maxWidth * profile * notch * wobble)
        }
        val outline = Path().apply {
            moveTo(base.x, base.y)
            left.forEach { lineTo(it.x, it.y) }
            val end = spineAt(1.04f)
            lineTo(end.x, end.y)
            right.asReversed().forEach { lineTo(it.x, it.y) }
            close()
        }
        val spine = Path().apply {
            moveTo(base.x, base.y)
            for (i in 1..steps) spineAt(i / steps.toFloat()).let { lineTo(it.x, it.y) }
        }
        return Frond(outline, spine, base, spineAt(1f), shade)
    }

    private fun starPath(center: Offset, outer: Float, inner: Float) = Path().apply {
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) outer else inner
            val angle = -PI / 2 + i * PI / 5
            val x = center.x + (radius * cos(angle)).toFloat()
            val y = center.y + (radius * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    private companion object {
        const val SEED = 2026
    }
}
