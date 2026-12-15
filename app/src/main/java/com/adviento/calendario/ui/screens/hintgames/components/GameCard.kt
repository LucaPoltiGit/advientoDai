package com.adviento.calendario.ui.screens.hintgames.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.PuzzleGame
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.components.titleRes
import com.adviento.calendario.ui.screens.hintgames.ReplayGame
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

/** Fila de un juego para volver a jugar, con la cajita de su día para reconocer de qué puerta salió. */
@Composable
fun GameCard(game: ReplayGame, onPlay: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onPlay,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.touchTarget),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            Modifier.padding(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            AdventDoor(
                day = game.day,
                status = if (game.revealed) DoorStatus.Revealed else DoorStatus.Opened,
                modifier = Modifier.size(DOOR_SIZE),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(game.hint.gameTitleRes()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    stringResource(R.string.hint_games_day, game.day),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                painterResource(R.drawable.ic_play),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(end = Spacing.sm),
            )
        }
    }
}

/** Nombre del juego: "Ahorcado" o el del puzzle. */
fun DayHint.gameTitleRes(): Int = when (this) {
    is DayHint.Puzzle -> game.titleRes()
    else -> R.string.hint_hangman_title
}

private val DOOR_SIZE = 56.dp

@Preview(showBackground = true)
@Composable
private fun GameCardPreview() {
    AdvientoTheme {
        GameCard(ReplayGame(5, DayHint.Puzzle(PuzzleGame.Memory, 1, "Caja"), revealed = true), onPlay = {})
    }
}
