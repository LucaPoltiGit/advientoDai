package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.EggGif
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import com.adviento.calendario.ui.theme.EggPalette
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val STAGE_HEIGHT = 150.dp
private val DUCK_HEIGHT = 92.dp
private val DUCK_WIDTH = DUCK_HEIGHT * (197f / 200f)
private val DANCE_ASPECT = 129f / 200f
private val EDGE = 8.dp
private val EXTRA_MIN = 52.dp
private val EXTRA_MAX = 118.dp

/** Desde cuándo baila Onini y cuándo se suma cada pato del coro (milisegundos del audio, medidos en Ableton). */
private const val DANCE_FROM_MILLIS = 3_000L
private val EXTRA_DUCK_MILLIS = listOf(6_030L, 9_019L, 12_020L, 15_000L, 18_030L, 21_050L, 24_040L)

private const val SEEDS = 7
private const val FRAME_STAND = 0
private val CHEW_FRAMES = listOf(7, 8)

/** Un pato del coro: dónde (0 a 1 del ancho libre), qué tan grande y si mira para el otro lado. */
private data class ExtraDuck(val x: Float, val height: Dp, val mirrored: Boolean)

/**
 * Onini: un pato come semillas en una esquina. Al tocarlo suena `onionioni.mp3`: se queda parado,
 * a los 3 s se pone a bailar (GIF) y en cada entrada del coro aparece un pato más, en un lugar y un
 * tamaño al azar. Mientras tanto la pantalla se tiñe de una luz celeste y azul ([onMoodLight]).
 * Cuando termina el audio se van los demás y Onini vuelve a su esquina a comer.
 */
@Composable
fun DuckEgg(playClip: ClipPlayer, onMoodLight: (Boolean) -> Unit, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    val mood by rememberUpdatedState(onMoodLight)
    val onLeft = remember { Random.nextBoolean() }
    var frame by remember { mutableIntStateOf(FRAME_STAND) }
    var seeds by remember { mutableIntStateOf(SEEDS) }
    var singing by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }
    val choir = remember { mutableStateOf(emptyList<ExtraDuck>()) }

    DisposableEffect(Unit) { onDispose { mood(false) } }

    // Come tranquilo: parado un rato, picotea una semilla y mastica. Cuando se acaban, caen nuevas.
    LaunchedEffect(singing, reduced) {
        frame = FRAME_STAND
        if (singing || reduced) return@LaunchedEffect
        while (true) {
            delay(Random.nextLong(900, 2_200))
            if (seeds == 0) {
                delay(1_200)
                seeds = SEEDS
                continue
            }
            listOf(1 to 170L, 2 to 200L, 3 to 230L).forEach { (f, millis) ->
                frame = f
                delay(millis)
            }
            seeds -= 1
            frame = 2
            delay(150)
            frame = 4
            delay(200)
            repeat(Random.nextInt(3, 6)) { i ->
                frame = CHEW_FRAMES[i % 2]
                delay(170)
            }
            frame = if (Random.nextBoolean()) 5 else 6
            delay(500)
            frame = FRAME_STAND
        }
    }

    BoxWithConstraints(modifier.fillMaxWidth().height(STAGE_HEIGHT)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val edge = with(density) { EDGE.toPx() }
        val duckWidth = with(density) { DUCK_WIDTH.toPx() }
        val duckHeight = with(density) { DUCK_HEIGHT.toPx() }
        val duckX = if (onLeft) edge else width - edge - duckWidth

        // Semillas en el piso, delante del pico (mira hacia el centro).
        Canvas(Modifier.matchParentSize()) {
            val seedW = 4.5.dp.toPx()
            val seedH = 3.dp.toPx()
            repeat(if (singing) 0 else seeds) { i ->
                val dx = duckWidth * (0.8f + 0.055f * i) + (if (i % 2 == 0) 0f else 2.dp.toPx())
                val x = if (onLeft) duckX + dx else duckX + duckWidth - dx - seedW
                val y = height - 3.dp.toPx() - (if (i % 3 == 0) 3.dp.toPx() else if (i % 3 == 1) 0f else 5.dp.toPx())
                drawOval(EggPalette.seedShade, Offset(x, y - seedH), Size(seedW, seedH))
                drawOval(EggPalette.seed, Offset(x + 0.6f, y - seedH + 0.4f), Size(seedW - 1.4f, seedH - 1.2f))
            }
        }

        // El coro: los más chicos, más atrás (más arriba y dibujados antes).
        val shown = choir.value.take(EXTRA_DUCK_MILLIS.count { elapsed >= it })
        shown.sortedBy { it.height }.forEach { duck -> key(duck) {
            val w = with(density) { (duck.height * DANCE_ASPECT).toPx() }
            val h = with(density) { duck.height.toPx() }
            val back = (EXTRA_MAX - duck.height) / (EXTRA_MAX - EXTRA_MIN) * (STAGE_HEIGHT - EXTRA_MAX).value
            val y = height - h - with(density) { back.dp.toPx() }
            val x = edge + duck.x * (width - edge * 2 - w).coerceAtLeast(0f)
            val pop = remember(duck) { Animatable(if (reduced) 1f else 0f) }
            LaunchedEffect(duck) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)) }
            EggGif(
                asset = EggAnimations.DUCK_DANCE,
                playing = true,
                contentDescription = stringResource(R.string.egg_duck_dancing),
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(width = duck.height * DANCE_ASPECT, height = duck.height)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        scaleX = pop.value * if (duck.mirrored) -1f else 1f
                        scaleY = pop.value
                    },
            )
        } }

        val dancing = singing && elapsed >= DANCE_FROM_MILLIS
        Box(
            Modifier
                .offset { IntOffset(duckX.roundToInt(), (height - duckHeight).roundToInt()) }
                .size(width = DUCK_WIDTH, height = DUCK_HEIGHT)
                .eggClickable(stringResource(R.string.egg_duck_name)) {
                    if (singing) return@eggClickable
                    singing = true
                    elapsed = 0L
                    choir.value = List(EXTRA_DUCK_MILLIS.size) {
                        ExtraDuck(
                            x = Random.nextFloat(),
                            height = EXTRA_MIN + (EXTRA_MAX - EXTRA_MIN) * Random.nextFloat(),
                            mirrored = Random.nextBoolean(),
                        )
                    }
                    onFound()
                    mood(true)
                    scope.launch {
                        clips.playTimed(EggClip.Onini) { elapsed = it }
                        mood(false)
                        choir.value = emptyList()
                        singing = false
                    }
                },
        ) {
            if (dancing) {
                // El GIF es más angosto: bailando queda centrado donde estaba parado.
                EggGif(
                    asset = EggAnimations.DUCK_DANCE,
                    playing = true,
                    contentDescription = stringResource(R.string.egg_duck_dancing),
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                SpriteFrame(
                    sheet = EggAnimations.Duck,
                    frame = frame,
                    faceRight = onLeft,
                    contentDescription = stringResource(R.string.egg_duck_name),
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}
