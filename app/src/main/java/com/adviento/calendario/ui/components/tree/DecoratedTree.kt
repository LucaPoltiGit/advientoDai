package com.adviento.calendario.ui.components.tree

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.adviento.calendario.domain.tree.TreeGeometry
import com.adviento.calendario.model.TreeItem
import com.adviento.calendario.model.TreePoint
import com.adviento.calendario.model.TreeState
import com.adviento.calendario.ui.theme.TreeColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Ancho en px de la imagen del arbolito: alcanza para el mueble más grande sin ocupar mucha memoria. */
private const val TREE_IMAGE_WIDTH = 480

/**
 * El arbolito tal como está decorado en su pestaña, en una imagen con fondo transparente (es el mueble 27
 * de la casa). `null` mientras se arma; se rehace si cambia la decoración. [tree] en `null` no arma nada.
 */
@Composable
fun rememberDecoratedTree(tree: TreeState?): ImageBitmap? {
    val ids = remember(tree) { tree?.items.orEmpty().filterIsInstance<TreeItem.Ornament>().map { it.ornamentId }.toSet() }
    val ornaments by rememberOrnamentBitmaps(ids)
    val image by produceState<ImageBitmap?>(null, tree, ornaments) {
        value = tree?.let { withContext(Dispatchers.Default) { drawTreeImage(it, ornaments) } }
    }
    return image
}

private fun drawTreeImage(tree: TreeState, ornaments: Map<String, ImageBitmap>): ImageBitmap {
    val size = Size(TREE_IMAGE_WIDTH.toFloat(), TREE_IMAGE_WIDTH / TreeGeometry.ASPECT)
    val image = ImageBitmap(size.width.toInt(), size.height.toInt())
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), size) {
        PineTreeShapes(size).draw(this, groundShadow = false)
        for (item in tree.items) {
            when (item) {
                is TreeItem.Ornament -> drawOrnament(ornaments[item.ornamentId], TreePoint(item.x, item.y))
                is TreeItem.Garland -> drawGarland(item.points, item.width, TreeColors.garland(item.colorDay), item.id)
                is TreeItem.Lights -> {
                    drawLightsWire(item.points)
                    lightBulbs(item, size).forEach { drawBulb(it, glow = if (tree.lightsOn) 1f else 0f, night = false) }
                }
            }
        }
    }
    return image
}
