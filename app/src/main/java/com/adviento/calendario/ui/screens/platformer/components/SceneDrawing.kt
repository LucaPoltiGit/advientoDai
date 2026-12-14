package com.adviento.calendario.ui.screens.platformer.components

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.TileType
import kotlin.math.ceil
import kotlin.math.floor
import com.adviento.calendario.ui.components.game16.SceneArt
import com.adviento.calendario.ui.components.game16.SceneGeometry

/** Qué parte del nivel se ve: esquina de arriba a la izquierda en bloques y tamaño del bloque en px. */
data class Camera(val x: Float, val y: Float, val unit: Float) {
    fun sx(worldX: Float) = (worldX - x) * unit
    fun sy(worldY: Float) = (worldY - y) * unit
}

/** Px que se recortan de las piezas que se repiten: el borde del recorte queda más claro. */
private const val CUT_INSET = 3

/**
 * Dibuja [image] estirada al rectángulo dado. Bordes redondeados hacia afuera (sin rayitas entre
 * bloques) y [inset] px de la imagen recortados de cada lado (saca el borde claro del recorte).
 */
fun DrawScope.drawBitmap(
    image: ImageBitmap,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    alpha: Float = 1f,
    inset: Int = 0,
    mirror: Boolean = false,
) {
    val l = floor(left).toInt()
    val t = floor(top).toInt()
    val r = ceil(left + width).toInt()
    val b = ceil(top + height).toInt()
    val draw = {
        drawImage(
            image = image,
            srcOffset = IntOffset(inset, inset),
            srcSize = IntSize(image.width - 2 * inset, image.height - 2 * inset),
            dstOffset = IntOffset(l, t),
            dstSize = IntSize((r - l).coerceAtLeast(1), (b - t).coerceAtLeast(1)),
            alpha = alpha,
            filterQuality = FilterQuality.Medium,
        )
    }
    if (mirror) scale(-1f, 1f, pivot = Offset((l + r) / 2f, (t + b) / 2f)) { draw() } else draw()
}

/** Repite [image] hacia los costados, espejando una copia sí y otra no para que empalme. */
private fun DrawScope.drawRepeated(image: ImageBitmap, shift: Float, top: Float, width: Float, height: Float) {
    val period = width * 2
    var x = -(shift.mod(period))
    var mirror = false
    while (x < size.width) {
        drawBitmap(image, x, top, width, height, mirror = mirror)
        x += width
        mirror = !mirror
    }
}

/** Cuánto más ancho que la pantalla se dibuja el cielo: eso es lo que se corre de punta a punta del nivel. */
private const val FAR_EXTRA_WIDTH = 1.15f

/** Cuánto se oscurece el color de abajo del fondo medio al seguir hacia abajo. */
private const val SHADE = 0.3f

/**
 * Cielo y fondo medio, que se mueven más lento que el nivel (profundidad). El cielo va en una sola
 * copia, apoyada arriba, que recorre su ancho a lo largo de todo el nivel: repetido se veían dos lunas.
 */
fun DrawScope.drawBackdrop(scene: SceneArt, camera: Camera, levelWidth: Int, groundRow: Int) {
    scene.far?.let { far ->
        val scale = maxOf(size.height / far.height, size.width * FAR_EXTRA_WIDTH / far.width)
        val width = far.width * scale
        val viewWidth = size.width / camera.unit
        val progress = if (levelWidth > viewWidth) (camera.x / (levelWidth - viewWidth)).coerceIn(0f, 1f) else 0f
        val height = far.height * scale
        val top = if (scene.farAtBottom) size.height - height else 0f
        drawBitmap(far, -(width - size.width) * progress, top, width, height)
    }
    scene.mid?.let { mid ->
        val scale = size.height * 0.9f / mid.height
        val width = mid.width * scale
        val height = mid.height * scale
        val bottom = camera.sy(groundRow + 0.5f)
        drawRepeated(mid, camera.x * camera.unit * 0.45f, bottom - height, width, height)
        // Debajo sigue con el color de su última fila: si no, en los pozos se veía dónde se cortaba.
        val fill = scene.midBottomColor
        if (fill != null && bottom < size.height) {
            // De ese color hacia oscuro: un callejón en sombra, no un bloque liso.
            val dark = Color(fill.red * SHADE, fill.green * SHADE, fill.blue * SHADE)
            val brush = Brush.verticalGradient(listOf(fill, dark), startY = bottom, endY = bottom + camera.unit * 1.5f)
            drawRect(brush, Offset(0f, bottom - 1f), Size(size.width, size.height - bottom + 1f))
        }
    }
}

/**
 * Sombra de los pozos (columnas sin suelo abajo de todo): va de transparente, a la altura del piso,
 * hasta [color] en el borde de abajo. Se dibuja antes de los bloques, así los bordes quedan encima.
 */
