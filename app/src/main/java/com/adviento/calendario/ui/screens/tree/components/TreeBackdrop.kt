package com.adviento.calendario.ui.screens.tree.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.fillMaxSize
import com.adviento.calendario.ui.theme.TreeColors

/**
 * El living: pared con rayas suaves y piso de madera. [nightAmount] lo lleva a oscuras y
 * [glow], si hay luces prendidas, tiñe el cuarto con su color alrededor del árbol.
 */
@Composable
fun TreeBackdrop(nightAmount: Float, floorHeight: Float, glow: Color?, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val wallTop = lerp(TreeColors.wallTop, TreeColors.nightTop, nightAmount)
        val wallBottom = lerp(TreeColors.wallBottom, TreeColors.nightBottom, nightAmount)
        val floorTop = size.height - floorHeight
        drawRect(Brush.verticalGradient(listOf(wallTop, wallBottom), endY = floorTop))
        val stripe = size.width / STRIPES
        for (i in 0 until STRIPES step 2) {
            drawRect(
                TreeColors.wallStripe.copy(alpha = TreeColors.wallStripe.alpha * (1 - nightAmount)),
                topLeft = Offset(i * stripe, 0f),
                size = Size(stripe, floorTop),
            )
        }
        drawRect(
            Brush.verticalGradient(
                listOf(
                    lerp(TreeColors.floorEdge, TreeColors.nightFloorEdge, nightAmount),
                    lerp(TreeColors.floor, TreeColors.nightFloor, nightAmount),
                ),
                startY = floorTop,
                endY = size.height,
            ),
            topLeft = Offset(0f, floorTop),
            size = Size(size.width, floorHeight),
        )
        if (glow != null && nightAmount > 0f) {
            val center = Offset(size.width / 2, size.height * 0.55f)
            val radius = size.maxDimension * 0.6f
            drawCircle(
                Brush.radialGradient(listOf(glow.copy(alpha = 0.32f * nightAmount), Color.Transparent), center, radius),
                radius = radius,
                center = center,
            )
        }
    }
}

private const val STRIPES = 14

@Preview(widthDp = 360, heightDp = 480)
@Composable
private fun TreeBackdropPreview() {
    TreeBackdrop(nightAmount = 0f, floorHeight = 60f, glow = null, modifier = Modifier.fillMaxSize())
}
