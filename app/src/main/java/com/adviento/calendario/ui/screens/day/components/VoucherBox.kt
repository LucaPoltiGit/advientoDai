package com.adviento.calendario.ui.screens.day.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.VoucherKind
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.VoucherCard
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing
import kotlinx.coroutines.delay

private const val CARD_STAGGER_MILLIS = 350L

/**
 * Los vales del día: la caja cerrada, la ruleta girando ([spinning]) o los vales que salieron.
 * [vouchers] es `null` hasta que la ruleta reparte.
 */
@Composable
fun VoucherBox(
    vouchers: List<VoucherKind>?,
    spinning: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    onSound: (SoundEffect) -> Unit = {},
) {
    val reducedMotion = rememberReducedMotion()
    var landed by rememberSaveable { mutableStateOf(false) }
    SectionCard(modifier) {
        Text(
            stringResource(R.string.voucher_box_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        when {
            vouchers == null && !spinning -> ClosedBox(reducedMotion, onOpen)
            spinning && !landed -> VoucherRoulette(
                result = vouchers?.size,
                reducedMotion = reducedMotion,
                onLanded = { landed = true },
                onSound = onSound,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            vouchers != null -> WonVouchers(vouchers, animate = spinning && !reducedMotion, onSound = onSound)
        }
    }
}

@Composable
private fun ClosedBox(reducedMotion: Boolean, onOpen: () -> Unit) {
    val wiggle by rememberInfiniteTransition(label = "caja").animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2_400
                0f at 1_600
                -5f at 1_750
                5f at 1_900
                -3f at 2_050
                0f at 2_200
            },
            RepeatMode.Restart,
        ),
        label = "meneo",
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(R.string.voucher_box_open),
                role = Role.Button,
                onClick = onOpen,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        GiftBox(
            Modifier
                .size(132.dp)
                .graphicsLayer { rotationZ = if (reducedMotion) 0f else wiggle },
        )
        Text(
            stringResource(R.string.voucher_box_hint),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

/** Caja de regalo roja con cinta dorada y moño, en el estilo de las puertas. */
@Composable
private fun GiftBox(modifier: Modifier = Modifier) {
    val paper = MaterialTheme.colorScheme.secondary
    val ribbon = MaterialTheme.colorScheme.tertiary
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val outline = Stroke(2.dp.toPx())
        val corner = CornerRadius(4.dp.toPx())
        val bodyTop = h * 0.42f
        val body = Size(w * 0.72f, h * 0.52f)
        val bodyLeft = (w - body.width) / 2f
        val lid = Size(w * 0.84f, h * 0.16f)
        val lidLeft = (w - lid.width) / 2f
        val lidTop = bodyTop - lid.height
        val ribbonWidth = w * 0.13f
        // Moño: dos lazos y el nudo.
        val knot = Offset(w / 2f, lidTop)
        listOf(-1f, 1f).forEach { side ->
            val loop = Size(w * 0.24f, h * 0.17f)
            val topLeft = Offset(knot.x + if (side < 0) -loop.width else 0f, knot.y - loop.height)
            drawOval(ribbon, topLeft, loop)
            drawOval(ink, topLeft, loop, style = outline)
        }
        drawRoundRect(paper, Offset(bodyLeft, bodyTop), body, corner)
        drawRect(ribbon, Offset(w / 2f - ribbonWidth / 2f, bodyTop), Size(ribbonWidth, body.height))
        drawRoundRect(ink, Offset(bodyLeft, bodyTop), body, corner, style = outline)
        drawRoundRect(paper, Offset(lidLeft, lidTop), lid, corner)
        drawRect(ribbon, Offset(w / 2f - ribbonWidth / 2f, lidTop), Size(ribbonWidth, lid.height))
        drawRoundRect(ink, Offset(lidLeft, lidTop), lid, corner, style = outline)
        drawCircle(ribbon, w * 0.06f, knot)
        drawCircle(ink, w * 0.06f, knot, style = outline)
    }
}

@Composable
private fun WonVouchers(vouchers: List<VoucherKind>, animate: Boolean, onSound: (SoundEffect) -> Unit) {
    var shown by rememberSaveable { mutableIntStateOf(if (animate) 0 else vouchers.size) }
    LaunchedEffect(vouchers) {
        while (shown < vouchers.size) {
            delay(CARD_STAGGER_MILLIS)
            onSound(SoundEffect.voucherPops[shown.coerceAtMost(SoundEffect.voucherPops.lastIndex)])
            shown++
        }
    }
    Text(
        pluralStringResource(R.plurals.voucher_won, vouchers.size, vouchers.size),
        style = MaterialTheme.typography.headlineSmall,
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        vouchers.forEachIndexed { index, kind ->
            AnimatedVisibility(visible = index < shown, enter = scaleIn(initialScale = 0.6f) + fadeIn()) {
                VoucherCard(kind)
            }
        }
    }
    Text(
        stringResource(R.string.voucher_won_saved),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview(showBackground = true)
@Composable
private fun VoucherBoxClosedPreview() {
    AdvientoTheme { VoucherBox(null, spinning = false, onOpen = {}) }
}

@Preview(showBackground = true)
@Composable
private fun VoucherBoxWonPreview() {
    AdvientoTheme { VoucherBox(listOf(VoucherKind.Mate, VoucherKind.Movie), spinning = false, onOpen = {}) }
}
