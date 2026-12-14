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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import com.adviento.calendario.ui.components.game16.CoinIcon
import com.adviento.calendario.ui.screens.game.components.LevelBox
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.GameMenuColors
import com.adviento.calendario.ui.theme.LocalDoorColors
import com.adviento.calendario.ui.theme.Spacing

data class GameMenuActions(
    val onBack: () -> Unit = {},
    val onPlay: (Int) -> Unit = {},
    val onOpenHouse: () -> Unit = {},
    /** `null`: la máquina todavía no está. */
    val onOpenMachine: (() -> Unit)? = null,
)

/** Los tres escenarios, de a tres niveles. */
private val scenes = listOf(R.string.game_scene_yard, R.string.game_scene_warehouse, R.string.game_scene_rooftops)

/**
 * Menú del juego: arriba el título y las monedas; en el medio los 9 niveles como cajitas, en tres
 * tramos (patio, depósito, techos); abajo, la casa y la máquina.
 */
@Composable
fun GameMenuScreen(uiState: GameMenuUiState, actions: GameMenuActions, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GameMenuColors.nightTop, GameMenuColors.nightBottom)))
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = actions.onBack) { Text(stringResource(R.string.house_back), color = GameMenuColors.snowSoft) }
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
            Modifier.weight(1f).fillMaxWidth().padding(vertical = Spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for ((i, scene) in scenes.withIndex()) {
                val levels = uiState.levels.drop(i * 3).take(3)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(stringResource(scene), style = MaterialTheme.typography.titleMedium, color = GameMenuColors.snowSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        for (level in levels) {
                            LevelBox(level, { actions.onPlay(level.day) }, Modifier.weight(1f).widthIn(max = 120.dp))
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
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
    val doors = LocalDoorColors.current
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
