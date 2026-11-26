package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlinx.coroutines.launch

private const val TAPS_TO_SPIN = 5
private const val TAP_WINDOW_MILLIS = 3_000L
private const val SPIN_MILLIS = 6_000
private const val TURNS = 14

/** Gatito sentado. Con varios toques seguidos se pone a girar, suena música y el fondo cambia de color. */
@Composable
fun UiiaiEgg(onPartyStart: () -> Unit, onPartyEnd: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val squish = remember { Animatable(0f) }
    val spin = remember { Animatable(0f) }
    val taps = remember { ArrayDeque<Long>() }
    var spinning by remember { mutableStateOf(false) }

    EggSpriteImage(
        sprite = EggSprite.Uiiai,
        contentDescription = stringResource(R.string.egg_uiiai_name),
        modifier = modifier
            .size(96.dp)
            .graphicsLayer {
                rotationY = spin.value * 360f * TURNS
                cameraDistance = 14f * density
                val s = 1f - squish.value * 0.12f
                scaleX = s
                scaleY = 1f + squish.value * 0.06f
            }
            .eggClickable(stringResource(R.string.egg_touch)) {
                if (spinning) return@eggClickable
                val now = System.currentTimeMillis()
                taps.addLast(now)
                while (taps.isNotEmpty() && now - taps.first() > TAP_WINDOW_MILLIS) taps.removeFirst()
                scope.launch {
                    squish.snapTo(1f)
                    squish.animateTo(0f, tween(180))
                }
                if (taps.size >= TAPS_TO_SPIN) {
                    taps.clear()
                    spinning = true
                    onPartyStart()
                    scope.launch {
                        spin.snapTo(0f)
                        if (reduced) {
                            kotlinx.coroutines.delay(SPIN_MILLIS.toLong())
                        } else {
                            spin.animateTo(1f, tween(SPIN_MILLIS, easing = LinearEasing))
                        }
                        spin.snapTo(0f)
                        spinning = false
                        onPartyEnd()
                    }
                }
            },
    )
}
