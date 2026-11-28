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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteAnimation
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PIGEON_PIXEL = 2.25.dp
private val CAT_PIXEL = 2.25.dp
private val START_X = 20.dp
private const val PECK_MILLIS = 2_400L
private const val WALK_SPEED_DP_PER_SECOND = 40f

/** Una palomita camina y picotea migas; al tocarla entra Almendra corriendo y se la lleva. */
@Composable
fun PigeonEgg(onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val chase = remember { Animatable(0f) }
    val pigeonX = remember { Animatable(with(density) { START_X.toPx() }) }
    var walking by remember { mutableStateOf(false) }
    var facingRight by remember { mutableStateOf(false) }
    var taken by remember { mutableStateOf(false) }
    var gone by rememberSaveable { mutableStateOf(false) }
    if (gone) return

    val peckSize = EggAnimations.PigeonPeck.size(PIGEON_PIXEL)
    val walkSize = EggAnimations.PigeonWalk.size(PIGEON_PIXEL)
    val catSize = EggAnimations.AlmendraRun.size(CAT_PIXEL)

    BoxWithConstraints(modifier.fillMaxWidth().height(catSize.height + 24.dp)) {
        val width = constraints.maxWidth.toFloat()
        val catWidth = with(density) { catSize.width.toPx() }
        val roamMax = width * 0.45f

        LaunchedEffect(taken, reduced) {
            if (taken || reduced) return@LaunchedEffect
            val random = Random(System.nanoTime())
            while (true) {
                walking = false
                delay(PECK_MILLIS)
                val target = with(density) { START_X.toPx() } + random.nextFloat() * roamMax
                facingRight = target > pigeonX.value
                walking = true
                val millis = (abs(target - pigeonX.value) / (WALK_SPEED_DP_PER_SECOND * density.density) * 1000).toInt()
                pigeonX.animateTo(target, tween(millis.coerceAtLeast(1), easing = LinearEasing))
            }
        }

        val p = chase.value
        val reach = pigeonX.value - catWidth * 0.55f
        val catX = if (p <= 1f) -catWidth + (reach + catWidth) * p else reach + (width - reach + catWidth) * (p - 1f)
        val carried = p > 1f
        val pigeonDrawX = if (carried) catX + catWidth * 0.55f else pigeonX.value
        val sheet = if (walking && !taken) EggAnimations.PigeonWalk else EggAnimations.PigeonPeck
        val sheetSize = if (sheet == EggAnimations.PigeonWalk) walkSize else peckSize

        SpriteAnimation(
            sheet = sheet,
            playing = !taken,
            faceRight = if (taken) false else facingRight,
            contentDescription = stringResource(R.string.egg_pigeon_name),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset { IntOffset(pigeonDrawX.roundToInt(), if (carried) -with(density) { 30.dp.roundToPx() } else 0) }
                .size(sheetSize)
                .eggClickable(stringResource(R.string.egg_touch)) {
                    if (taken) return@eggClickable
                    taken = true
                    scope.launch {
                        pigeonX.stop()
                        chase.animateTo(1f, tween(if (reduced) 1 else 700, easing = LinearEasing))
                        chase.animateTo(2f, tween(if (reduced) 1 else 1100, easing = LinearEasing))
                        gone = true
                        onFound()
                    }
                },
            fallback = { EggSpriteImage(EggSprite.Pigeon, Modifier.size(peckSize.height * 1.5f)) },
        )
        if (taken) {
            SpriteAnimation(
                sheet = EggAnimations.AlmendraRun,
                faceRight = true,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset { IntOffset(catX.roundToInt(), 0) }
                    .size(catSize),
                fallback = { EggSpriteImage(EggSprite.Almendra, Modifier.size(catSize)) },
            )
        }
    }
}
