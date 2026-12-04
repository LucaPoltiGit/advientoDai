package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CAPY_HEIGHT = 100.dp
private val CAPY_WIDTH = CAPY_HEIGHT * (304f / 200f)
private val MATE_HEIGHT = 62.dp
private val MATE_WIDTH = MATE_HEIGHT * (133f / 220f)
private const val FRAME_REST = 0
private const val FRAME_BLINK = 1
private val DRINK_FRAMES = listOf(2, 3, 4, 3)
private const val DRINK_LOOPS = 3
private const val DRINK_FRAME_MILLIS = 420L

/**
 * Un carpincho echado que pestañea, y el mate en la otra punta. Se lo da tocando el mate o
 * arrastrándolo hasta él: lo agarra, suena `le_chupa.mp3` y toma tranquilo. Después el mate vuelve.
 */
@Composable
fun CapybaraEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    var frame by remember { mutableIntStateOf(FRAME_REST) }
    var drinking by remember { mutableStateOf(false) }
    var mateVisible by remember { mutableStateOf(true) }
    val mateAlpha = remember { Animatable(1f) }

    LaunchedEffect(drinking, reduced) {
        if (drinking || reduced) return@LaunchedEffect
        // Pestañea de vez en cuando, despacito, como con sueño.
        while (true) {
            delay(Random.nextLong(1_800, 4_200))
            frame = FRAME_BLINK
            delay(if (Random.nextFloat() < 0.25f) 900 else 260)
            frame = FRAME_REST
        }
    }

    BoxWithConstraints(modifier.fillMaxWidth().height(CAPY_HEIGHT + 12.dp)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val margin = with(density) { 10.dp.toPx() }
        val capyWidth = with(density) { CAPY_WIDTH.toPx() }
        val capyHeight = with(density) { CAPY_HEIGHT.toPx() }
        val mateWidth = with(density) { MATE_WIDTH.toPx() }
        val mateHeight = with(density) { MATE_HEIGHT.toPx() }
        val home = Offset(width - margin - mateWidth, height - mateHeight)
        // Donde queda el mate en sus manos (adelante, abajo a la derecha del cuadro).
        val hands = Offset(margin + capyWidth * 0.82f - mateWidth / 2, height - capyHeight * 0.42f)
        val mate = remember(home) { Animatable(home, Offset.VectorConverter) }

        fun give() {
            if (drinking) {
                scope.launch { mate.animateTo(home, tween(250)) }
                return
            }
            drinking = true
            onFound()
            scope.launch {
                mate.animateTo(hands, tween(if (reduced) 1 else 380))
                mateVisible = false
                launch { clips.play(EggClip.LeChupa) }
                repeat(DRINK_LOOPS) {
                    DRINK_FRAMES.forEach {
                        frame = it
                        delay(DRINK_FRAME_MILLIS)
                    }
                }
                frame = FRAME_REST
                mate.snapTo(home)
                mateAlpha.snapTo(0f)
                mateVisible = true
                drinking = false
                mateAlpha.animateTo(1f, tween(if (reduced) 1 else 400))
            }
        }

        SpriteFrame(
            sheet = EggAnimations.Capybara,
            frame = frame,
            contentDescription = stringResource(R.string.egg_capybara_name),
            modifier = Modifier
                .offset { IntOffset(margin.roundToInt(), (height - capyHeight).roundToInt()) }
                .size(width = CAPY_WIDTH, height = CAPY_HEIGHT),
        )
        if (mateVisible) {
            EggSpriteImage(
                sprite = EggSprite.Mate,
                contentDescription = stringResource(R.string.egg_capybara_mate),
                modifier = Modifier
                    .offset { IntOffset(mate.value.x.roundToInt(), mate.value.y.roundToInt()) }
                    .size(width = MATE_WIDTH, height = MATE_HEIGHT)
                    .alpha(mateAlpha.value)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                val center = mate.value + Offset(mateWidth / 2, mateHeight / 2)
                                val capyCenter = Offset(margin + capyWidth / 2, height - capyHeight / 2)
                                if ((center - capyCenter).getDistance() < capyWidth * 0.7f) {
                                    give()
                                } else {
                                    scope.launch { mate.animateTo(home, tween(250)) }
                                }
                            },
                        ) { change, drag ->
                            change.consume()
                            scope.launch { mate.snapTo(mate.value + drag) }
                        }
                    }
                    .eggClickable(stringResource(R.string.egg_capybara_give_mate)) { give() }
                    .padding(2.dp),
            )
        }
    }
}
