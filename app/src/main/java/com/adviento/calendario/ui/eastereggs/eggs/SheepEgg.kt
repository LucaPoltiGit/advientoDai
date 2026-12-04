package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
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
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SHEEP_HEIGHT = 104.dp
private val SHEEP_WIDTH = SHEEP_HEIGHT * (248f / 200f)
private val WALK_SPEED = 38.dp
private val WALK_FRAMES = listOf(0, 1, 2, 1)
private const val WALK_FRAME_MILLIS = 170L
private const val FRAME_STAND = 1
private const val FRAME_GRASS = 5
private val BEND_FRAMES = listOf(3, 4)
private val CHEW_FRAMES = listOf(6, 7)

/**
 * Oscar, una oveja de boina que pasea libre: camina, cada tanto se agacha y come pasto, y mastica.
 * Al tocarla se queda quieta "hablando" (masticando) mientras suena `oscar.mp3`.
 */
@Composable
fun SheepEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    var frame by remember { mutableIntStateOf(FRAME_STAND) }
    var facingRight by remember { mutableStateOf(false) }
    var talking by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier.fillMaxWidth().height(SHEEP_HEIGHT + 8.dp)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val sheepWidth = with(density) { SHEEP_WIDTH.toPx() }
        val sheepHeight = with(density) { SHEEP_HEIGHT.toPx() }
        val margin = with(density) { 4.dp.toPx() }
        val minX = margin
        val maxX = (width - margin - sheepWidth).coerceAtLeast(minX)
        val x = remember(minX, maxX) { Animatable((minX + maxX) * 0.6f) }

        LaunchedEffect(talking, reduced, minX, maxX) {
            if (talking || reduced) return@LaunchedEffect
            val speed = with(density) { WALK_SPEED.toPx() }
            var first = true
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
                                    var step = 0
                                    while (true) {
                                        frame = WALK_FRAMES[step++ % WALK_FRAMES.size]
                                        delay(WALK_FRAME_MILLIS)
                                    }
                                }
                                x.animateTo(target, tween((distance / speed * 1_000).toInt(), easing = LinearEasing))
                                legs.cancel()
                            }
                            frame = FRAME_STAND
                        }
                    }
                    roll < 0.88f -> graze { frame = it }
                    else -> {
                        frame = FRAME_STAND
                        delay(Random.nextLong(600, 1_400))
                    }
                }
            }
        }

        Box(
            Modifier
                .offset { IntOffset(x.value.roundToInt(), (height - sheepHeight).roundToInt()) }
                .size(width = SHEEP_WIDTH, height = SHEEP_HEIGHT)
                .eggClickable(stringResource(R.string.egg_sheep_name)) {
                    if (talking) return@eggClickable
                    talking = true
                    onFound()
                    scope.launch {
                        frame = CHEW_FRAMES[0]
                        coroutineScope {
                            val session = clips.play(EggClip.Oscar)
                            val mouth = if (reduced) {
                                null
                            } else {
                                launch {
                                    var step = 0
                                    while (true) {
                                        frame = CHEW_FRAMES[step++ % 2]
                                        delay(240)
                                    }
                                }
                            }
                            session.awaitEnd()
                            mouth?.cancel()
                        }
                        frame = FRAME_STAND
                        talking = false
                    }
                },
        ) {
            SpriteFrame(
                sheet = EggAnimations.Sheep,
                frame = frame,
                faceRight = facingRight,
                contentDescription = stringResource(R.string.egg_sheep_name),
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

/** Se agacha, arranca pasto y lo mastica. */
private suspend fun graze(setFrame: (Int) -> Unit) {
    BEND_FRAMES.forEach {
        setFrame(it)
        delay(220)
    }
    setFrame(FRAME_GRASS)
    delay(Random.nextLong(700, 1_300))
    BEND_FRAMES.reversed().forEach {
        setFrame(it)
        delay(180)
    }
    repeat(Random.nextInt(4, 8)) { i ->
        setFrame(CHEW_FRAMES[i % 2])
        delay(260)
    }
    setFrame(FRAME_STAND)
}
