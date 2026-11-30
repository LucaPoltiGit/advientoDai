package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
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
import com.adviento.calendario.ui.eastereggs.EggClipHolder
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteAnimation
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CASSIE_HEIGHT = 120.dp
private val CASSIE_WIDTH = CASSIE_HEIGHT * (210f / 224f)
private val ITEM_SIZE = 48.dp
private val ITEM_PADDING = 6.dp
private val WALK_SPEED = 46.dp
private const val FLY_LOOP_MILLIS = 12_000

private enum class CassieAction { Idle, Receiving, Washing, Eating }

private enum class CassieItem { Soap, Apple }

/**
 * Cassie pasea libre por todo el escenario: camina casi siempre y cada tanto se para un ratito o se
 * da vuelta. Arranca con moscas. En el piso hay un jabón y una manzana que se le dan tocándolos o arrastrándolos hasta
 * ella: con el jabón se lava entre burbujas y se le van las moscas; con la manzana come y le salen
 * corazones. Queda encontrada con lo primero que se le da.
 */
@Composable
fun CassieEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val clips = rememberEggClips(playClip)
    val density = LocalDensity.current
    var action by remember { mutableStateOf(CassieAction.Idle) }
    var walking by remember { mutableStateOf(false) }
    var facingRight by remember { mutableStateOf(true) }
    var found by remember { mutableStateOf(false) }
    val items = remember { mutableStateListOf(CassieItem.Soap, CassieItem.Apple) }
    val fliesAway = remember { Animatable(0f) }
    val particles = remember(scope) { CassieParticles(scope) }
    val flyTime = rememberInfiniteTransition(label = "moscas").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(FLY_LOOP_MILLIS, easing = LinearEasing), RepeatMode.Restart),
        label = "vuelo",
    )

    BoxWithConstraints(modifier.fillMaxWidth().height(CASSIE_HEIGHT + 28.dp)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val catWidth = with(density) { CASSIE_WIDTH.toPx() }
        val catHeight = with(density) { CASSIE_HEIGHT.toPx() }
        val itemSize = with(density) { ITEM_SIZE.toPx() }
        val margin = with(density) { 8.dp.toPx() }
        // Pasea por todo el ancho; el jabón y la manzana quedan delante de sus pies.
        val minX = margin
        val maxX = (width - margin - catWidth).coerceAtLeast(minX)
        val catTop = height - catHeight
        val catX = remember(minX, maxX) { Animatable((minX + maxX) / 2) }

        LaunchedEffect(action, reduced, minX, maxX) {
            if (action != CassieAction.Idle || reduced) return@LaunchedEffect
            val speed = with(density) { WALK_SPEED.toPx() }
            try {
                var first = true
                while (true) {
                    val roll = Random.nextFloat()
                    when {
                        // Arranca caminando y después camina casi siempre.
                        first || roll < 0.78f -> {
                            first = false
                            val target = walkTarget(catX.value, minX, maxX, catWidth * 0.6f)
                            val distance = abs(target - catX.value)
                            if (distance < 1f) {
                                delay(300)
                            } else {
                                facingRight = target > catX.value
                                walking = true
                                catX.animateTo(target, tween((distance / speed * 1_000).toInt(), easing = LinearEasing))
                                walking = false
                            }
                        }
                        roll < 0.92f -> delay(Random.nextLong(400, 1_100))
                        else -> {
                            facingRight = !facingRight
                            delay(450)
                        }
                    }
                }
            } finally {
                walking = false
            }
        }

        fun give(item: CassieItem, position: Animatable<Offset, AnimationVector2D>, home: Offset) {
            if (action != CassieAction.Idle) {
                scope.launch { position.animateTo(home, tween(250)) }
                return
            }
            action = CassieAction.Receiving
            if (!found) {
                found = true
                onFound()
            }
            scope.launch {
                val hands = Offset(catX.value + (catWidth - itemSize) / 2, catTop + catHeight * 0.45f - itemSize / 2)
                position.animateTo(hands, tween(if (reduced) 1 else 320))
                items.remove(item)
                val bubbleArea = { Offset(catX.value + catWidth * (0.25f + Random.nextFloat() * 0.5f), catTop + catHeight * (0.3f + Random.nextFloat() * 0.3f)) }
                val mouth = { Offset(catX.value + catWidth * (0.35f + Random.nextFloat() * 0.25f), catTop + catHeight * 0.1f) }
                when (item) {
                    CassieItem.Soap -> {
                        action = CassieAction.Washing
                        wash(clips, reduced, fliesAway) { particles.spawn(ParticleKind.Bubble, bubbleArea(), 1_400) }
                    }
                    CassieItem.Apple -> {
                        action = CassieAction.Eating
                        eat(clips, reduced) { particles.spawn(ParticleKind.Heart, mouth(), 1_500) }
                    }
                }
                action = CassieAction.Idle
            }
        }

        val sheet = when (action) {
            CassieAction.Washing -> EggAnimations.CassieWash
            CassieAction.Eating -> EggAnimations.CassieEat
            else -> EggAnimations.CassieWalk
        }
        Box(
            Modifier
                .offset { IntOffset(catX.value.roundToInt(), catTop.roundToInt()) }
                .size(width = CASSIE_WIDTH, height = CASSIE_HEIGHT),
        ) {
            SpriteAnimation(
                sheet = sheet,
                playing = walking || action == CassieAction.Washing || action == CassieAction.Eating,
                faceRight = facingRight,
                contentDescription = stringResource(R.string.egg_cassie_name),
                modifier = Modifier.matchParentSize(),
                fallback = { EggSpriteImage(EggSprite.Cassie, Modifier.matchParentSize()) },
            )
        }

        items.toList().forEach { item ->
            key(item) {
                val home = when (item) {
                    CassieItem.Soap -> Offset(margin, height - itemSize)
                    CassieItem.Apple -> Offset(width - margin - itemSize, height - itemSize)
                }
                val position = remember(home) { Animatable(home, Offset.VectorConverter) }
                val label = stringResource(if (item == CassieItem.Soap) R.string.egg_cassie_give_soap else R.string.egg_cassie_give_apple)
                EggSpriteImage(
                    sprite = if (item == CassieItem.Soap) EggSprite.Soap else EggSprite.Apple,
                    contentDescription = stringResource(if (item == CassieItem.Soap) R.string.egg_cassie_soap else R.string.egg_cassie_apple),
                    modifier = Modifier
                        .offset { IntOffset(position.value.x.roundToInt(), position.value.y.roundToInt()) }
                        .size(ITEM_SIZE)
                        .pointerInput(item) {
                            detectDragGestures(
                                onDragEnd = {
                                    val itemCenter = position.value + Offset(itemSize / 2, itemSize / 2)
                                    val catCenter = Offset(catX.value + catWidth / 2, catTop + catHeight / 2)
                                    if ((itemCenter - catCenter).getDistance() < catWidth * 0.75f) {
                                        give(item, position, home)
                                    } else {
                                        scope.launch { position.animateTo(home, tween(250)) }
                                    }
                                },
                            ) { change, drag ->
                                change.consume()
                                scope.launch { position.snapTo(position.value + drag) }
                            }
                        }
                        .eggClickable(label) { give(item, position, home) }
                        .padding(ITEM_PADDING),
                )
            }
        }

        CassieFlies(
            head = { Offset(catX.value + catWidth / 2, catTop + catHeight * 0.3f) },
            time = { if (reduced) 0f else flyTime.value },
            away = { fliesAway.value },
            modifier = Modifier.matchParentSize(),
        )
        CassieBubbles(particles, Modifier.matchParentSize())
        CassieHearts(particles)
    }
}

