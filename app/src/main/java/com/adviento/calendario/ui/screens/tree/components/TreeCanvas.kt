package com.adviento.calendario.ui.screens.tree.components

import com.adviento.calendario.ui.components.tree.PineTreeShapes
import com.adviento.calendario.ui.components.tree.drawBulb
import com.adviento.calendario.ui.components.tree.drawGarland
import com.adviento.calendario.ui.components.tree.drawLightsWire
import com.adviento.calendario.ui.components.tree.drawOrnament
import com.adviento.calendario.ui.components.tree.lightBulbs
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.domain.tree.TreeEditor
import com.adviento.calendario.domain.tree.TreeGeometry
import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.model.TreeItem
import com.adviento.calendario.model.TreePoint
import com.adviento.calendario.model.TreeState
import com.adviento.calendario.ui.screens.tree.TreeTool
import com.adviento.calendario.ui.theme.TreeColors
import kotlin.math.PI
import kotlin.math.sin

/** Cómo se ve el trazo mientras se dibuja. */
sealed interface StrokePreview {
    data class Garland(val colors: List<Color>, val width: GarlandWidth) : StrokePreview
    data object Lights : StrokePreview
}

/**
 * El árbol con sus adornos. Abajo, una capa que solo se redibuja cuando cambian los adornos;
 * arriba, las luces que titilan, el trazo en curso y la bolita que se está arrastrando.
 */
