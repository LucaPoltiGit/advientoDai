package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import com.adviento.calendario.ui.theme.Spacing
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val STAGE_HEIGHT = 150.dp
private val GENTLEMAN_HEIGHT = 124.dp
private val GENTLEMAN_WIDTH = GENTLEMAN_HEIGHT * (174f / 240f)
private val MONKEY_HEIGHT = 104.dp
private val MONKEY_WIDTH = MONKEY_HEIGHT * (204f / 220f)
private val EDGE = 6.dp
private val BUBBLE_MAX_WIDTH = 210.dp
private val HOP_HEIGHT = 34.dp
private const val FRAME_CUP_DOWN = 0

/** Sorbo de té: (cuadro, milisegundos). Después vuelve a la taza abajo un rato. */
private const val FRAME_SIP_SOUND = 2

private val SIP = listOf(1 to 260L, 2 to 260L, 3 to 950L, 4 to 300L, 5 to 420L)

private enum class MonkeyStage { Tea, Joke, Monkey }

/**
 * Un mono: un señor de galera toma té en una punta, cortado contra el borde de abajo (no tiene piernas).
 * Al tocarlo se queda quieto con la taza abajo y pregunta "¿Sabés qué le dijo un mono a otro mono?";
 * en la otra punta aparece "¿Qué?". Con ese botón el señor se va, aparece el mono saltando como loco
 * de acá para allá lo que dura `mono.mp3`, y donde queda el mono vuelve el señor con su té.
 * Cuando la taza llega a la boca suena `sorbo.mp3`.
 */
