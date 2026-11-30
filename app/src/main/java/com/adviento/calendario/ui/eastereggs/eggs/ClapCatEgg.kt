package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.EggGif
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch

private val CAT_WIDTH = 118.dp
private val CAT_HEIGHT = 146.dp

/**
 * Un gato negro sentado (foto `eggs/gato_negro.webp`) y una galletita. Al tocar la galletita vuela
 * hasta el gato, que se cambia por el que aplaude (`gato_aplauso.webp`) mientras suena
 * `gato_aplauso.mp3`. Después vuelve el gato sentado y la galletita.
 */
@Composable
fun ClapCatEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val cookie = remember { Animatable(0f) }
    var busy by remember { mutableStateOf(false) }
    var clapping by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(CompletableDeferred<Unit>()) }
    Box(modifier.size(width = 230.dp, height = CAT_HEIGHT)) {
        val catModifier = Modifier
            .align(Alignment.BottomEnd)
            .size(width = CAT_WIDTH, height = CAT_HEIGHT)
        if (clapping) {
            EggGif(
                asset = EggAnimations.CLAP_CAT,
                playing = true,
                contentDescription = stringResource(R.string.egg_clapcat_name),
                modifier = catModifier,
                onShown = { shown.complete(Unit) },
                fallback = { EggSpriteImage(EggSprite.ClapCat, Modifier.size(width = CAT_WIDTH, height = CAT_HEIGHT)) },
            )
        } else {
            EggSpriteImage(EggSprite.ClapCat, catModifier, contentDescription = stringResource(R.string.egg_clapcat_name))
        }
        Text(
            stringResource(R.string.emoji_cookie),
            fontSize = 40.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 24.dp, bottom = 6.dp)
                .graphicsLayer {
                    val c = cookie.value
                    translationX = c * 110.dp.toPx()
                    translationY = -c * 60.dp.toPx()
                    rotationZ = c * 300f
                    scaleX = 1f - 0.6f * c
                    scaleY = 1f - 0.6f * c
                    alpha = 1f - c * c
                }
                .eggClickable(stringResource(R.string.egg_clapcat_cookie)) {
                    if (busy) return@eggClickable
                    busy = true
                    onFound()
                    scope.launch {
                        cookie.animateTo(1f, tween(if (reduced) 1 else 550, easing = FastOutSlowInEasing))
                        shown = CompletableDeferred()
                        clapping = true
                        // El audio arranca recién cuando el gato que aplaude ya se ve: así los
                        // aplausos coinciden (el primer cuadro del WebP está estirado a propósito).
                        shown.await()
                        clips.play(EggClip.Applause).awaitEnd()
                        clapping = false
                        cookie.snapTo(0f)
                        busy = false
                    }
                },
        )
    }
}
