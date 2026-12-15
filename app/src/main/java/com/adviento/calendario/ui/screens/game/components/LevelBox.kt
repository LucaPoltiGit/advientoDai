package com.adviento.calendario.ui.screens.game.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import com.adviento.calendario.ui.components.game16.CoinIcon
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.screens.game.LevelEntry
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.GameMenuColors
import com.adviento.calendario.ui.theme.AdvientoThemeExtras
import com.adviento.calendario.ui.theme.Spacing

private val BoxShape = RoundedCornerShape(6.dp)

/**
 * Un nivel como cajita del calendario: el número arriba a la izquierda y abajo sus 3 monedas.
 * Cerrada se ve apagada y con candado; ganada lleva la cinta dorada. Un nivel recién habilitado brilla.
 */
@Composable
fun LevelBox(level: LevelEntry, onPlay: () -> Unit, modifier: Modifier = Modifier) {
    val doors = AdvientoThemeExtras.doorColors
    val (paper, ink) = when (level.day % 3) {
        0 -> doors.red to doors.onRed
        1 -> doors.green to doors.onGreen
        else -> doors.paper to doors.onPaper
    }
    val glow = if (level.fresh) freshPulse() else 0f
    val description = when {
        !level.unlocked -> stringResource(R.string.game_level_locked_description, level.day)
        level.won -> pluralStringResource(
            R.plurals.game_level_won_description,
            PlatformerLevels.COINS_PER_LEVEL,
            level.day,
            level.coins,
            PlatformerLevels.COINS_PER_LEVEL,
        )
        else -> stringResource(R.string.game_level_open_description, level.day)
    }
    Box(
        modifier
            .aspectRatio(1f)
            .then(if (glow > 0f) Modifier.border(3.dp, GameMenuColors.freshGlow.copy(alpha = glow), BoxShape) else Modifier)
            .background(if (level.unlocked) paper else GameMenuColors.lockedBox, BoxShape)
            .border(1.5.dp, GameMenuColors.boxEdge, BoxShape)
            .then(if (level.unlocked) Modifier.clickable(role = Role.Button, onClick = onPlay) else Modifier)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        if (level.won) Ribbon(doors.ribbon, Modifier.matchParentSize())
        Text(
            level.day.toString(),
            Modifier.align(Alignment.TopStart).padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.titleLarge,
            color = if (level.unlocked) ink else GameMenuColors.lockedInk,
        )
        if (level.unlocked) {
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                repeat(PlatformerLevels.COINS_PER_LEVEL) { CoinIcon(full = it < level.coins, size = 13.dp) }
            }
        } else {
            Icon(
                painterResource(R.drawable.ic_lock),
                contentDescription = null,
                Modifier.align(Alignment.BottomEnd).padding(5.dp).size(16.dp),
                tint = GameMenuColors.lockedInk,
            )
        }
    }
}

/** Cinta dorada vertical, como las puertas reveladas del calendario. */
@Composable
private fun Ribbon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val band = size.width * 0.13f
        val x = size.width * 0.68f
        drawRect(color, Offset(x, 0f), Size(band, size.height))
        drawCircle(color, band * 0.9f, Offset(x + band / 2, size.height * 0.26f))
    }
}

@Composable
private fun freshPulse(): Float {
    if (rememberReducedMotion()) return 1f
    val transition = rememberInfiniteTransition(label = "nivel nuevo")
    val value by transition.animateFloat(0.35f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "brillo")
    return value
}

@Preview
@Composable
private fun LevelBoxPreview() {
    AdvientoTheme {
        Row(Modifier.background(GameMenuColors.nightTop).padding(Spacing.md), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            LevelBox(LevelEntry(16, unlocked = true, won = true, coins = 2, fresh = false), {}, Modifier.width(60.dp))
            LevelBox(LevelEntry(17, unlocked = true, won = false, coins = 0, fresh = true), {}, Modifier.width(60.dp))
            LevelBox(LevelEntry(18, unlocked = false, won = false, coins = 0, fresh = false), {}, Modifier.width(60.dp))
        }
    }
}
