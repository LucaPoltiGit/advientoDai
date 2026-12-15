package com.adviento.calendario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adviento.calendario.R
import com.adviento.calendario.model.VoucherKind
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing
import com.adviento.calendario.ui.theme.TicketShape

private data class VoucherPaper(val paper: Color, val ink: Color, val border: BorderStroke?)

/** Papel de cada vale: dorado los infinitos; rojo, verde y blanco alternados los demás, como las cajitas. */
@Composable
private fun VoucherKind.paper(): VoucherPaper {
    val colors = MaterialTheme.colorScheme
    if (unlimited) return VoucherPaper(colors.tertiaryContainer, colors.onTertiaryContainer, null)
    return when (VoucherKind.prizes.indexOf(this) % 3) {
        0 -> VoucherPaper(colors.secondary, colors.onSecondary, null)
        1 -> VoucherPaper(colors.primary, colors.onPrimary, null)
        else -> VoucherPaper(colors.surfaceContainerLowest, colors.onSurface, BorderStroke(1.dp, colors.outlineVariant))
    }
}

/**
 * Tarjeta "VALE POR:". Con [count] muestra el sello xN (∞ en los infinitos); con [onRedeem], el
 * botón Canjear; con [onClause], el signo de exclamación que abre la cláusula.
 */
@Composable
fun VoucherCard(
    kind: VoucherKind,
    modifier: Modifier = Modifier,
    count: Int? = null,
    onRedeem: (() -> Unit)? = null,
    onClause: (() -> Unit)? = null,
) {
    val paper = kind.paper()
    val showSeal = kind.unlimited || count != null
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = TicketShape(),
        color = paper.paper,
        contentColor = paper.ink,
        border = paper.border,
    ) {
        Box {
            Column(Modifier.padding(start = Spacing.lg, end = Spacing.md, top = Spacing.md, bottom = Spacing.md)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 32.dp)) {
                    Text(
                        stringResource(R.string.voucher_for),
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.5.sp),
                    )
                    if (onClause != null) ClauseButton(paper.ink, onClause)
                }
                Text(
                    stringResource(kind.titleRes()),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(end = if (showSeal) 64.dp else 0.dp, top = Spacing.xs),
                )
                if (onRedeem != null) {
                    Perforation(paper.ink, Modifier.padding(top = Spacing.md, bottom = Spacing.sm))
                    Button(
                        onClick = onRedeem,
                        shape = ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = paper.ink, contentColor = paper.paper),
                        modifier = Modifier
                            .align(Alignment.End)
                            .heightIn(min = Spacing.touchTarget),
                    ) { Text(stringResource(R.string.voucher_redeem)) }
                }
            }
            if (showSeal) {
                Seal(
                    text = if (kind.unlimited) stringResource(R.string.voucher_unlimited) else stringResource(R.string.voucher_count, count ?: 0),
                    description = if (kind.unlimited) {
                        stringResource(R.string.voucher_unlimited_description)
                    } else {
                        stringResource(R.string.voucher_count_description, count ?: 0)
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(Spacing.md),
                )
            }
        }
    }
}

/** El sello redondo dorado de la esquina, con la cantidad o el infinito. */
@Composable
private fun Seal(text: String, description: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .size(52.dp)
            .semantics { contentDescription = description },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiary,
        contentColor = MaterialTheme.colorScheme.onTertiary,
    ) {
        Box(
            Modifier
                .padding(3.dp)
                .border(1.dp, MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (text.length > 2) 18.sp else 22.sp,
                ),
            )
        }
    }
}

@Composable
private fun ClauseButton(ink: Color, onClick: () -> Unit) {
    val description = stringResource(R.string.voucher_clause_open)
    IconButton(onClick = onClick, modifier = Modifier.semantics { contentDescription = description }) {
        Box(
            Modifier
                .size(22.dp)
                .border(1.5.dp, ink, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.voucher_clause_mark), style = MaterialTheme.typography.labelLarge, color = ink)
        }
    }
}

/** Línea troquelada entre el texto y el botón, como la parte que se corta de un vale. */
@Composable
private fun Perforation(ink: Color, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .fillMaxWidth()
            .height(1.dp),
    ) {
        drawLine(
            color = ink.copy(alpha = 0.4f),
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
        )
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun VoucherCardPreview() {
    AdvientoTheme {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            VoucherCard(VoucherKind.Kisses, onRedeem = {}, onClause = {})
            VoucherCard(VoucherKind.Mate, count = 2, onRedeem = {}, onClause = {})
            VoucherCard(VoucherKind.Tickles, count = 1, onRedeem = {}, onClause = {})
            VoucherCard(VoucherKind.Movie)
            Spacer(Modifier.height(Spacing.md))
        }
    }
}
