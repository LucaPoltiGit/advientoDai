package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.art.SHEEP_ASPECT
import com.adviento.calendario.ui.eastereggs.art.SheepPose
import com.adviento.calendario.ui.eastereggs.art.drawOscar
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SHEEP_HEIGHT = 104.dp
private val SHEEP_WIDTH = SHEEP_HEIGHT * SHEEP_ASPECT
private val WALK_SPEED = 38.dp
private const val STEP_MILLIS = 640L
private val HOP_HEIGHT = 10.dp

/**
 * Oscar, una oveja de boina azul y bufanda a cuadros que pasea libre: camina, cada tanto se agacha,
 * arranca pasto y lo mastica. Al tocarla suena `oscar.mp3` y se pone contenta: cara feliz y saltitos.
 * Dibujo vectorial propio ([drawOscar]): patas, cabeza, boca, ojos y bufanda se mueven por separado.
 */
@Composable
fun SheepEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    var step by remember { mutableFloatStateOf(0f) }
    var walking by remember { mutableStateOf(false) }
    var jaw by remember { mutableFloatStateOf(0f) }
    var blink by remember { mutableFloatStateOf(0f) }
    var grassInMouth by remember { mutableStateOf(false) }
    val head = remember { Animatable(0f) }
    val tuft = remember { Animatable(0f) }
    val hop = remember { Animatable(0f) }
    var facingRight by remember { mutableStateOf(false) }
    var happy by remember { mutableStateOf(false) }

    LaunchedEffect(reduced) {
        if (reduced) return@LaunchedEffect
        while (true) {
            delay(Random.nextLong(2_200, 4_800))
            blink = 1f
            delay(130)
            blink = 0f
        }
    }

    BoxWithConstraints(modifier.fillMaxWidth().height(SHEEP_HEIGHT + 8.dp)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val sheepWidth = with(density) { SHEEP_WIDTH.toPx() }
        val sheepHeight = with(density) { SHEEP_HEIGHT.toPx() }
        val margin = with(density) { 4.dp.toPx() }
        val minX = margin
        val maxX = (width - margin - sheepWidth).coerceAtLeast(minX)
        val x = remember(minX, maxX) { Animatable((minX + maxX) * 0.6f) }

        LaunchedEffect(happy, reduced, minX, maxX) {
            if (happy || reduced) return@LaunchedEffect
            val speed = with(density) { WALK_SPEED.toPx() }
            var first = true
            try {
                while (true) {
                    val roll = Random.nextFloat()
                    when {
                        first || roll < 0.55f -> {
                            first = false
                            val target = walkTarget(x.value, minX, maxX, sheepWidth * 0.5f)
                            val distance = abs(target - x.value)
                            if (distance >= 1f) {
                                facingRight = target > x.value
                                coroutineScope {
                                    val legs = launch {
                                        walking = true
                                        val start = withFrameMillis { it }
                                        while (true) {
                                            withFrameMillis { now -> step = ((now - start) % STEP_MILLIS) / STEP_MILLIS.toFloat() }
                                        }
                                    }
                                    x.animateTo(target, tween((distance / speed * 1_000).toInt(), easing = LinearEasing))
                                    legs.cancel()
                                }
                                walking = false
                            }
                        }
                        roll < 0.88f -> graze(head, tuft, setJaw = { jaw = it }, setGrass = { grassInMouth = it })
                        else -> delay(Random.nextLong(600, 1_400))
                    }
                }
            } finally {
                walking = false
            }
        }

        Box(
            Modifier
                .offset { IntOffset(x.value.roundToInt(), (height - sheepHeight).roundToInt()) }
                .size(width = SHEEP_WIDTH, height = SHEEP_HEIGHT)
                .eggClickable(stringResource(R.string.egg_sheep_name)) {
                    if (happy) return@eggClickable
                    happy = true
                    onFound()
                    scope.launch {
                        grassInMouth = false
                        jaw = 0f
                        coroutineScope {
                            launch { tuft.animateTo(0f, tween(200)) }
                            launch { head.animateTo(0f, tween(if (reduced) 0 else 250)) }
                            val session = clips.play(EggClip.Oscar)
                            // No habla: se pone contenta y da saltitos mientras suena el audio.
                            val hops = if (reduced) {
                                null
                            } else {
                                launch {
                                    while (true) {
                                        hop.animateTo(1f, tween(170, easing = FastOutSlowInEasing))
                                        hop.animateTo(0f, tween(210, easing = LinearEasing))
                                        delay(Random.nextLong(180, 420))
                                    }
                                }
                            }
                            session.awaitEnd()
                            hops?.cancel()
                            hop.snapTo(0f)
                        }
                        happy = false
                    }
                }
                .graphicsLayer { translationY = -hop.value * HOP_HEIGHT.toPx() },
        ) {
            OscarDrawing(
                pose = SheepPose(
                    step = step,
                    walking = walking,
                    head = head.value,
                    jaw = jaw,
                    blink = blink,
                    tuft = tuft.value,
                    grassInMouth = grassInMouth,
                    happy = happy,
                ),
                faceRight = facingRight,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

/** Oscar dibujado en la [pose] pedida; mira a la izquierda salvo con [faceRight]. */
@Composable
fun OscarDrawing(pose: SheepPose, modifier: Modifier = Modifier, faceRight: Boolean = false) {
    Canvas(modifier.graphicsLayer { scaleX = if (faceRight) -1f else 1f }) { drawOscar(pose) }
}

/** Crece la matita, baja la cabeza, arranca pasto, sube y lo mastica. */
private suspend fun graze(head: Animatable<Float, *>, tuft: Animatable<Float, *>, setJaw: (Float) -> Unit, setGrass: (Boolean) -> Unit) {
    tuft.animateTo(1f, tween(260))
    head.animateTo(1f, tween(560, easing = FastOutSlowInEasing))
    repeat(Random.nextInt(2, 4)) {
        setJaw(0.7f)
        delay(160)
        setJaw(0f)
        delay(Random.nextLong(200, 420))
    }
    setGrass(true)
    tuft.animateTo(0.45f, tween(120))
    coroutineScope {
        launch { tuft.animateTo(0f, tween(420, delayMillis = 200)) }
        head.animateTo(0f, tween(520, easing = FastOutSlowInEasing))
    }
    repeat(Random.nextInt(4, 8)) { i ->
        setJaw(if (i % 2 == 0) 0.6f else 0.1f)
        delay(230)
    }
    setJaw(0f)
    setGrass(false)
}
