package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val STAGE_HEIGHT = 154.dp
private val WAIT_HEIGHT = 78.dp
private val WAIT_WIDTH = WAIT_HEIGHT * (298f / 150f)
private val POSE_HEIGHT = 150.dp
private val POSE_WIDTH = POSE_HEIGHT * (223f / 260f)
private val HAT_WIDTH = 72.dp
private val HAT_HEIGHT = HAT_WIDTH * (139f / 240f)
private val EDGE = 12.dp

/** Lo que tarda en sonar el sombrero antes de que digan "¡Perry!". */
private const val HAT_SOUND_MILLIS = 450L

private enum class PlatypusStage { Plain, PuttingHat, Agent }

/**
 * Perry: un ornitorrinco tranquilo y, en el piso, un sombrero. Al tocarlo suena "un ornitorrinco". Si se le
 * pone el sombrero (tocándolo o arrastrándolo hasta él) se para en pose y suena "¡Perry!"; desde ahí, al
 * tocarlo, "Perry el ornitorrinco". Queda en pose hasta la próxima apertura.
 */
@Composable
fun PlatypusEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    var stage by remember { mutableStateOf(PlatypusStage.Plain) }
    var frame by remember { mutableIntStateOf(0) }
    var voice by remember { mutableStateOf<Job?>(null) }

    // Las dos hojas son un pestañeo: ojos abiertos en el primero y en el último cuadro.
    LaunchedEffect(stage, reduced) {
        frame = 0
        while (!reduced) {
            delay(Random.nextLong(1_400, 3_200))
            playFrames(1 until EggAnimations.PlatypusWait.frames, 80) { frame = it }
            frame = 0
        }
    }

    fun say(clip: EggClip) {
        if (voice?.isActive == true) return
        onFound()
        voice = scope.launch { clips.play(clip).awaitEnd() }
    }

    BoxWithConstraints(modifier.fillMaxWidth().height(STAGE_HEIGHT)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val edge = with(density) { EDGE.toPx() }
        val waitWidth = with(density) { WAIT_WIDTH.toPx() }
        val waitHeight = with(density) { WAIT_HEIGHT.toPx() }
        val hatWidth = with(density) { HAT_WIDTH.toPx() }
        val hatHeight = with(density) { HAT_HEIGHT.toPx() }
        val home = Offset(width - edge - hatWidth, height - hatHeight)
        // Arriba de la cabeza, que está del lado derecho del dibujo.
        val head = Offset(edge + waitWidth * 0.7f - hatWidth / 2, height - waitHeight - hatHeight * 0.55f)
        val hat = remember(home) { Animatable(home, Offset.VectorConverter) }

        fun putHat() {
            if (stage != PlatypusStage.Plain) return
            stage = PlatypusStage.PuttingHat
            onFound()
            // Si estaba hablando, se calla.
            clips.stopAll()
            voice?.cancel()
            voice = scope.launch {
                hat.animateTo(head, tween(if (reduced) 1 else 320))
                clips.play(EggClip.PerrySombrero)
                delay(HAT_SOUND_MILLIS)
                stage = PlatypusStage.Agent
                clips.play(EggClip.PerryPerry).awaitEnd()
            }
        }

        if (stage == PlatypusStage.Agent) {
            SpriteFrame(
                sheet = EggAnimations.PlatypusPose,
                frame = frame,
                contentDescription = stringResource(R.string.egg_platypus_agent),
                modifier = Modifier
                    .offset { IntOffset(edge.roundToInt(), (height - POSE_HEIGHT.toPx()).roundToInt()) }
                    .size(width = POSE_WIDTH, height = POSE_HEIGHT)
                    .eggClickable(stringResource(R.string.egg_platypus_name)) { say(EggClip.PerryElOrnitorrinco) },
            )
        } else {
            SpriteFrame(
                sheet = EggAnimations.PlatypusWait,
                frame = frame,
                contentDescription = stringResource(R.string.egg_platypus_plain),
                modifier = Modifier
                    .offset { IntOffset(edge.roundToInt(), (height - waitHeight).roundToInt()) }
                    .size(width = WAIT_WIDTH, height = WAIT_HEIGHT)
                    .eggClickable(stringResource(R.string.egg_platypus_plain)) {
                        if (stage == PlatypusStage.Plain) say(EggClip.PerryUnOrnitorrinco)
                    },
            )
            EggSpriteImage(
                sprite = EggSprite.PlatypusHat,
                contentDescription = stringResource(R.string.egg_platypus_hat),
                modifier = Modifier
                    .offset { IntOffset(hat.value.x.roundToInt(), hat.value.y.roundToInt()) }
                    .size(width = HAT_WIDTH, height = HAT_HEIGHT)
                    .pointerInput(home) {
                        detectDragGestures(
                            onDragEnd = {
                                val center = hat.value + Offset(hatWidth / 2, hatHeight / 2)
                                val body = Offset(edge + waitWidth * 0.6f, height - waitHeight * 0.7f)
                                if ((center - body).getDistance() < waitWidth * 0.6f) {
                                    putHat()
                                } else {
                                    scope.launch { hat.animateTo(home, tween(250)) }
                                }
                            },
                            onDragCancel = { scope.launch { hat.animateTo(home, tween(250)) } },
                        ) { change, drag ->
                            change.consume()
                            if (stage == PlatypusStage.Plain) scope.launch { hat.snapTo(hat.value + drag) }
                        }
                    }
                    .eggClickable(stringResource(R.string.egg_platypus_put_hat)) { putHat() },
            )
        }
    }
}