fun DrawScope.drawPits(level: PlatformerLevel, camera: Camera, color: Color) {
    val row = level.height - 2
    val top = camera.sy(row + 0.15f)
    val bottom = camera.sy(level.height.toFloat()).coerceAtLeast(size.height)
    if (top >= size.height) return
    val brush = Brush.verticalGradient(0f to color.copy(alpha = 0.45f), 0.25f to color.copy(alpha = 0.9f), 1f to color, startY = top, endY = bottom)
    val x0 = floor(camera.x).toInt().coerceAtLeast(0)
    val x1 = ceil(camera.x + size.width / camera.unit).toInt().coerceAtMost(level.width - 1)
    for (x in x0..x1) {
        if (level.tile(x, row) == TileType.Ground || level.tile(x, row + 1) == TileType.Ground) continue
        val left = floor(camera.sx(x.toFloat()))
        drawRect(brush, Offset(left, top), Size(ceil(camera.sx(x + 1f)) - left, bottom - top))
    }
}

private fun variant(x: Int, y: Int) = ((x * 73856093) xor (y * 19349663)).mod(5) == 0

/** Dibuja los bloques fijos que entran en pantalla. */
fun DrawScope.drawTiles(level: PlatformerLevel, scene: SceneArt, camera: Camera) {
    val x0 = floor(camera.x).toInt() - 1
    val x1 = ceil(camera.x + size.width / camera.unit).toInt() + 1
    val y0 = floor(camera.y).toInt() - 1
    val y1 = ceil(camera.y + size.height / camera.unit).toInt() + 1
    for (y in y0..y1) for (x in x0..x1) {
        when (level.tile(x, y)) {
            TileType.Ground -> drawGround(level, scene, camera, x, y)
            TileType.Platform -> drawPlatform(level, scene, camera, x, y)
            TileType.Brick -> if (scene.brickStack != null) drawStackedBrick(level, scene, camera, x, y) else scene.tiles["brick"]?.let { brick ->
                val s = camera.unit / scene.geometry.tilePx
                val left = camera.sx(x + 0.5f) - brick.width * s / 2
                val bottom = camera.sy(y + 1f)
                drawBitmap(brick.bitmap, left, bottom - brick.height * s, brick.width * s, brick.height * s)
            }
            TileType.Empty -> Unit
        }
    }
}

/**
 * Un ladrillo que se apila (la chimenea de los techos): del ancho de un bloque, la tapa solo en el de
 * arriba de la pila (con la nieve a la altura donde se pisa) y el cuerpo de ladrillos repetido hacia abajo,
 * siguiendo desde la tapa (así las hileras empalman de un bloque al otro).
 */
private fun DrawScope.drawStackedBrick(level: PlatformerLevel, scene: SceneArt, camera: Camera, x: Int, y: Int) {
    val stack = scene.brickStack ?: return
    val image = scene.tiles["brick"]?.bitmap ?: return
    val u = camera.unit
    val k = u / (stack.right - stack.left)
    val left = camera.sx(x + 0.5f) - (stack.left + stack.right) / 2f * k
    val cellTop = camera.sy(y.toFloat())
    var runTop = y
    while (level.tile(x, runTop - 1) == TileType.Brick) runTop--
    val runTopPx = camera.sy(runTop.toFloat())
    val bodyStart = runTopPx + (stack.bodyTop - stack.ledge) * k
    val bodyHeight = (stack.bodyBottom - stack.bodyTop) * k
    clipRect(left - 1f, maxOf(cellTop, bodyStart), left + image.width * k + 1f, cellTop + u + 1f) {
        var top = bodyStart + floor((maxOf(cellTop, bodyStart) - bodyStart) / bodyHeight) * bodyHeight
        while (top < cellTop + u) {
            drawRegion(image, 0, stack.bodyTop, image.width, stack.bodyBottom, left, top, k)
            top += bodyHeight
        }
    }
    if (runTop == y) drawRegion(image, 0, 0, image.width, stack.bodyTop + 1, left, cellTop - stack.ledge * k, k)
}

/** Dibuja la parte [x0]..[x1], [y0]..[y1] de [image] con su esquina en ([left], [top]), escalada [k]. */
private fun DrawScope.drawRegion(image: ImageBitmap, x0: Int, y0: Int, x1: Int, y1: Int, left: Float, top: Float, k: Float) {
    val l = floor(left).toInt()
    val t = floor(top).toInt()
    drawImage(
        image = image,
        srcOffset = IntOffset(x0, y0),
        srcSize = IntSize(x1 - x0, y1 - y0),
        dstOffset = IntOffset(l, t),
        dstSize = IntSize(ceil(left + (x1 - x0) * k).toInt() - l, ceil(top + (y1 - y0) * k).toInt() - t),
        filterQuality = FilterQuality.Medium,
    )
}

/**
 * Una celda de suelo. Cada pieza va donde estaba en la hoja respecto de la línea donde se camina
 * ([SceneGeometry.walkY]) o del borde de arriba del relleno ([SceneGeometry.fillTopY]).
 */
