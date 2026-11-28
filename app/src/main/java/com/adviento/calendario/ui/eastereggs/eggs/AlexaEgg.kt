package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.ClipSession
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lo que sigue lloviendo en toda la pantalla después de que Alexa termina de hablar. */
private const val RAIN_MILLIS = 8_000L

/**
 * Una Alexa apagada. Al tocarla se prende y dice `no_rey.mp3`; cuando termina el audio se apaga y
 * empieza a llover en toda la pantalla durante [RAIN_MILLIS].
 */
@Composable
fun AlexaEgg(playClip: ClipPlayer, onRainChange: (Boolean) -> Unit, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val glow = remember { Animatable(0f) }
    var talking by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val session = remember { arrayOfNulls<ClipSession>(1) }
    val rain by rememberUpdatedState(onRainChange)
    DisposableEffect(Unit) {
        onDispose {
            session[0]?.stop()
            rain(false)
        }
    }
    val spin by rememberInfiniteTransition(label = "alexa").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "anillo",
    )
    EggSpriteImage(
        sprite = EggSprite.Alexa,
        pose = EggPose(glow = glow.value, spin = if (talking) spin else 0f),
        contentDescription = stringResource(R.string.egg_alexa_name),
        modifier = modifier
            .size(96.dp)
            .eggClickable(stringResource(R.string.egg_touch)) {
                if (busy) return@eggClickable
                busy = true
                talking = true
                scope.launch {
                    launch { glow.animateTo(1f, tween(300)) }
                    val clip = playClip.start(EggClip.NoRey)
                    session[0] = clip
                    clip.awaitEnd()
                    talking = false
                    launch { glow.animateTo(0f, tween(400)) }
                    rain(true)
                    delay(RAIN_MILLIS)
                    rain(false)
                    busy = false
                    onFound()
                }
            },
    )
}
