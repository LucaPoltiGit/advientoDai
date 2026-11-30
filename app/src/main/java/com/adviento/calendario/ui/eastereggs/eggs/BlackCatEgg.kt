package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.LottieEggAnimation
import com.adviento.calendario.ui.eastereggs.anim.SpriteAnimation
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlinx.coroutines.launch

private val PEEK_WIDTH = 120.dp
private val PEEK_HEIGHT = 110.dp
private val RUN_SIZE = 96.dp

/** El Lottie trae aire debajo del gato: se lo hunde para que asome justo desde la barra de abajo. */
private val PEEK_SINK = 24.dp

/** Primer cuadro del Lottie que se repite: Pistacho ya asomado, mirando para los costados. */
private const val PEEK_LOOP_FROM = 24

/** Pistacho se asoma desde abajo y mira para los costados; al tocarlo sale corriendo. */
@Composable
fun BlackCatEgg(onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val run = remember { Animatable(0f) }
    var running by remember { mutableStateOf(false) }
    var gone by rememberSaveable { mutableStateOf(false) }
    if (gone) return

    val name = stringResource(R.string.egg_black_cat_name)
    Box(modifier.size(width = PEEK_WIDTH, height = PEEK_HEIGHT), contentAlignment = Alignment.BottomCenter) {
        if (!running) {
            LottieEggAnimation(
                asset = EggAnimations.PISTACHO_PEEKING_LOTTIE,
                loopFromFrame = PEEK_LOOP_FROM,
                contentDescription = name,
                modifier = Modifier
                    .offset(y = PEEK_SINK)
                    .size(width = PEEK_WIDTH, height = PEEK_HEIGHT)
                    .eggClickable(stringResource(R.string.egg_touch)) {
                        running = true
                        scope.launch {
                            run.animateTo(1f, tween(if (reduced) 1 else 900, easing = LinearEasing))
                            gone = true
                            onFound()
                        }
                    },
                fallback = { EggSpriteImage(EggSprite.PistachoPeeking, Modifier.size(PEEK_WIDTH)) },
            )
        } else {
            SpriteAnimation(
                sheet = EggAnimations.PistachoRun,
                faceRight = true,
                modifier = Modifier
                    .size(RUN_SIZE)
                    .graphicsLayer { translationX = run.value * size.width * 3f },
                fallback = { EggSpriteImage(EggSprite.PistachoWalking, Modifier.size(RUN_SIZE)) },
            )
        }
    }
}
