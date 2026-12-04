package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val FLOWER_HEIGHT = 118.dp
private val FLOWER_WIDTH = FLOWER_HEIGHT * (175f / 260f)
private val CAN_HEIGHT = 66.dp
private val CAN_WIDTH = CAN_HEIGHT * (225f / 200f)
private val DANCE_FRAMES = listOf(0, 2, 1, 2)
private const val DANCE_FRAME_MILLIS = 300L
private const val FRAME_WORRIED = 3
private const val FRAME_CRYING = 4
private const val FRAME_WILTED = 5
private const val CAN_STILL = 0
private const val CAN_DRIP = 1
private const val CAN_POUR = 2

/** Parte de la regadera (de 0 a 1) donde cae el chorro: abajo a la izquierda del cuadro. */
private const val WATER_X = 0.14f
private const val WATER_BOTTOM = 0.95f

/**
 * Un girasol en maceta que baila contento y una regadera. Al llevar la regadera encima (arrastrándola
 * o tocándola), lo riega... y el girasol se marchita. Queda así hasta la próxima apertura.
 */
@Composable
fun SunflowerEgg(onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var flowerFrame by remember { mutableIntStateOf(0) }
    var canFrame by remember { mutableIntStateOf(CAN_STILL) }
    var watering by remember { mutableStateOf(false) }
    var wilted by remember { mutableStateOf(false) }

    LaunchedEffect(watering, wilted, reduced) {
        if (watering || wilted || reduced) return@LaunchedEffect
        var step = 0
        while (true) {
            flowerFrame = DANCE_FRAMES[step++ % DANCE_FRAMES.size]
            delay(DANCE_FRAME_MILLIS)
        }
    }

    BoxWithConstraints(modifier.fillMaxWidth().height(FLOWER_HEIGHT + 30.dp)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val flowerWidth = with(density) { FLOWER_WIDTH.toPx() }
        val flowerHeight = with(density) { FLOWER_HEIGHT.toPx() }
        val canWidth = with(density) { CAN_WIDTH.toPx() }
        val canHeight = with(density) { CAN_HEIGHT.toPx() }
        val margin = with(density) { 12.dp.toPx() }
        val flowerLeft = width * 0.36f - flowerWidth / 2
        val flowerTop = height - flowerHeight
        val home = Offset(width - margin - canWidth, height - canHeight)
        // El chorro cae sobre la cara del girasol.
        val pour = Offset(
            flowerLeft + flowerWidth / 2 - canWidth * WATER_X,
            flowerTop + flowerHeight * 0.24f - canHeight * WATER_BOTTOM,
        )
        val can = remember(home) { Animatable(home, Offset.VectorConverter) }

        fun water() {
            if (watering || wilted) {
                scope.launch { can.animateTo(home, tween(250)) }
                return
            }
            watering = true
            onFound()
            scope.launch {
                can.animateTo(pour, tween(if (reduced) 1 else 450, easing = FastOutSlowInEasing))
                canFrame = CAN_DRIP
                flowerFrame = DANCE_FRAMES[0]
                delay(if (reduced) 200 else 500)
                canFrame = CAN_POUR
                listOf(FRAME_WORRIED to 650L, FRAME_CRYING to 900L, FRAME_WILTED to 900L).forEach { (frame, wait) ->
                    flowerFrame = frame
                    delay(if (reduced) 150 else wait)
                }
                canFrame = CAN_STILL
                wilted = true
                can.animateTo(home, tween(if (reduced) 1 else 500, easing = FastOutSlowInEasing))
                watering = false
            }
        }

        SpriteFrame(
            sheet = EggAnimations.Sunflower,
            frame = flowerFrame,
            contentDescription = stringResource(if (wilted) R.string.egg_sunflower_wilted else R.string.egg_sunflower_name),
            modifier = Modifier
                .offset { IntOffset(flowerLeft.roundToInt(), flowerTop.roundToInt()) }
                .size(width = FLOWER_WIDTH, height = FLOWER_HEIGHT),
        )
        Box(
            Modifier
                .zIndex(1f)
                .offset { IntOffset(can.value.x.roundToInt(), can.value.y.roundToInt()) }
                .size(width = CAN_WIDTH, height = CAN_HEIGHT)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            val center = can.value + Offset(canWidth / 2, canHeight / 2)
                            val flower = Offset(flowerLeft + flowerWidth / 2, flowerTop + flowerHeight / 2)
                            if ((center - flower).getDistance() < flowerHeight * 0.75f) {
                                water()
                            } else {
                                scope.launch { can.animateTo(home, tween(250)) }
                            }
                        },
                    ) { change, drag ->
                        if (watering) return@detectDragGestures
                        change.consume()
                        scope.launch { can.snapTo(can.value + drag) }
                    }
                }
                .eggClickable(stringResource(R.string.egg_sunflower_water)) { water() },
        ) {
            SpriteFrame(
                sheet = EggAnimations.WateringCan,
                frame = canFrame,
                contentDescription = stringResource(R.string.egg_sunflower_can),
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}
