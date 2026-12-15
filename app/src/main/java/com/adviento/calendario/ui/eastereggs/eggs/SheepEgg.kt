package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteSheet
import com.adviento.calendario.ui.eastereggs.anim.drawSpriteFrame
import com.adviento.calendario.ui.eastereggs.anim.rememberSpriteBitmap
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SHEEP_HEIGHT = 108.dp
private val SHEEP_WIDTH = SHEEP_HEIGHT * (240f / 220f)
private val WALK_SPEED = 38.dp

/** Qué cuadro de qué tira se ve. */
private data class SheepFrame(val sheet: SpriteSheet, val index: Int)

private val STANDING = SheepFrame(EggAnimations.SheepGraze, 0)
private val HAPPY = SheepFrame(EggAnimations.SheepHappy, 0)

/**
 * Oscar, una oveja de boina azul y bufanda a cuadros que pasea libre: camina, cada tanto se agacha,
 * arranca pasto y lo mastica. Al tocarla suena `oscar.mp3` y se pone contenta: cara feliz y saltitos.
 */
@Composable
fun SheepEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    // Las tres tiras cargadas de entrada: al cambiar de una a otra no parpadea.
    val bitmaps = mapOf(
        EggAnimations.SheepWalk to rememberSpriteBitmap(EggAnimations.SheepWalk),
        EggAnimations.SheepGraze to rememberSpriteBitmap(EggAnimations.SheepGraze),
        EggAnimations.SheepHappy to rememberSpriteBitmap(EggAnimations.SheepHappy),
    )
    var frame by remember { mutableStateOf(STANDING) }
    var facingRight by remember { mutableStateOf(false) }
    var happy by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier.fillMaxWidth().height(SHEEP_HEIGHT + 8.dp)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val sheepWidth = with(density) { SHEEP_WIDTH.toPx() }
        val sheepHeight = with(density) { SHEEP_HEIGHT.toPx() }
        val minX = with(density) { 4.dp.toPx() }
        val maxX = (width - minX - sheepWidth).coerceAtLeast(minX)
        val x = remember(minX, maxX) { Animatable((minX + maxX) * 0.6f) }

        LaunchedEffect(happy, reduced, minX, maxX) {
            if (happy || reduced) return@LaunchedEffect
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
                                val legs = launch { loop(EggAnimations.SheepWalk) { frame = it } }
                                x.animateTo(target, tween((distance / speed * 1_000).toInt(), easing = LinearEasing))
                                legs.cancel()
                            }
                            frame = STANDING
                        }
                    }
                    roll < 0.88f -> graze { frame = it }
                    else -> delay(Random.nextLong(600, 1_400))
                }
            }
        }

        Canvas(
            Modifier
                .offset { IntOffset(x.value.roundToInt(), (height - sheepHeight).roundToInt()) }
                .size(width = SHEEP_WIDTH, height = SHEEP_HEIGHT)
                .eggClickable(stringResource(R.string.egg_sheep_name)) {
                    if (happy) return@eggClickable
                    happy = true
                    onFound()
                    scope.launch {
                        frame = HAPPY
                        coroutineScope {
                            val session = clips.play(EggClip.Oscar)
                            // No habla: se pone contenta y da saltitos mientras suena el audio.
                            val hops = if (reduced) null else launch { loop(EggAnimations.SheepHappy) { frame = it } }
                            session.awaitEnd()
                            hops?.cancel()
                        }
                        frame = STANDING
                        happy = false
                    }
                },
        ) {
            val current = frame
            bitmaps[current.sheet]?.let {
                drawSpriteFrame(current.sheet, it, current.index, Offset.Zero, size, mirror = facingRight != current.sheet.facesRight)
            }
        }
    }
}

/** Repite los cuadros de [sheet] hasta que se cancele. */
private suspend fun loop(sheet: SpriteSheet, show: (SheepFrame) -> Unit) {
    var i = 0
    while (true) {
        show(SheepFrame(sheet, i++ % sheet.frames))
        delay(1_000L / sheet.fps)
    }
}

/** Baja la cabeza, arranca pasto (a veces dos veces), sube y lo mastica. */
private suspend fun graze(show: (SheepFrame) -> Unit) {
    suspend fun pose(index: Int, millis: Long) {
        show(SheepFrame(EggAnimations.SheepGraze, index))
        delay(millis)
    }
    pose(1, 350)
    repeat(Random.nextInt(1, 3)) {
        pose(2, 520)
        pose(1, 260)
    }
    pose(2, 420)
    pose(3, 420)
    repeat(Random.nextInt(2, 4)) {
        pose(4, 280)
        pose(5, 280)
        pose(6, 280)
    }
    pose(7, 500)
    show(STANDING)
}
