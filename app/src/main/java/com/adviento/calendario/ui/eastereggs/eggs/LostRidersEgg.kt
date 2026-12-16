package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val STAGE_HEIGHT = 154.dp
private val MAX_RIDER_HEIGHT = 150.dp
private val EDGE = 4.dp

/** Con menos lugar que este, él camina en el lugar. */
private val MIN_WALK = 24.dp
private const val WALK_DP_PER_SECOND = 38f
private const val WALK_FRAME_MILLIS = 110L
private const val TALK_FRAME_MILLIS = 230L

/** Dónde empieza cada parte (9 cuadros cada una) en la tira de ella y en la de él. */
private const val WAITING = 0
private const val TALKING = 9
private const val ANGRY = 18
private const val APPLE = 9
private const val PART = 9

private enum class RidersStage { Calm, Question, Answer, Angry }

/**
 * ¿Tú sabes cómo salir de aquí?: ella espera en una esquina y él camina en la otra, los dos a caballo. Al tocar
 * a cualquiera, ella pregunta (`tu_sabes.mp3`); él se para y contesta con una manzana (`a_los_caballos.mp3`)
 * y ella se enoja (`tu_sabesss.mp3`) mientras él se queda quieto. Después vuelven a lo suyo.
 */
@Composable
fun LostRidersEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    var stage by remember { mutableStateOf(RidersStage.Calm) }
    var herFrame by remember { mutableIntStateOf(WAITING) }
    var hisFrame by remember { mutableIntStateOf(0) }
    var facingRight by remember { mutableStateOf(false) }
    val walking = stage == RidersStage.Calm || stage == RidersStage.Question

    LaunchedEffect(stage, reduced) {
        when (stage) {
            RidersStage.Question -> {
                herFrame = TALKING
                while (!reduced) playFrames(TALKING until TALKING + PART, TALK_FRAME_MILLIS) { herFrame = it }
            }
            RidersStage.Angry -> {
                herFrame = ANGRY
                while (!reduced) playFrames(ANGRY until ANGRY + PART, TALK_FRAME_MILLIS) { herFrame = it }
            }
            RidersStage.Calm, RidersStage.Answer -> {
                herFrame = WAITING
                while (!reduced) {
                    delay(Random.nextLong(900, 2_400))
                    // Un pestañeo.
                    playFrames(WAITING + 2..WAITING + 5, 90) { herFrame = it }
                    herFrame = WAITING
                }
            }
        }
    }
    LaunchedEffect(stage, walking, reduced) {
        when {
            walking -> while (!reduced) playFrames(0 until PART, WALK_FRAME_MILLIS) { hisFrame = it }
            stage == RidersStage.Answer && !reduced -> {
                while (true) playFrames(APPLE until APPLE + PART, TALK_FRAME_MILLIS) { hisFrame = it }
            }
            // Quieto con la manzana, sin moverse.
            else -> hisFrame = APPLE
        }
    }

    fun talk() {
        if (stage != RidersStage.Calm) return
        stage = RidersStage.Question
        onFound()
        scope.launch {
            clips.play(EggClip.TuSabes).awaitEnd()
            stage = RidersStage.Answer
            clips.play(EggClip.ALosCaballos).awaitEnd()
            stage = RidersStage.Angry
            clips.play(EggClip.TuSabesss).awaitEnd()
            stage = RidersStage.Calm
        }
    }

    BoxWithConstraints(modifier.fillMaxWidth().height(STAGE_HEIGHT)) {
        val her = EggAnimations.LostRiderHer
        val him = EggAnimations.LostRiderHim
        // Entran los dos aunque la pantalla sea angosta (la mini pantalla de Encontrados).
        val height = minOf(MAX_RIDER_HEIGHT, (maxWidth - EDGE * 2) * (her.frameHeight.toFloat() / (her.frameWidth + him.frameWidth)))
        val herWidth = height * (her.frameWidth.toFloat() / her.frameHeight)
        val hisWidth = height * (him.frameWidth.toFloat() / him.frameHeight)
        val farthest = with(density) { (maxWidth - EDGE - hisWidth).toPx() }
        val nearest = with(density) { (EDGE + herWidth).toPx() }.coerceAtMost(farthest)
        val x = remember(farthest) { Animatable(farthest) }

        LaunchedEffect(walking, reduced, farthest) {
            if (walking && !reduced && farthest - nearest >= with(density) { MIN_WALK.toPx() }) {
                var target = if (x.value - nearest > farthest - x.value) nearest else farthest
                while (true) {
                    facingRight = target > x.value
                    val millis = abs(target - x.value) / density.density / WALK_DP_PER_SECOND * 1_000
                    x.animateTo(target, tween(millis.roundToInt().coerceAtLeast(1), easing = LinearEasing))
                    target = if (target == nearest) farthest else nearest
                }
            }
            // Para hablar, la mira.
            facingRight = false
        }

        SpriteFrame(
            sheet = her,
            frame = herFrame,
            contentDescription = stringResource(R.string.egg_riders_her),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = EDGE)
                .size(width = herWidth, height = height)
                .eggClickable(stringResource(R.string.egg_riders_name), onClick = ::talk),
        )
        SpriteFrame(
            sheet = him,
            frame = hisFrame,
            faceRight = facingRight,
            contentDescription = stringResource(R.string.egg_riders_him),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset { IntOffset(x.value.roundToInt(), 0) }
                .size(width = hisWidth, height = height)
                .eggClickable(stringResource(R.string.egg_riders_name), onClick = ::talk),
        )
    }
}
