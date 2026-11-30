package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.adviento.calendario.R
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggBubble
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.art.FLY_EYES
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.launch

private val STAGE_WIDTH = 240.dp
private val STAGE_HEIGHT = 150.dp
private val ORANGE_SIZE = 64.dp
private val FLY_SIZE = 112.dp
private val EYE_SIZE = 30.dp
private val FLY_X = (STAGE_WIDTH - FLY_SIZE) / 2
private val FLY_Y = 26.dp

/** Primera parte: la naranja se duplica mientras llega la mosca. Segunda: las naranjas suben a sus ojos. */
private const val SPLIT_END = 0.4f

/**
 * Una naranja. Al tocarla llega zumbando una mosca, la naranja se hace dos y se le ponen de ojos,
 * y la mosca dice "Soy una mosquita". Queda así hasta la próxima apertura.
 */
@Composable
fun OrangeEgg(onSound: (SoundEffect) -> Unit, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    var done by rememberSaveable { mutableStateOf(false) }
    var started by remember { mutableStateOf(false) }
    val hover = rememberInfiniteTransition(label = "mosca")
    val wings by hover.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(120, easing = LinearEasing), RepeatMode.Restart),
        label = "alas",
    )
    val bob by hover.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_600, easing = LinearEasing), RepeatMode.Restart),
        label = "flota",
    )
    val p = if (done) 1f else progress.value
    val flying = started || done
    val bobY = if (reduced) 0.dp else 4.dp * sin(2 * PI.toFloat() * bob)

    Box(modifier.size(width = STAGE_WIDTH, height = STAGE_HEIGHT)) {
        if (flying) {
            // La mosca entra desde la derecha haciendo eses hasta quedar en el medio.
            val arrive = (p / SPLIT_END).coerceAtMost(1f)
            val flyX = lerp(STAGE_WIDTH, FLY_X, arrive)
            val flyY = FLY_Y + 18.dp * sin(arrive * 3 * PI.toFloat()) * (1f - arrive) + bobY
            EggSpriteImage(
                sprite = EggSprite.Fly,
                pose = EggPose(wave = if (reduced) 0.25f else wings),
                contentDescription = stringResource(R.string.egg_orange_says),
                modifier = Modifier
                    .offset { IntOffset(flyX.roundToPx(), flyY.roundToPx()) }
                    .size(FLY_SIZE),
            )
            // Las dos naranjas: se separan y después suben a los ojos.
            FLY_EYES.forEachIndexed { index, (eyeX, eyeY) ->
                val side = if (index == 0) -1 else 1
                val split = (p / SPLIT_END).coerceAtMost(1f)
                val climb = ((p - SPLIT_END) / (1f - SPLIT_END)).coerceIn(0f, 1f)
                val restCenterX = STAGE_WIDTH / 2 + 22.dp * side * split
                val restCenterY = STAGE_HEIGHT - ORANGE_SIZE / 2
                val eyeCenterX = FLY_X + FLY_SIZE * eyeX
                val eyeCenterY = FLY_Y + FLY_SIZE * eyeY + bobY * climb
                val size = lerp(lerp(ORANGE_SIZE, 48.dp, split), EYE_SIZE, climb)
                OrangeAt(lerp(restCenterX, eyeCenterX, climb), lerp(restCenterY, eyeCenterY, climb), size)
            }
            if (p >= 1f) {
                EggBubble(stringResource(R.string.egg_orange_says), Modifier.align(Alignment.TopStart))
            }
        } else {
            EggSpriteImage(
                sprite = EggSprite.Orange,
                contentDescription = stringResource(R.string.egg_orange_name),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(ORANGE_SIZE)
                    .eggClickable(stringResource(R.string.egg_touch)) {
                        started = true
                        onSound(SoundEffect.Buzz)
                        onFound()
                        scope.launch {
                            progress.animateTo(1f, tween(if (reduced) 1 else 1_800, easing = LinearEasing))
                            done = true
                        }
                    },
            )
        }
    }
}

@Composable
private fun OrangeAt(centerX: Dp, centerY: Dp, size: Dp) {
    EggSpriteImage(
        sprite = EggSprite.Orange,
        modifier = Modifier
            .offset { IntOffset((centerX - size / 2).roundToPx(), (centerY - size / 2).roundToPx()) }
            .size(size),
    )
}
