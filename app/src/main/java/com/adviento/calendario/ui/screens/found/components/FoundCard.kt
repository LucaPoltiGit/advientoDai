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
import androidx.compose.ui.unit.sp
import com.adviento.calendario.R
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.SpriteFrame
import com.adviento.calendario.ui.eastereggs.texts
import com.adviento.calendario.ui.screens.found.FoundItem
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

private const val HIDDEN_ALPHA = 0.12f

@Composable
fun FoundCard(item: FoundItem, modifier: Modifier = Modifier, onOpen: () -> Unit = {}) {
    val texts = item.id.texts()
    Surface(
        onClick = onOpen,
        enabled = item.found,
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
            if (item.found) {
                Text(
                    stringResource(R.string.found_replay_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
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
        EasterEggId.Rocks -> EggSprite.Rock
        EasterEggId.ClapCat -> EggSprite.ClapCat
        EasterEggId.Owl -> EggSprite.Owl
        EasterEggId.Orange -> EggSprite.Orange
        EasterEggId.Cassie -> EggSprite.Cassie
        EasterEggId.DancingCat -> EggSprite.WhiteCat
        else -> null
    }
    val sheet = when (id) {
        EasterEggId.Headphones -> EggAnimations.Headphones
        EasterEggId.Capybara -> EggAnimations.Capybara
        EasterEggId.Raccoon -> EggAnimations.Raccoon
        EasterEggId.Sunflower -> EggAnimations.Sunflower
        EasterEggId.Monkey -> EggAnimations.Gentleman
        EasterEggId.Duck -> EggAnimations.Duck
        EasterEggId.CapDuck -> EggAnimations.CapDuck
        EasterEggId.Heartbroken -> EggAnimations.Heartbroken
        EasterEggId.Ghost -> EggAnimations.Ghost
        EasterEggId.PumpkinCats -> EggAnimations.PumpkinCats
        EasterEggId.Platypus -> EggAnimations.PlatypusPose
        EasterEggId.CocoCats -> EggAnimations.CocoCats
        EasterEggId.LostRiders -> EggAnimations.LostRiderHer
        EasterEggId.Sheep -> EggAnimations.SheepGraze
        else -> null
    }
    val frame = when (id) {
        EasterEggId.Raccoon -> 3
        EasterEggId.Ghost -> 2
        else -> 0
    }
    val pictureSize = Modifier.size(width = 120.dp, height = 90.dp)
    when {
        sprite != null -> EggSpriteImage(sprite, pictureSize)
        sheet != null -> SpriteFrame(sheet, frame = frame, modifier = pictureSize)
        id == EasterEggId.Coffee -> Text(stringResource(R.string.emoji_coffee), fontSize = 56.sp)
        id == EasterEggId.Burger -> Text(stringResource(R.string.emoji_burger), fontSize = 56.sp)
        id == EasterEggId.Piano -> Text(stringResource(R.string.emoji_piano), fontSize = 56.sp)
        else -> AdventDoor(day = 7, status = DoorStatus.Available, modifier = Modifier.size(80.dp))
    }
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun FoundCardPreview() {
    AdvientoTheme { FoundCard(FoundItem(EasterEggId.Roma, found = true)) }
}