@Composable
fun MonkeyEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    var stage by remember { mutableStateOf(MonkeyStage.Tea) }
    var teaFrame by remember { mutableIntStateOf(FRAME_CUP_DOWN) }
    var monkeyFrame by remember { mutableIntStateOf(0) }
    var monkeyRight by remember { mutableStateOf(true) }
    val startsLeft = remember { Random.nextBoolean() }
    var bubbleWidth by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(modifier.fillMaxWidth().height(STAGE_HEIGHT)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val edge = with(density) { EDGE.toPx() }
        val gentlemanWidth = with(density) { GENTLEMAN_WIDTH.toPx() }
        val gentlemanHeight = with(density) { GENTLEMAN_HEIGHT.toPx() }
        val monkeyWidth = with(density) { MONKEY_WIDTH.toPx() }
        val monkeyHeight = with(density) { MONKEY_HEIGHT.toPx() }
        val maxGentleman = (width - edge - gentlemanWidth).coerceAtLeast(edge)
        val maxMonkey = (width - edge - monkeyWidth).coerceAtLeast(edge)
        // El señor se guarda por su centro, así el mono sale y vuelve al mismo lugar.
        val center = remember(width) {
            Animatable(if (startsLeft) edge + gentlemanWidth / 2 else maxGentleman + gentlemanWidth / 2)
        }
        val hop = remember { Animatable(0f) }
        val gentlemanX = (center.value - gentlemanWidth / 2).coerceIn(edge, maxGentleman)
        val onLeftHalf = center.value < width / 2

        // Toma té tranquilo: taza abajo un rato y un sorbo.
        LaunchedEffect(stage, reduced) {
            teaFrame = FRAME_CUP_DOWN
            if (stage != MonkeyStage.Tea || reduced) return@LaunchedEffect
            while (true) {
                delay(Random.nextLong(1_500, 3_200))
                SIP.forEach { (frame, millis) ->
                    teaFrame = frame
                    if (frame == FRAME_SIP_SOUND) launch { clips.play(EggClip.Sorbo) }
                    delay(millis)
                }
                teaFrame = FRAME_CUP_DOWN
            }
        }

        if (stage == MonkeyStage.Monkey) {
            val monkeyX = (center.value - monkeyWidth / 2).coerceIn(edge, maxMonkey)
            SpriteFrame(
                sheet = EggAnimations.Monkey,
                frame = monkeyFrame,
                faceRight = monkeyRight,
                contentDescription = stringResource(R.string.egg_monkey_monkey),
                modifier = Modifier
                    .offset { IntOffset(monkeyX.roundToInt(), (height - monkeyHeight).roundToInt()) }
                    .size(width = MONKEY_WIDTH, height = MONKEY_HEIGHT)
                    .graphicsLayer {
                        translationY = -sin(hop.value * PI).toFloat() * HOP_HEIGHT.toPx()
                    },
            )
        } else {
            SpriteFrame(
                sheet = EggAnimations.Gentleman,
                frame = teaFrame,
                // Mira hacia el centro de la pantalla.
                faceRight = onLeftHalf,
                contentDescription = stringResource(R.string.egg_monkey_gentleman),
                modifier = Modifier
                    .offset { IntOffset(gentlemanX.roundToInt(), (height - gentlemanHeight).roundToInt()) }
                    .size(width = GENTLEMAN_WIDTH, height = GENTLEMAN_HEIGHT)
                    .eggClickable(stringResource(R.string.egg_monkey_name)) {
                        if (stage != MonkeyStage.Tea) return@eggClickable
                        stage = MonkeyStage.Joke
                        onFound()
                    },
            )
        }

        if (stage == MonkeyStage.Joke) {
            // Globo al lado de la cabeza, del lado del centro, sin salirse de la pantalla.
            val gap = with(density) { 4.dp.toPx() }
            val bubbleX = if (onLeftHalf) {
                gentlemanX + gentlemanWidth + gap
            } else {
                gentlemanX - gap - bubbleWidth
            }.coerceIn(edge, (width - edge - bubbleWidth).coerceAtLeast(edge))
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .offset { IntOffset(bubbleX.roundToInt(), 0) }
                    .widthIn(max = with(density) { (width - gentlemanWidth - edge * 2 - gap).coerceAtLeast(0f).toDp() }.coerceAtMost(BUBBLE_MAX_WIDTH))
                    .onSizeChanged { bubbleWidth = it.width.toFloat() },
            ) {
                Text(
                    stringResource(R.string.egg_monkey_joke),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                )
            }
            Button(
                onClick = {
                    stage = MonkeyStage.Monkey
                    scope.launch {
                        coroutineScope {
                            val crazy = if (reduced) null else launch { jumpAround(center, hop, edge + monkeyWidth / 2, maxMonkey + monkeyWidth / 2, monkeyWidth) { right -> monkeyRight = right } }
                            val frames = if (reduced) {
                                null
                            } else {
                                launch {
                                    var i = 0
                                    while (true) {
                                        monkeyFrame = i++ % EggAnimations.Monkey.frames
                                        delay(1_000L / EggAnimations.Monkey.fps)
                                    }
                                }
                            }
                            clips.play(EggClip.Mono).awaitEnd()
                            crazy?.cancel()
                            frames?.cancel()
                        }
                        hop.snapTo(0f)
                        monkeyFrame = 0
                        stage = MonkeyStage.Tea
                    }
                },
                modifier = Modifier
                    .align(if (onLeftHalf) Alignment.BottomEnd else Alignment.BottomStart)
                    .padding(Spacing.md),
            ) {
                Text(stringResource(R.string.egg_monkey_what))
            }
        }
    }
}

/** Saltos de un lado al otro, sin parar, entre los centros [minCenter] y [maxCenter]. */
private suspend fun jumpAround(
    center: Animatable<Float, *>,
    hop: Animatable<Float, *>,
    minCenter: Float,
    maxCenter: Float,
    monkeyWidth: Float,
    setFacingRight: (Boolean) -> Unit,
) {
    while (true) {
        val from = center.value
        val target = walkTarget(from, minCenter, maxCenter, monkeyWidth * 0.6f)
        setFacingRight(target > from)
        val millis = (300 + abs(target - from) / (maxCenter - minCenter).coerceAtLeast(1f) * 340).toInt()
        coroutineScope {
            launch { hop.snapTo(0f); hop.animateTo(1f, tween(millis, easing = LinearEasing)) }
            center.animateTo(target, tween(millis, easing = LinearEasing))
        }
        hop.snapTo(0f)
        // A veces un saltito en el lugar, de puro loco.
        if (Random.nextFloat() < 0.35f) {
            hop.animateTo(1f, tween(240, easing = LinearEasing))
            hop.snapTo(0f)
        }
    }
}
