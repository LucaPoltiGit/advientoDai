package com.adviento.calendario.ui.screens.day.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.Drawing
import com.adviento.calendario.model.PhysicalGift
import com.adviento.calendario.model.Sticker
import com.adviento.calendario.model.Voucher
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.AdvientoThemeExtras
import com.adviento.calendario.ui.theme.Spacing

/** Dibujo, stickers y regalo, una vez validado el código. Mientras no haya imágenes reales, muestra su lugar. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RevealedContent(day: AdventDay, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        day.gift?.let { GiftCard(it) }
        SectionCard {
            Text(
                stringResource(R.string.label_drawing),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f),
                shape = MaterialTheme.shapes.medium,
                color = AdvientoThemeExtras.doorColors.paper,
                contentColor = AdvientoThemeExtras.doorColors.onPaper,
            ) {
                Column(
                    Modifier.padding(Spacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterVertically),
                ) {
                    Text(day.drawing.title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                    Text(
                        stringResource(R.string.drawing_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        SectionCard {
            Text(
                stringResource(R.string.label_stickers),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                day.stickers.forEach { StickerChip(it) }
            }
        }
    }
}

@Composable
private fun StickerChip(sticker: Sticker) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            Modifier.padding(start = Spacing.xs, end = Spacing.md, top = Spacing.xs, bottom = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Surface(Modifier.size(32.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLowest) {
                Box(contentAlignment = Alignment.Center) {
                    Text("✦", color = MaterialTheme.colorScheme.tertiary)
                }
            }
            Text(sticker.description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun GiftCard(gift: PhysicalGift) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = AdvientoThemeExtras.doorColors.red,
        contentColor = AdvientoThemeExtras.doorColors.onRed,
    ) {
        Row(Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
            AdventDoor(day = 2, status = DoorStatus.Revealed, showNumber = false, modifier = Modifier.size(48.dp))
            Column(Modifier.padding(start = Spacing.md)) {
                Text(stringResource(R.string.gift_title), style = MaterialTheme.typography.titleLarge)
                Text(gift.description, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun RevealedContentPreview() {
    AdvientoTheme {
        RevealedContent(
            AdventDay(
                5, "X", Drawing("", "Faro"), listOf(Sticker("", "Sticker de faro")),
                Voucher("Vale", ""), "Frase", "Pista", PhysicalGift("Un par de medias"),
            ),
        )
    }
}
