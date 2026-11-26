package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlinx.coroutines.launch

private const val TAPS_TO_SPIN = 5
private const val TAP_WINDOW_MILLIS = 3_000L

/** Gatito uiiai sentado; con varios toques seguidos arranca la fiesta (la dibuja [UiiaiParty]). */
@Composable
fun UiiaiEgg(onPartyStart: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val squish = remember { Animatable(0f) }
    val taps = remember { ArrayDeque<Long>() }
    val wave by rememberInfiniteTransition(label = "uiiai").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cola",
    )
    EggSpriteImage(
        sprite = EggSprite.Uiiai,
        pose = EggPose(wave = if (reduced) 0.5f else wave),
        contentDescription = stringResource(R.string.egg_uiiai_name),
        modifier = modifier
            .size(110.dp)
            .graphicsLayer {
                scaleX = 1f - squish.value * 0.12f
                scaleY = 1f + squish.value * 0.06f
            }
            .eggClickable(stringResource(R.string.egg_touch)) {
                val now = System.currentTimeMillis()
                taps.addLast(now)
                while (taps.isNotEmpty() && now - taps.first() > TAP_WINDOW_MILLIS) taps.removeFirst()
                scope.launch {
                    squish.snapTo(1f)
                    squish.animateTo(0f, tween(180))
                }
                if (taps.size >= TAPS_TO_SPIN) {
                    taps.clear()
                    onPartyStart()
                }
            },
    )
}
