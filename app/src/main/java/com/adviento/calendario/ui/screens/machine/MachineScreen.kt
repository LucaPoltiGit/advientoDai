package com.adviento.calendario.ui.screens.machine

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.game16.PachinkoBoard
import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.TreeState
import com.adviento.calendario.ui.components.game16.CoinIcon
import com.adviento.calendario.ui.components.game16.rememberCoinImage
import com.adviento.calendario.ui.components.tree.rememberDecoratedTree
import com.adviento.calendario.ui.components.game16.FurnitureView
import com.adviento.calendario.ui.components.game16.HouseArt
import com.adviento.calendario.ui.components.game16.label
import com.adviento.calendario.ui.components.game16.rememberHouseArt
import com.adviento.calendario.ui.screens.machine.components.MachineBoard
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.GameMenuColors
import com.adviento.calendario.ui.theme.MachineColors
import com.adviento.calendario.ui.theme.Spacing

data class MachineActions(
    val onBack: () -> Unit = {},
    val onFrame: (Float) -> Unit = {},
    val onDrop: () -> Unit = {},
    val onAgain: () -> Unit = {},
    val onOpenHouse: () -> Unit = {},
)

/** Tope de un cuadro (por si la app vuelve de estar en segundo plano). */
private const val MAX_FRAME_SECONDS = 0.05f

/**
 * Máquina de monedas: a la izquierda las monedas y el botón para tirar, en el medio el tablero y a la
 * derecha el mueble que tocó.
 */
@Composable
fun MachineScreen(
    uiState: MachineUiState,
    board: PachinkoBoard,
    actions: MachineActions,
    modifier: Modifier = Modifier,
    /** El arbolito decorado, para mostrarlo como premio. */
    tree: TreeState? = null,
) {
    val onFrame by rememberUpdatedState(actions.onFrame)
    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            onFrame(((now - last) / 1e9f).coerceAtMost(MAX_FRAME_SECONDS))
            last = now
        }
    }
    val views = remember(uiState.slots) { uiState.slots.map { FurnitureView(it, Facing.Front) }.toSet() }
    val showsTree = FurnitureKind.ChristmasTree in uiState.slots
    val art = rememberHouseArt(views, rememberDecoratedTree(tree.takeIf { showsTree }))
    val coin = rememberCoinImage()
    Row(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GameMenuColors.nightTop, GameMenuColors.nightBottom)))
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Controls(uiState, actions, Modifier.weight(1f).fillMaxHeight())
        MachineBoard(uiState, board, art, coin, actions.onDrop, Modifier.fillMaxHeight())
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            val won = uiState.phase as? MachinePhase.Won
            if (won != null) WonCard(won.kind, art, actions)
        }
    }
}

@Composable
private fun Controls(uiState: MachineUiState, actions: MachineActions, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        TextButton(onClick = actions.onBack, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.machine_back), color = GameMenuColors.snowSoft)
        }
        Text(
            stringResource(R.string.game_machine),
            style = MaterialTheme.typography.headlineMedium,
            color = GameMenuColors.snow,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            CoinIcon(full = true, size = 28.dp)
            Text(
                pluralStringResource(R.plurals.game_coins_available, uiState.coins, uiState.coins),
                style = MaterialTheme.typography.titleMedium,
                color = GameMenuColors.snow,
            )
        }
        Spacer(Modifier.weight(1f))
        val message = when {
            uiState.loading -> null
            uiState.noPrizes -> R.string.machine_no_prizes
            uiState.coins == 0 && uiState.phase !is MachinePhase.Won -> R.string.machine_no_coins
            else -> R.string.machine_hint
        }
        message?.let { Text(stringResource(it), style = MaterialTheme.typography.bodyMedium, color = GameMenuColors.snowSoft) }
        Button(
            onClick = actions.onDrop,
            enabled = uiState.canDrop,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MachineColors.rim, contentColor = MachineColors.cabinetDark),
        ) {
            Text(stringResource(R.string.machine_drop), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun WonCard(kind: FurnitureKind, art: HouseArt, actions: MachineActions) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MachineColors.card, RoundedCornerShape(16.dp))
            .padding(Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Text(stringResource(R.string.machine_won_title), style = MaterialTheme.typography.titleLarge, color = MachineColors.cardInk)
        art.furniture(kind, Facing.Front)?.let {
            Image(it, contentDescription = null, modifier = Modifier.size(120.dp))
        } ?: Spacer(Modifier.height(Spacing.sm))
        Text(
            stringResource(kind.label),
            style = MaterialTheme.typography.titleMedium,
            color = MachineColors.cardInk,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = actions.onAgain,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MachineColors.cabinet, contentColor = MachineColors.card),
        ) { Text(stringResource(R.string.machine_again)) }
        OutlinedButton(onClick = actions.onOpenHouse, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(R.string.machine_go_house), color = MachineColors.cardInk)
        }
    }
}

@Preview(widthDp = 860, heightDp = 400)
@Composable
private fun MachineScreenPreview() {
    AdvientoTheme {
        MachineScreen(
            uiState = MachineUiState(loading = false, coins = 3, slots = FurnitureKind.entries.take(5)),
            board = PachinkoBoard(),
            actions = MachineActions(),
        )
    }
}
