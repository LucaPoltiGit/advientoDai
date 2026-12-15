package com.adviento.calendario.ui.screens.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import com.adviento.calendario.ui.components.game16.CoinIcon
import com.adviento.calendario.ui.screens.game.components.LevelMap
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.GameMenuColors
import com.adviento.calendario.ui.theme.AdvientoThemeExtras
import com.adviento.calendario.ui.theme.Spacing

data class GameMenuActions(
    val onBack: () -> Unit = {},
    val onPlay: (Int) -> Unit = {},
    val onOpenHouse: () -> Unit = {},
    /** `null`: la máquina todavía no está. */
    val onOpenMachine: (() -> Unit)? = null,
)

/**
 * Menú del juego: el mapa con los 9 niveles ocupa toda la pantalla; encima, arriba el título y las
 * monedas, y abajo la casa y la máquina.
 */
@Composable
fun GameMenuScreen(uiState: GameMenuUiState, actions: GameMenuActions, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(GameMenuColors.nightTop)) {
        LevelMap(uiState.levels, actions.onPlay)
        Row(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(GameMenuColors.titleShade, Color.Transparent)))
                .padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.sm, bottom = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = actions.onBack) { Text(stringResource(R.string.house_back), color = GameMenuColors.snow) }
            Text(
                stringResource(R.string.game_menu_title),
                Modifier.weight(1f).padding(start = Spacing.sm),
                style = MaterialTheme.typography.headlineMedium,
                color = GameMenuColors.snow,
            )
            CoinIcon(full = true, size = 22.dp)
            Text(
                pluralStringResource(R.plurals.game_coins_available, uiState.coins, uiState.coins),
                Modifier.padding(start = Spacing.xs, end = Spacing.sm),
                style = MaterialTheme.typography.titleMedium,
                color = GameMenuColors.snow,
            )
        }
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            BigButton(
                title = stringResource(R.string.game_house),
                detail = pluralStringResource(R.plurals.game_house_detail, uiState.furnitureWon, uiState.furnitureWon),
                onClick = actions.onOpenHouse,
                primary = false,
            )
            actions.onOpenMachine?.let { open ->
                BigButton(
                    title = stringResource(R.string.game_machine),
                    detail = stringResource(R.string.game_machine_detail),
                    onClick = open,
                    primary = true,
                )
            }
        }
    }
}

@Composable
private fun RowScope.BigButton(title: String, detail: String, onClick: () -> Unit, primary: Boolean) {
    val doors = AdvientoThemeExtras.doorColors
    Button(
        onClick = onClick,
        modifier = Modifier.weight(1f).heightIn(min = 56.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) doors.red else doors.paper,
            contentColor = if (primary) doors.onRed else doors.onPaper,
        ),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview(widthDp = 800, heightDp = 380)
@Composable
private fun GameMenuScreenPreview() {
    AdvientoTheme {
        Box {
            GameMenuScreen(
                GameMenuUiState(
                    loading = false,
                    levels = PlatformerLevels.days.map { LevelEntry(it, it <= 18, won = it < 18, coins = if (it < 18) 2 else 0, fresh = it == 18) },
                    coins = 4,
                    furnitureWon = 2,
                ),
                GameMenuActions(onOpenMachine = {}),
            )
        }
    }
}
