package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.ClipSession
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.EggGif
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val RACCOON_SIZE = 92.dp
private val DANCE_SIZE = 104.dp
private val SPEAKER_HEIGHT = 92.dp
private val SPEAKER_WIDTH = SPEAKER_HEIGHT * (260f / 244f)
private val WALK_SPEED = 44.dp
private val WALK_FRAMES = listOf(0, 1, 2, 1)
private const val WALK_FRAME_MILLIS = 150L
private const val FRAME_STAND = 1
private const val FRAME_SIT = 3
private const val FRAME_TILT = 4
private const val BEAT_MILLIS = 470

/**
 * Pedro, un mapache que pasea libre y cada tanto se sienta. En la punta hay un equipo de música:
 * al tocarlo suena `pedrope.mp3`, Pedro se cambia por el que baila en el círculo y la pantalla se
 * llena de luces de boliche. Tocar el parlante otra vez lo apaga.
 */
@Composable
fun RaccoonEgg(
    playClip: ClipPlayer,
    onDiscoChange: (Boolean) -> Unit,
    onFound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    var frame by remember { mutableIntStateOf(FRAME_STAND) }
    var facingRight by remember { mutableStateOf(true) }
    var dancing by remember { mutableStateOf(false) }
    var session by remember { mutableStateOf<ClipSession?>(null) }
    val disco by rememberUpdatedState(onDiscoChange)
    // Si el escenario se va (otra pestaña, otro easter egg), las luces se apagan.
    DisposableEffect(Unit) { onDispose { disco(false) } }
    val beat by rememberInfiniteTransition(label = "parlante").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(BEAT_MILLIS, easing = LinearEasing), RepeatMode.Restart),
        label = "golpe",
    )
    val pump = { if (dancing && !reduced) (1f - beat) * (1f - beat) else 0f }

    BoxWithConstraints(modifier.fillMaxWidth().height(DANCE_SIZE + 8.dp)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val size = with(density) { RACCOON_SIZE.toPx() }
        val margin = with(density) { 6.dp.toPx() }
        val speakerWidth = with(density) { SPEAKER_WIDTH.toPx() }
        val speakerHeight = with(density) { SPEAKER_HEIGHT.toPx() }
        val speakerLeft = width - margin - speakerWidth
        val minX = margin
        val maxX = (speakerLeft - margin - size).coerceAtLeast(minX)
        val x = remember(minX, maxX) { Animatable(minX + (maxX - minX) * 0.3f) }

        LaunchedEffect(dancing, reduced, minX, maxX) {
            if (dancing || reduced) return@LaunchedEffect
            val speed = with(density) { WALK_SPEED.toPx() }
            var first = true
            while (true) {
                val roll = Random.nextFloat()
                when {
                    first || roll < 0.62f -> {
                        first = false
                        val target = walkTarget(x.value, minX, maxX, size * 0.6f)
                        val distance = abs(target - x.value)
                        if (distance >= 1f) {
                            facingRight = target > x.value
                            coroutineScope {
                                val legs = launch {
                                    var step = 0
                                    while (true) {
                                        frame = WALK_FRAMES[step++ % WALK_FRAMES.size]
                                        delay(WALK_FRAME_MILLIS)
                                    }
                                }
                                x.animateTo(target, tween((distance / speed * 1_000).toInt(), easing = LinearEasing))
                                legs.cancel()
                            }
                            frame = FRAME_STAND
                        }
                    }
                    roll < 0.9f -> {
                        // Se sienta un rato y a veces ladea la cabeza.
                        frame = FRAME_SIT
                        delay(Random.nextLong(900, 1_800))
                        if (Random.nextBoolean()) {
                            frame = FRAME_TILT
                            delay(Random.nextLong(700, 1_400))
                            frame = FRAME_SIT
                            delay(400)
                        }
                        frame = FRAME_STAND
                    }
                    else -> delay(Random.nextLong(400, 900))
                }
            }
        }

        val dance = with(density) { DANCE_SIZE.toPx() }
        if (dancing) {
            Box(
                Modifier
                    .offset { IntOffset((x.value + (size - dance) / 2).roundToInt(), (height - dance).roundToInt()) }
                    .size(DANCE_SIZE)
                    .graphicsLayer {
                        val p = pump()
                        scaleX = 1f + 0.05f * p
                        scaleY = 1f + 0.05f * p
                    },
            ) {
                EggGif(
                    asset = EggAnimations.RACCOON_DANCE,
                    playing = true,
                    contentDescription = stringResource(R.string.egg_raccoon_name),
                    modifier = Modifier.matchParentSize(),
                )
            }
        } else {
            SpriteFrame(
                sheet = EggAnimations.Raccoon,
                frame = frame,
                faceRight = facingRight,
                contentDescription = stringResource(R.string.egg_raccoon_name),
                modifier = Modifier
                    .offset { IntOffset(x.value.roundToInt(), (height - size).roundToInt()) }
                    .size(RACCOON_SIZE),
            )
        }

        EggSpriteImage(
            sprite = EggSprite.Speakers,
            contentDescription = stringResource(R.string.egg_raccoon_speakers),
            modifier = Modifier
                .offset { IntOffset(speakerLeft.roundToInt(), (height - speakerHeight).roundToInt()) }
                .size(width = SPEAKER_WIDTH, height = SPEAKER_HEIGHT)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    val p = pump()
                    scaleX = 1f + 0.06f * p
                    scaleY = 1f + 0.08f * p
                }
                .eggClickable(stringResource(R.string.egg_raccoon_play)) {
                    if (dancing) {
                        session?.stop()
                        return@eggClickable
                    }
                    dancing = true
                    onFound()
                    disco(true)
                    scope.launch {
                        val playing = clips.play(EggClip.Pedrope)
                        session = playing
                        playing.awaitEnd()
                        session = null
                        disco(false)
                        frame = FRAME_STAND
                        dancing = false
                    }
                },
        )
    }
}
