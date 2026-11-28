package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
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
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.theme.Spacing
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val ROACH_WIDTH = 60.dp
private val ROACH_HEIGHT = 40.dp
private val ALMENDRA_PIXEL = 2.25.dp
private val PISTACHO_PIXEL = 1.8.dp

/**
 * Una cucaracha camina de un lado al otro. Al tocarla entran Almendra y, atrás, Pistacho;
 * la agarran, avisan que está todo bien y se van.
 */
@Composable
fun CockroachEgg(onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var caught by remember { mutableStateOf(false) }
    var gone by rememberSaveable { mutableStateOf(false) }
    var roachX by remember { mutableFloatStateOf(0f) }
    var facingRight by remember { mutableStateOf(true) }
    val chase = remember { Animatable(0f) }
    if (gone) return

    val steps by rememberInfiniteTransition(label = "cucaracha").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(260, easing = LinearEasing), RepeatMode.Restart),
        label = "patas",
    )

    val almendraSize = EggAnimations.AlmendraRun.size(ALMENDRA_PIXEL)
    val pistachoSize = EggAnimations.PistachoRun.size(PISTACHO_PIXEL)
    BoxWithConstraints(modifier.fillMaxWidth().height(almendraSize.height + 40.dp)) {
        val width = constraints.maxWidth.toFloat()
        val roachWidth = with(density) { ROACH_WIDTH.toPx() }
        val catWidth = with(density) { almendraSize.width.toPx() }
        val margin = with(density) { 24.dp.toPx() }
        val farthest = (width - roachWidth - margin).coerceAtLeast(margin)

        LaunchedEffect(caught) {
            if (caught) return@LaunchedEffect
            if (roachX == 0f) roachX = margin
            while (true) {
                val target = if (facingRight) farthest else margin
                val distance = abs(target - roachX)
                val speed = with(density) { 60.dp.toPx() } / 1000f
                val start = roachX
                val millis = (distance / speed).toLong().coerceAtLeast(1)
                val begin = System.nanoTime()
                while (true) {
                    val t = ((System.nanoTime() - begin) / 1_000_000f / millis).coerceAtMost(1f)
                    roachX = start + (target - start) * t
                    if (t >= 1f) break
                    delay(16)
                }
                delay(400)
                facingRight = !facingRight
            }
        }

        val p = chase.value
        val grabX = roachX - catWidth * 0.78f
        val almendraX = when {
            p <= 1f -> -catWidth + (grabX + catWidth) * p
            p <= 2f -> grabX
            else -> grabX + (width - grabX + catWidth * 1.5f) * (p - 2f)
        }
        val pistachoX = almendraX - catWidth * 0.62f
        val hop = if (p in 1f..2f) abs(sin((p - 1f) * Math.PI * 3).toFloat()) * with(density) { 10.dp.toPx() } else 0f
        val carried = p >= 1f
        val roachDrawX = if (carried) almendraX + catWidth * 0.82f else roachX

        if (caught) {
            // Corren al entrar y al irse; mientras festejan, la tira de reposo.
            val celebrating = p in 1f..2f
            SpriteAnimation(
                sheet = if (celebrating) EggAnimations.PistachoIdle else EggAnimations.PistachoRun,
                faceRight = true,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset { IntOffset(pistachoX.roundToInt(), -hop.roundToInt()) }
                    .size(pistachoSize),
                fallback = { EggSpriteImage(EggSprite.PistachoWalking, Modifier.size(pistachoSize)) },
            )
            SpriteAnimation(
                sheet = if (celebrating) EggAnimations.AlmendraIdle else EggAnimations.AlmendraRun,
                faceRight = true,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset { IntOffset(almendraX.roundToInt(), -hop.roundToInt()) }
                    .size(almendraSize),
                fallback = { EggSpriteImage(EggSprite.Almendra, Modifier.size(almendraSize)) },
            )
            if (p in 1.05f..1.95f) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset { IntOffset((almendraX + catWidth * 0.2f).roundToInt(), 0) },
                ) {
                    Text(
                        stringResource(R.string.egg_cockroach_ok),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    )
                }
            }
        }
        EggSpriteImage(
            sprite = EggSprite.Cockroach,
            pose = EggPose(step = if (caught || reduced) 0f else steps, wave = if (caught) 0.5f else steps),
            contentDescription = stringResource(R.string.egg_cockroach_name),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset {
                    IntOffset(
                        roachDrawX.roundToInt(),
                        if (carried) -(with(density) { 44.dp.toPx() } + hop).roundToInt() else -with(density) { 6.dp.roundToPx() },
                    )
                }
                .size(width = ROACH_WIDTH, height = ROACH_HEIGHT)
                .graphicsLayer {
                    scaleX = if (caught || facingRight) 1f else -1f
                    val small = if (carried) 0.75f else 1f
                    scaleY = small
                }
                .eggClickable(stringResource(R.string.egg_touch)) {
                    if (caught) return@eggClickable
                    caught = true
                    scope.launch {
                        chase.animateTo(1f, tween(if (reduced) 1 else 700, easing = LinearEasing))
                        chase.animateTo(2f, tween(1400, easing = LinearEasing))
                        chase.animateTo(3f, tween(if (reduced) 1 else 1100, easing = LinearEasing))
                        gone = true
                        onFound()
                    }
                },
        )
    }
}