private fun DrawScope.drawGround(level: PlatformerLevel, scene: SceneArt, camera: Camera, x: Int, y: Int) {
    val g = scene.geometry
    val s = camera.unit / g.tilePx
    val u = camera.unit
    val left = camera.sx(x.toFloat())
    val top = camera.sy(y.toFloat())
    val isTop = level.tile(x, y - 1) != TileType.Ground
    val openLeft = x > 0 && level.tile(x - 1, y) != TileType.Ground
    val openRight = x < level.width - 1 && level.tile(x + 1, y) != TileType.Ground
    val fill = scene.tiles[if (variant(x, y)) "fill_2" else "fill_1"]
    val surface = scene.tiles[if (variant(x + 7, y)) "surface_2" else "surface_1"]

    // Relleno y superficie del medio, recortados donde va un borde. El relleno puede bajar un poco
    // de su celda (depósito: la superficie y el relleno son un mismo bloque dibujado).
    val clipLeft = if (openLeft) left + 0.4f * u else left - 1f
    val clipRight = if (openRight) left + 0.6f * u else left + u + 1f
    if (!(openLeft && openRight)) {
        clipRect(clipLeft, top - u, clipRight, top + 2 * u) {
            fill?.let { drawBitmap(it.bitmap, left, top + (it.y0 - g.fillTopY) * s, u, u, inset = CUT_INSET) }
            if (isTop) surface?.let {
                drawBitmap(it.bitmap, left, top + (it.y0 - g.walkY) * s, u, it.height * s, inset = CUT_INSET)
            }
        }
    }
    if (openLeft) drawEdge(scene, "fill_left", "surface_left", left - g.edgeOut * s, top, s, isTop, alignRight = false)
    if (openRight) drawEdge(scene, "fill_right", "surface_right", left + u + g.edgeOut * s, top, s, isTop, alignRight = true)
}

/**
 * Borde del suelo: el relleno con su contorno y, si es la fila de arriba, la superficie que cae por el
 * costado. [anchorX] es el lado de afuera del relleno; las dos piezas se ubican como estaban en la hoja.
 */
private fun DrawScope.drawEdge(
    scene: SceneArt,
    fillName: String,
    surfaceName: String,
    anchorX: Float,
    top: Float,
    s: Float,
    isTop: Boolean,
    alignRight: Boolean,
) {
    val g = scene.geometry
    val fill = scene.tiles[fillName] ?: return
    val fillLeft = if (alignRight) anchorX - fill.width * s else anchorX
    drawBitmap(fill.bitmap, fillLeft, top + (fill.y0 - g.fillTopY) * s, fill.width * s, g.tilePx * s, inset = CUT_INSET)
    if (!isTop) return
    val surface = scene.tiles[surfaceName] ?: return
    val surfaceLeft = fillLeft + (surface.x0 - fill.x0) * s
    drawBitmap(
        surface.bitmap, surfaceLeft, top + (surface.y0 - g.walkY) * s, surface.width * s, surface.height * s,
        inset = CUT_INSET,
    )
}

private fun DrawScope.drawPlatform(level: PlatformerLevel, scene: SceneArt, camera: Camera, x: Int, y: Int) {
    val g = scene.geometry
    val s = camera.unit / g.tilePx
    val u = camera.unit
    val left = camera.sx(x.toFloat())
    val top = camera.sy(y.toFloat()) - 0.12f * u
    val openLeft = level.tile(x - 1, y) != TileType.Platform
    val openRight = level.tile(x + 1, y) != TileType.Platform
    val mid = scene.tiles["platform_mid"]
    val clipLeft = if (openLeft) left + 0.6f * u else left - 1f
    val clipRight = if (openRight) left + 0.4f * u else left + u + 1f
    if (mid != null && clipRight > clipLeft) {
        clipRect(clipLeft, top - u, clipRight, top + u) {
            drawBitmap(mid.bitmap, left, top + (mid.y0 - g.platY) * s, u, mid.height * s, inset = CUT_INSET)
        }
    }
    if (openLeft) scene.tiles["platform_left"]?.let {
        drawBitmap(it.bitmap, left + 0.75f * u - it.width * s, top + (it.y0 - g.platY) * s, it.width * s, it.height * s, inset = CUT_INSET)
    }
    if (openRight) scene.tiles["platform_right"]?.let {
        drawBitmap(it.bitmap, left + 0.25f * u, top + (it.y0 - g.platY) * s, it.width * s, it.height * s, inset = CUT_INSET)
    }
}

/** Adornos que no se tocan; [front] elige los de adelante o los de atrás de los personajes. */
fun DrawScope.drawDecorations(decorations: List<Decoration>, scene: SceneArt, camera: Camera, front: Boolean) {
    for (d in decorations) {
        if (d.front != front) continue
        val image = scene.decorations[d.name] ?: continue
        val height = d.height * camera.unit
        val width = image.width * height / image.height
        val left = camera.sx(d.x) - width / 2
        if (left > size.width || left + width < 0) continue
        drawBitmap(image, left, camera.sy(d.y) - height, width, height)
    }
}
