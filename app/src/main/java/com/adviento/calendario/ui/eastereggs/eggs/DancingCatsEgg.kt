package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.EggGif
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.anim.SpriteSheet
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.random.Random
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CATS_HEIGHT = 112.dp
private val DANCE_HEIGHT = 152.dp
private val DANCE_WIDTH = DANCE_HEIGHT * (360f / 300f)

/** Los pestañeos de las hojas: cada gatito por su lado y, al final, los tres contentos. */
private val BLINKS = listOf(listOf(1, 2), listOf(3, 4), listOf(5), listOf(6), listOf(7))

/** La calabaza: los del sombrero. */
@Composable
fun PumpkinCatsEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) = DancingCats(
    cats = EggAnimations.PumpkinCats,
    dance = EggAnimations.PUMPKIN_DANCE,
    clip = EggClip.Calabaza,
    name = stringResource(R.string.egg_pumpkin_name),
    playClip = playClip,
    onFound = onFound,
    modifier = modifier,
)

/** Nonono el coco no: el gris, el blanco y el rosa. */
@Composable
fun CocoCatsEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) = DancingCats(
    cats = EggAnimations.CocoCats,
    dance = EggAnimations.COCO_DANCE,
    clip = EggClip.Coco,
    name = stringResource(R.string.egg_coco_name),
    playClip = playClip,
    onFound = onFound,
    modifier = modifier,
)

/**
 * Tres gatitos quietos que pestañean. Al tocarlos se cambian por los del video (sin la pantalla
 * verde), con su audio; al terminar vuelven a sentarse.
 */
@Composable
private fun DancingCats(
    cats: SpriteSheet,
    dance: String,
    clip: EggClip,
    name: String,
    playClip: ClipPlayer,
    onFound: () -> Unit,
    modifier: Modifier,
) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    var frame by remember { mutableIntStateOf(0) }
    var dancing by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(CompletableDeferred<Unit>()) }

    LaunchedEffect(dancing, reduced) {
        frame = 0
        if (dancing || reduced) return@LaunchedEffect
        while (true) {
            delay(Random.nextLong(900, 2_400))
            playFrames(BLINKS.random(), 220) { frame = it }
            frame = 0
        }
    }

    Box(
        modifier
            .size(width = DANCE_WIDTH, height = DANCE_HEIGHT)
            .eggClickable(name) {
                if (dancing) return@eggClickable
                onFound()
                shown = CompletableDeferred()
                dancing = true
                scope.launch {
                    // El audio arranca cuando el video ya se ve, así bailan al ritmo.
                    shown.await()
                    clips.play(clip).awaitEnd()
                    dancing = false
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (dancing) {
            EggGif(
                asset = dance,
                playing = true,
                contentDescription = stringResource(R.string.egg_cats_dancing),
                modifier = Modifier.size(width = DANCE_WIDTH, height = DANCE_HEIGHT),
                onShown = { shown.complete(Unit) },
            )
        } else {
            SpriteFrame(
                sheet = cats,
                frame = frame,
                contentDescription = stringResource(R.string.egg_cats_sitting),
                modifier = Modifier.size(width = CATS_HEIGHT * (cats.frameWidth.toFloat() / cats.frameHeight), height = CATS_HEIGHT),
            )
        }
    }
}
