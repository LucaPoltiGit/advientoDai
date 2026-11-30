package com.adviento.calendario.ui.screens.day.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adviento.calendario.R
import com.adviento.calendario.domain.usecase.DrawVouchersUseCase
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.theme.Fraunces
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val SECTORS = DrawVouchersUseCase.MAX - DrawVouchersUseCase.MIN + 1
private const val SECTOR_DEGREES = 360f / SECTORS
private const val EXTRA_TURNS = 4
private const val LANDING_MILLIS = 2_800
private const val MIN_TICK_MILLIS = 55L

/**
 * Ruleta de tres porciones (1, 2 y 3). Gira mientras [result] es `null`; cuando llega, frena en
 * esa porción y avisa con [onLanded]. Con animaciones reducidas avisa enseguida.
 */
@Composable
fun VoucherRoulette(
    result: Int?,
    reducedMotion: Boolean,
    onLanded: () -> Unit,
    modifier: Modifier = Modifier,
    onSound: (SoundEffect) -> Unit = {},
) {
    val rotation = remember { Animatable(0f) }
    val latestResult by rememberUpdatedState(result)
    val landed by rememberUpdatedState(onLanded)
    val sound by rememberUpdatedState(onSound)
    val haptics = LocalHapticFeedback.current
    // Clic cada vez que una división pasa por la flecha; muy seguidos se saltean para no saturar.
    LaunchedEffect(Unit) {
        var lastTick = 0L
        snapshotFlow { floor((rotation.value + SECTOR_DEGREES / 2f) / SECTOR_DEGREES).toInt() }
            .drop(1)
            .collect {
                val now = SystemClock.uptimeMillis()
                if (now - lastTick >= MIN_TICK_MILLIS) {
                    lastTick = now
                    sound(SoundEffect.RouletteTick)
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                }
            }
    }
    LaunchedEffect(Unit) {
        if (reducedMotion) {
            snapshotFlow { latestResult }.filterNotNull().first()
            sound(SoundEffect.RouletteWin)
            landed()
            return@LaunchedEffect
        }
        val waiting = launch {
            while (true) rotation.animateTo(rotation.value + 360f, tween(450, easing = LinearEasing))
        }
        val count = snapshotFlow { latestResult }.filterNotNull().first()
        waiting.cancel()
        // La porción i está centrada en i * 120° desde arriba; para dejarla bajo la flecha la
        // rueda tiene que terminar girada -i * 120° (más vueltas completas).
        val index = (count - DrawVouchersUseCase.MIN).coerceIn(0, SECTORS - 1)
        val base = ceil(rotation.value / 360f) * 360f + EXTRA_TURNS * 360f
        val target = base + (360f - index * SECTOR_DEGREES) % 360f
        rotation.animateTo(target, tween(LANDING_MILLIS, easing = CubicBezierEasing(0.15f, 0.75f, 0.1f, 1f)))
        sound(SoundEffect.RouletteWin)
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        landed()
    }

    val colors = MaterialTheme.colorScheme
    val sectorColors = listOf(colors.secondary, colors.primary, colors.tertiary)
    val numberColors = listOf(colors.onSecondary, colors.onPrimary, colors.onTertiary)
    val rim = colors.onSurface
    val hub = colors.surfaceContainerLowest
    val measurer = rememberTextMeasurer()
    val numberStyle = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 34.sp)
    val description = stringResource(R.string.voucher_roulette_spinning)

    Box(modifier.size(220.dp).semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = rotation.value },
        ) {
            val radius = size.minDimension / 2f - 6.dp.toPx()
            val topLeft = Offset(center.x - radius, center.y - radius)
            repeat(SECTORS) { i ->
                drawArc(
                    color = sectorColors[i],
                    startAngle = -90f + i * SECTOR_DEGREES - SECTOR_DEGREES / 2f,
                    sweepAngle = SECTOR_DEGREES,
                    useCenter = true,
                    topLeft = topLeft,
                    size = Size(radius * 2, radius * 2),
                )
            }
            repeat(SECTORS) { i ->
                val angle = Math.toRadians((-90f + i * SECTOR_DEGREES + SECTOR_DEGREES / 2f).toDouble())
                drawLine(
                    hub,
                    center,
                    Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat()),
                    strokeWidth = 3.dp.toPx(),
                )
            }
            repeat(SECTORS) { i ->
                val angleDegrees = i * SECTOR_DEGREES
                val label = measurer.measure("${i + DrawVouchersUseCase.MIN}", numberStyle.copy(color = numberColors[i]))
                // Cada número mira hacia afuera de su porción.
                rotate(angleDegrees, center) {
                    drawText(
                        label,
                        topLeft = Offset(
                            center.x - label.size.width / 2f,
                            center.y - radius * 0.62f - label.size.height / 2f,
                        ),
                    )
                }
            }
            drawCircle(rim, radius, center, style = Stroke(4.dp.toPx()))
            drawCircle(hub, radius * 0.16f, center)
            drawCircle(rim, radius * 0.16f, center, style = Stroke(3.dp.toPx()))
        }
        // La flecha queda fija arriba.
        Canvas(Modifier.fillMaxSize()) {
            val w = 13.dp.toPx()
            val h = 22.dp.toPx()
            val path = Path().apply {
                moveTo(center.x - w, 0f)
                lineTo(center.x + w, 0f)
                lineTo(center.x, h)
                close()
            }
            drawPath(path, rim)
        }
    }
}
