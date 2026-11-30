package com.adviento.calendario.ui.screens.vouchers.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import com.adviento.calendario.R
import kotlin.math.roundToInt
import kotlin.math.sin

private const val HEARTS = 14
private const val BURST_MILLIS = 2_200

/** Corazones que suben desde abajo cada vez que cambia [trigger] (canje de un vale infinito). */
@Composable
fun HeartsBurst(trigger: Int, reducedMotion: Boolean, modifier: Modifier = Modifier) {
    if (trigger == 0 || reducedMotion) return
    val progress = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) { progress.animateTo(1f, tween(BURST_MILLIS, easing = LinearEasing)) }
    if (progress.value >= 1f) return
    val heart = stringResource(R.string.egg_heart)
    val color = MaterialTheme.colorScheme.secondary
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val width = with(density) { maxWidth.toPx() }
        val height = with(density) { maxHeight.toPx() }
        repeat(HEARTS) { i ->
            val start = (i % 5) * 0.06f
            val t = ((progress.value - start) / (1f - start)).coerceIn(0f, 1f)
            if (t <= 0f) return@repeat
            val lane = (i * 7 % HEARTS + 0.5f) / HEARTS
            val speed = 0.55f + (i * 37 % 10) / 22f
            val x = width * lane + sin(t * 8f + i) * 14f * density.density
            val y = height * (1f - 0.75f * speed * t)
            Text(
                heart,
                color = color,
                fontSize = (20 + i % 4 * 6).sp,
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .graphicsLayer { alpha = 1f - t * t },
            )
        }
    }
}
