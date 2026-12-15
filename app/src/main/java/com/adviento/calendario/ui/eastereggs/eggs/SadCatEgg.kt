package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.ClipSession
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val BOWL_WIDTH = 70.dp
private val BOWL_HEIGHT = 52.dp
private val CAT_WIDTH = 120.dp
private val CAT_HEIGHT = 92.dp

/**
 * Un gatito gris mira su plato vacío. Al tocarlo el plato se llena, pero él se va despacio
 * y cabizbajo mientras suena `melancolico.mp3`; tarda lo que dura el audio.
 */
@Composable
fun SadCatEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val fill = remember { Animatable(0f) }
    val walk = remember { Animatable(0f) }
    var started by remember { mutableStateOf(false) }
    // Sin guardar, como el plato: al cambiar de pestaña vuelve todo al principio, con el gatito en su lugar.
    var gone by remember { mutableStateOf(false) }
    val session = remember { arrayOfNulls<ClipSession>(1) }
    DisposableEffect(Unit) { onDispose { session[0]?.stop() } }

    val idle = rememberInfiniteTransition(label = "gatito gris")
    val tail by idle.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cola",
    )
    val blink by idle.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3800
                0f at 3400
                1f at 3550
                0f at 3700
            },
        ),
        label = "parpadeo",
    )

    BoxWithConstraints(modifier.fillMaxWidth().height(CAT_HEIGHT + 20.dp)) {
        val width = constraints.maxWidth.toFloat()
        val bowlX = with(density) { 20.dp.toPx() }
        val catStart = bowlX + with(density) { (BOWL_WIDTH - 6.dp).toPx() }
        val catX = catStart + (width - catStart) * walk.value
        val start: () -> Unit = {
            if (!started) {
                started = true
                onFound()
                scope.launch {
                    fill.animateTo(1f, tween(if (reduced) 1 else 500))
                    val clip = playClip.start(EggClip.Melancolico)
                    session[0] = clip
                    launch { walk.animateTo(1f, tween(clip.durationMillis.toInt(), easing = LinearEasing)) }
                    clip.awaitEnd()
                    walk.snapTo(1f)
                    gone = true
                }
            }
        }

        EggSpriteImage(
            sprite = EggSprite.Bowl,
            pose = EggPose(fill = fill.value),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset { IntOffset(bowlX.roundToInt(), 0) }
                .size(width = BOWL_WIDTH, height = BOWL_HEIGHT)
                .eggClickable(stringResource(R.string.egg_sadcat_feed), start),
        )
        if (!gone) {
            EggSpriteImage(
                sprite = EggSprite.GrayCat,
                pose = EggPose(
                    step = if (started) (walk.value * 9f) % 1f else 0f,
                    wave = if (reduced) 0.5f else tail * if (started) 0.3f else 1f,
                    blink = if (reduced) 0f else blink,
                    drop = if (started) 0.9f else 0.35f,
                ),
                contentDescription = stringResource(R.string.egg_sadcat_name),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset { IntOffset(catX.roundToInt(), 0) }
                    .size(width = CAT_WIDTH, height = CAT_HEIGHT)
                    .graphicsLayer { scaleX = if (started) 1f else -1f }
                    .eggClickable(stringResource(R.string.egg_touch), start),
            )
        }
    }
}