@Composable
fun TreeCanvas(
    items: List<TreeItem>,
    bitmaps: Map<String, ImageBitmap>,
    tool: TreeTool,
    strokePreview: StrokePreview?,
    lightsOn: Boolean,
    nightAmount: Float,
    reducedMotion: Boolean,
    contentDescription: String,
    onTap: (TreePoint) -> Unit,
    onMoveOrnament: (Long, TreePoint) -> Unit,
    onStrokeFinished: (List<TreePoint>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stroke = remember { mutableStateListOf<TreePoint>() }
    var dragged by remember { mutableStateOf<Pair<Long, TreePoint>?>(null) }
    val currentItems by rememberUpdatedState(items)
    val currentTap by rememberUpdatedState(onTap)
    val currentMove by rememberUpdatedState(onMoveOrnament)
    val currentStrokeFinished by rememberUpdatedState(onStrokeFinished)

    // Solo cambia al agarrar o soltar: arrastrar no redibuja la capa de abajo.
    val draggedId by remember { derivedStateOf { dragged?.first } }
    val lights = remember(items) { items.filterIsInstance<TreeItem.Lights>() }
    val pineCache = remember { PineCache() }

    Box(
        modifier
            .aspectRatio(TreeGeometry.ASPECT)
            // Dibujar cerca del borde no tiene que disparar el gesto de "atrás" del sistema.
            .systemGestureExclusion()
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(tool) {
                detectTapGestures { currentTap(it.normalized(size)) }
            }
            .pointerInput(tool) {
                when (tool) {
                    TreeTool.Ornaments -> detectDragGestures(
                        onDragStart = { start ->
                            val point = start.normalized(size)
                            dragged = TreeEditor.ornamentAt(TreeState(items = currentItems), point)?.let { it.id to point }
                        },
                        onDrag = { change, _ ->
                            dragged?.let { (id, _) ->
                                change.consume()
                                dragged = id to change.position.normalized(size)
                            }
                        },
                        onDragEnd = {
                            dragged?.let { (id, point) -> currentMove(id, point) }
                            dragged = null
                        },
                        onDragCancel = { dragged = null },
                    )
                    TreeTool.Garland, TreeTool.Lights -> detectDragGestures(
                        onDragStart = { start ->
                            stroke.clear()
                            stroke += start.normalized(size)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            stroke += change.position.normalized(size)
                        },
                        onDragEnd = {
                            currentStrokeFinished(stroke.toList())
                            stroke.clear()
                        },
                        onDragCancel = { stroke.clear() },
                    )
                    TreeTool.Eraser -> Unit
                }
            },
    ) {
        Spacer(
            Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithCache {
                    val pine = pineCache.shapesFor(size)
                    val bulbs = lights.associate { it.id to lightBulbs(it, size) }
                    onDrawBehind {
                        pine.draw(this)
                        for (item in items) {
                            when (item) {
                                is TreeItem.Ornament -> if (item.id != draggedId) {
                                    drawOrnament(bitmaps[item.ornamentId], TreePoint(item.x, item.y))
                                }
                                is TreeItem.Garland -> drawGarland(item.points, item.width, TreeColors.garland(item.colorDay), item.id)
                                is TreeItem.Lights -> {
                                    drawLightsWire(item.points)
                                    bulbs[item.id].orEmpty().forEach { drawBulb(it, glow = 0f, night = false) }
                                }
                            }
                        }
                        if (nightAmount > 0f) {
                            drawRect(TreeColors.nightVeil.copy(alpha = NIGHT_VEIL_ALPHA * nightAmount), blendMode = BlendMode.SrcAtop)
                        }
                    }
                },
        )
        if (lightsOn && lights.isNotEmpty()) {
            GlowingLights(lights, night = nightAmount > 0.5f, twinkle = !reducedMotion)
        }
        Canvas(Modifier.fillMaxSize()) {
            // De noche con las luces prendidas, la estrella queda fuera del velo y brilla.
            if (lightsOn && nightAmount > 0f) {
                val pine = pineCache.shapesFor(size)
                drawCircle(
                    Brush.radialGradient(
                        listOf(TreeColors.starLight.copy(alpha = 0.55f * nightAmount), Color.Transparent),
                        pine.starCenter,
                        pine.starRadius * 2.6f,
                    ),
                    radius = pine.starRadius * 2.6f,
                    center = pine.starCenter,
                )
                pine.drawStar(this, alpha = nightAmount)
            }
            // Mientras se dibuja ya se ve solo lo que va a quedar: lo que cae sobre el pino.
            if (stroke.size >= 2) {
                for (run in TreeEditor.strokeRuns(stroke)) {
                    when (strokePreview) {
                        is StrokePreview.Garland -> drawGarland(run, strokePreview.width, strokePreview.colors, seed = 0)
                        StrokePreview.Lights -> drawLightsWire(run)
                        null -> Unit
                    }
                }
            }
            dragged?.let { (id, point) ->
                val ornament = items.firstOrNull { it.id == id } as? TreeItem.Ornament
                ornament?.let { drawOrnament(bitmaps[it.ornamentId], point) }
            }
        }
    }
}

/** Lamparitas prendidas; cada una titila a su ritmo salvo con animaciones reducidas. */
@Composable
private fun GlowingLights(lights: List<TreeItem.Lights>, night: Boolean, twinkle: Boolean) {
    val time = if (twinkle) {
        val transition = rememberInfiniteTransition(label = "luces")
        transition.animateFloat(0f, 1f, infiniteRepeatable(tween(TWINKLE_MILLIS, easing = LinearEasing)), label = "titileo")
    } else {
        null
    }
    Spacer(
        Modifier
            .fillMaxSize()
            .drawWithCache {
                val bulbs = lights.flatMap { lightBulbs(it, size) }
                onDrawBehind {
                    val t = time?.value
                    for (bulb in bulbs) {
                        val glow = if (t == null) 1f else 0.6f + 0.4f * sin(2 * PI * (t * bulb.speed + bulb.phase)).toFloat()
                        drawBulb(bulb, glow, night)
                    }
                }
            },
    )
}

/** El pino se recalcula solo si cambia el tamaño del lienzo. */
private class PineCache {
    private var size: Size? = null
    private var shapes: PineTreeShapes? = null

    fun shapesFor(size: Size): PineTreeShapes =
        shapes?.takeIf { this.size == size } ?: PineTreeShapes(size).also {
            this.size = size
            shapes = it
        }
}

private fun Offset.normalized(size: IntSize) = TreePoint(x / size.width, y / size.height)

private const val NIGHT_VEIL_ALPHA = 0.5f
private const val TWINKLE_MILLIS = 4_800
