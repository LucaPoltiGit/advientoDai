package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.drawSpriteFrame
import com.adviento.calendario.ui.eastereggs.anim.rememberSpriteBitmap
import com.adviento.calendario.ui.theme.EggPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val FLIES = 3

/**
 * Moscas que dan vueltas alrededor de [head]. [time] avanza de 0 a 1 en cada vuelta completa;
 * [away] (0 a 1) las hace irse volando y desaparecer.
 */
@Composable
internal fun CassieFlies(head: () -> Offset, time: () -> Float, away: () -> Float, modifier: Modifier = Modifier) {
    val bitmap = rememberSpriteBitmap(EggAnimations.CassieFly)
    val density = LocalDensity.current
    val flySize = with(density) { 26.dp.toPx() }
    val orbitX = with(density) { 54.dp.toPx() }
    val orbitY = with(density) { 22.dp.toPx() }
    val escape = with(density) { 180.dp.toPx() }
    Canvas(modifier) {
        val gone = away().coerceIn(0f, 1f)
        if (gone >= 1f) return@Canvas
        val t = time()
        val center = head()
        repeat(FLIES) { i ->
            // Vueltas enteras por ciclo (con sentidos distintos): el bucle no salta al reiniciar.
            val turns = listOf(2, -3, 4)[i]
            val angle = (t * turns + i / FLIES.toFloat()) * 2f * PI.toFloat()
            val side = if (i % 2 == 0) 1f else -1f
            val position = Offset(
                center.x + cos(angle) * orbitX * (0.75f + 0.1f * i) + side * escape * gone,
                center.y + sin(angle * 1.5f) * orbitY - escape * 0.7f * gone,
            )
            val alpha = 1f - gone
            val frame = ((t * 400f).toInt() + i) % EggAnimations.CassieFly.frames
            if (bitmap != null) {
                drawSpriteFrame(
                    sheet = EggAnimations.CassieFly,
                    bitmap = bitmap,
                    frame = frame,
                    topLeft = position - Offset(flySize / 2, flySize / 2),
                    area = Size(flySize, flySize),
                    mirror = cos(angle) * turns < 0,
                    alpha = alpha,
                )
            } else {
                drawCircle(EggPalette.flyWing, flySize * 0.3f, position + Offset(0f, -flySize * 0.25f), alpha = alpha)
                drawCircle(EggPalette.fly, flySize * 0.25f, position, alpha = alpha)
            }
        }
    }
}

internal enum class ParticleKind { Bubble, Heart }

internal class CassieParticle(val kind: ParticleKind, val origin: Offset, val seed: Float) {
    val progress = Animatable(0f)
}

/** Burbujas y corazones que suben y se van solos. */
internal class CassieParticles(private val scope: CoroutineScope) {
    val items = mutableStateListOf<CassieParticle>()

    fun spawn(kind: ParticleKind, origin: Offset, millis: Int) {
        val particle = CassieParticle(kind, origin, Random.nextFloat())
        items += particle
        scope.launch {
            try {
                particle.progress.animateTo(1f, tween(millis, easing = LinearEasing))
            } finally {
                items.remove(particle)
            }
        }
    }
}

/** Burbujas: suben ondulando, crecen y al final explotan (tres cuadros de `cassie_burbujas.webp`). */
@Composable
internal fun CassieBubbles(particles: CassieParticles, modifier: Modifier = Modifier) {
    val bitmap = rememberSpriteBitmap(EggAnimations.CassieBubble)
    val density = LocalDensity.current
    val bubbleSize = with(density) { 34.dp.toPx() }
    val rise = with(density) { 70.dp.toPx() }
    val sway = with(density) { 8.dp.toPx() }
    val stroke = with(density) { 1.5.dp.toPx() }
    Canvas(modifier) {
        particles.items.filter { it.kind == ParticleKind.Bubble }.forEach { bubble ->
            val t = bubble.progress.value
            val center = Offset(
                bubble.origin.x + sin(t * 7f + bubble.seed * 6f) * sway,
                bubble.origin.y - rise * t,
            )
            val frame = when {
                t < 0.35f -> 0
                t < 0.85f -> 1
                else -> 2
            }
            if (bitmap != null) {
                drawSpriteFrame(
                    sheet = EggAnimations.CassieBubble,
                    bitmap = bitmap,
                    frame = frame,
                    topLeft = center - Offset(bubbleSize / 2, bubbleSize / 2),
                    area = Size(bubbleSize, bubbleSize),
                )
            } else if (frame < 2) {
                val r = bubbleSize * (0.2f + 0.15f * frame)
                drawCircle(EggPalette.bubble, r, center)
                drawCircle(EggPalette.bubbleRim, r, center, style = Stroke(stroke))
            }
        }
    }
}

/** Corazones que suben desde la boca mientras come. */
@Composable
internal fun CassieHearts(particles: CassieParticles) {
    val density = LocalDensity.current
    val rise = with(density) { 60.dp.toPx() }
    val sway = with(density) { 10.dp.toPx() }
    particles.items.filter { it.kind == ParticleKind.Heart }.forEach { heart ->
        key(heart) {
            val t = heart.progress.value
            val x = heart.origin.x + sin(t * 6f + heart.seed * 6f) * sway
            val y = heart.origin.y - rise * t
            Text(
                text = stringResource(R.string.egg_heart),
                color = EggPalette.heart,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .graphicsLayer {
                        alpha = 1f - t * t
                        val grow = 0.7f + t * 0.5f
                        scaleX = grow
                        scaleY = grow
                    },
            )
        }
    }
}
