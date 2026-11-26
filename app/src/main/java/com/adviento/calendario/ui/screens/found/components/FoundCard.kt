package com.adviento.calendario.ui.screens.found.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.screens.found.FoundItem
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

private const val HIDDEN_ALPHA = 0.12f

@Composable
fun FoundCard(item: FoundItem, modifier: Modifier = Modifier) {
    val texts = item.id.texts()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.3f),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.alpha(if (item.found) 1f else HIDDEN_ALPHA)) { EggPicture(item.id) }
                if (!item.found) {
                    Text(
                        stringResource(R.string.found_unknown_mark),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
            Text(
                stringResource(if (item.found) texts.name else R.string.found_unknown_name),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                stringResource(if (item.found) texts.found else texts.hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EggPicture(id: EasterEggId) {
    val sprite = when (id) {
        EasterEggId.BlackCat -> EggSprite.PistachoPeeking
        EasterEggId.Pigeon -> EggSprite.Pigeon
        EasterEggId.Wire -> EggSprite.Wire
        EasterEggId.Roma -> EggSprite.Roma
        EasterEggId.Uiiai -> EggSprite.Uiiai
        EasterEggId.Granny -> EggSprite.Granny
        EasterEggId.Cockroach -> EggSprite.Cockroach
        EasterEggId.SadCat -> EggSprite.GrayCat
        EasterEggId.Alexa -> EggSprite.Alexa
        EasterEggId.ImpatientDoor -> null
    }
    if (sprite == null) {
        AdventDoor(day = 7, status = DoorStatus.Available, modifier = Modifier.size(80.dp))
    } else {
        EggSpriteImage(sprite, Modifier.size(width = 120.dp, height = 90.dp))
    }
}

private data class EggTexts(val name: Int, val found: Int, val hint: Int)

private fun EasterEggId.texts() = when (this) {
    EasterEggId.BlackCat -> EggTexts(R.string.egg_black_cat_name, R.string.egg_black_cat_found, R.string.egg_black_cat_hint)
    EasterEggId.Pigeon -> EggTexts(R.string.egg_pigeon_name, R.string.egg_pigeon_found, R.string.egg_pigeon_hint)
    EasterEggId.Wire -> EggTexts(R.string.egg_wire_name, R.string.egg_wire_found, R.string.egg_wire_hint)
    EasterEggId.Roma -> EggTexts(R.string.egg_roma_name, R.string.egg_roma_found, R.string.egg_roma_hint)
    EasterEggId.Uiiai -> EggTexts(R.string.egg_uiiai_name, R.string.egg_uiiai_found, R.string.egg_uiiai_hint)
    EasterEggId.Granny -> EggTexts(R.string.egg_granny_name, R.string.egg_granny_found, R.string.egg_granny_hint)
    EasterEggId.Cockroach -> EggTexts(R.string.egg_cockroach_name, R.string.egg_cockroach_found, R.string.egg_cockroach_hint)
    EasterEggId.SadCat -> EggTexts(R.string.egg_sadcat_name, R.string.egg_sadcat_found, R.string.egg_sadcat_hint)
    EasterEggId.Alexa -> EggTexts(R.string.egg_alexa_name, R.string.egg_alexa_found, R.string.egg_alexa_hint)
    EasterEggId.ImpatientDoor -> EggTexts(R.string.egg_door_name, R.string.egg_door_found, R.string.egg_door_hint)
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun FoundCardPreview() {
    AdvientoTheme { FoundCard(FoundItem(EasterEggId.Roma, found = true)) }
}