/** Se lava mientras suenan las burbujas: se van las moscas y salen burbujas. */
private suspend fun wash(
    clips: EggClipHolder,
    reduced: Boolean,
    fliesAway: Animatable<Float, *>,
    spawnBubble: () -> Unit,
) = coroutineScope {
    val session = clips.play(EggClip.CassieBubbles)
    if (reduced) {
        fliesAway.snapTo(1f)
        session.awaitEnd()
        return@coroutineScope
    }
    launch { fliesAway.animateTo(1f, tween(1_200, easing = LinearEasing)) }
    val bubbles = launch {
        while (true) {
            spawnBubble()
            delay(240)
        }
    }
    session.awaitEnd()
    bubbles.cancel()
}

/** Come la manzana mientras suena el audio y le salen corazones. */
private suspend fun eat(clips: EggClipHolder, reduced: Boolean, spawnHeart: () -> Unit) = coroutineScope {
    val session = clips.play(EggClip.CassieMunch)
    val hearts = if (reduced) {
        null
    } else {
        launch {
            while (true) {
                spawnHeart()
                delay(550)
            }
        }
    }
    session.awaitEnd()
    hearts?.cancel()
}

/** Un lugar al azar entre [minX] y [maxX] a por lo menos [minDistance] de [from], si entra. */
private fun walkTarget(from: Float, minX: Float, maxX: Float, minDistance: Float): Float {
    repeat(6) {
        val target = minX + Random.nextFloat() * (maxX - minX)
        if (abs(target - from) >= minDistance) return target
    }
    // Rango chico: hacia la punta más lejana.
    return if (from - minX > maxX - from) minX else maxX
}
