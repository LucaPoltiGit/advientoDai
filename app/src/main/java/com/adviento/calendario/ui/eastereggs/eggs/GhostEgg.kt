package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val STAGE_HEIGHT = 154.dp
private val GHOST_HEIGHT = 136.dp
private val GHOST_WIDTH = GHOST_HEIGHT * (198f / 220f)
private val HOP_HEIGHT = 14.dp
private val EDGE = 12.dp

/** En qué momento de `juan_carlos.mp3` sale de la cortina. */
private const val OUT_AT_MILLIS = 7_000L

private const val CLOSED = 0
private const val PEEK = 1
private val COMING_OUT = listOf(2, 3)
private val HANDS_UP = listOf(4, 5)
private const val SNEAKY = 6
private const val GOING_BACK = 7

private enum class GhostStage { Hidden, Calling, Out }

/**
 * Juan Carlos: un fantasma escondido atrás de una cortina, que se asoma apenitas y se vuelve a esconder. Al
 * tocarlo suena `juan_carlos.mp3`; sigue espiando y a los 7 s sale a asustar por todo el escenario. Cuando
 * termina el audio vuelve a su escondite.
 */
@Composable
fun GhostEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    var stage by remember { mutableStateOf(GhostStage.Hidden) }
    var curtain by remember { mutableIntStateOf(CLOSED) }
    var ghost by remember { mutableIntStateOf(HANDS_UP.first()) }
    var roaming by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier.fillMaxWidth().height(STAGE_HEIGHT)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val home = with(density) { EDGE.toPx() }
        val ghostWidth = with(density) { GHOST_WIDTH.toPx() }
        val ghostHeight = with(density) { GHOST_HEIGHT.toPx() }
        val farthest = (width - home - ghostWidth).coerceAtLeast(home)
        val x = remember(width) { Animatable(home) }
        val hop = remember { Animatable(0f) }

        LaunchedEffect(stage == GhostStage.Out, reduced, width) {
            if (stage == GhostStage.Out) {
                if (!reduced) playFrames(COMING_OUT, 260) { curtain = it }
                curtain = CLOSED
                roaming = true
                if (reduced) {
                    x.snapTo(farthest)
                    return@LaunchedEffect
                }
                x.snapTo(home)
                launch {
                    while (true) {
                        repeat(3) { playFrames(HANDS_UP, 130) { ghost = it } }
                        playFrames(listOf(SNEAKY), 420) { ghost = it }
                    }
                }
                // Va y viene dando saltitos.
                var target = farthest
                while (true) {
                    val millis = (500 + abs(target - x.value) / width * 900).toInt()
                    coroutineScope {
                        launch {
                            hop.snapTo(0f)
                            hop.animateTo(3f, tween(millis, easing = LinearEasing))
                        }
                        x.animateTo(target, tween(millis, easing = LinearEasing))
                    }
                    target = walkTarget(x.value, home, farthest, ghostWidth * 0.4f)
                }
            }
            if (roaming && !reduced) {
                hop.snapTo(0f)
                x.animateTo(home + ghostWidth * 0.35f, tween(260))
                roaming = false
                playFrames(listOf(GOING_BACK, PEEK), 260) { curtain = it }
            }
            roaming = false
            curtain = CLOSED
            // Se asoma apenitas, un ratito, y se esconde.
            while (!reduced) {
                delay(Random.nextLong(700, 2_000))
                playFrames(listOf(PEEK), Random.nextLong(450, 1_000)) { curtain = it }
                curtain = CLOSED
            }
        }

        val place = Modifier.size(width = GHOST_WIDTH, height = GHOST_HEIGHT)
        SpriteFrame(
            sheet = EggAnimations.Ghost,
            frame = curtain,
            contentDescription = stringResource(R.string.egg_ghost_curtain),
            modifier = Modifier
                .offset { IntOffset(home.roundToInt(), (height - ghostHeight).roundToInt()) }
                .then(place)
                .eggClickable(stringResource(R.string.egg_ghost_name)) {
                    if (stage != GhostStage.Hidden) return@eggClickable
                    stage = GhostStage.Calling
                    onFound()
                    scope.launch {
                        val session = clips.play(EggClip.JuanCarlos)
                        val exit = launch {
                            delay(OUT_AT_MILLIS)
                            stage = GhostStage.Out
                        }
                        session.awaitEnd()
                        exit.cancel()
                        stage = GhostStage.Hidden
                    }
                },
        )
        if (roaming) {
            SpriteFrame(
                sheet = EggAnimations.Ghost,
                frame = ghost,
                contentDescription = stringResource(R.string.egg_ghost_ghost),
                modifier = Modifier
                    .offset { IntOffset(x.value.roundToInt(), (height - ghostHeight).roundToInt()) }
                    .then(place)
                    .graphicsLayer { translationY = -abs(sin(hop.value * PI)).toFloat() * HOP_HEIGHT.toPx() },
            )
        }
    }
}
