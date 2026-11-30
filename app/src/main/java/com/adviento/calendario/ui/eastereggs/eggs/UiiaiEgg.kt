package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.EggGif
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlinx.coroutines.launch

private val UIIAI_SIZE = 120.dp
private const val TAPS_TO_SPIN = 5
private const val TAP_WINDOW_MILLIS = 3_000L

/**
 * Gatito uiiai. Quieto hasta el primer toque, que lo pone a bailar y queda guardado ([activated]):
 * las próximas veces aparece bailando. Con varios toques seguidos arranca la fiesta ([UiiaiParty]).
 */
@Composable
fun UiiaiEgg(
    activated: Boolean,
    onActivate: () -> Unit,
    onPartyStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val squish = remember { Animatable(0f) }
    val taps = remember { ArrayDeque<Long>() }
    EggGif(
        asset = EggAnimations.UIIAI_GIF,
        playing = activated,
        contentDescription = stringResource(R.string.egg_uiiai_name),
        modifier = modifier
            .size(UIIAI_SIZE)
            .graphicsLayer {
                scaleX = 1f - squish.value * 0.12f
                scaleY = 1f + squish.value * 0.06f
            }
            .eggClickable(stringResource(R.string.egg_touch)) {
                if (!activated) onActivate()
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
        fallback = { EggSpriteImage(EggSprite.Uiiai, Modifier.size(UIIAI_SIZE)) },
    )
}
