package com.adviento.calendario.ui.screens.tester

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.PuzzleGame
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.model.Drawing
import com.adviento.calendario.ui.components.Garland
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.screens.tester.components.DoorLegend
import com.adviento.calendario.ui.screens.tester.components.ResetButton
import com.adviento.calendario.ui.screens.tester.components.SimulatedDayControl
import com.adviento.calendario.ui.screens.tester.components.TesterDayPanel
import com.adviento.calendario.ui.screens.tester.components.TesterDoorGrid
import com.adviento.calendario.ui.screens.tester.components.TestNotificationCard
import com.adviento.calendario.ui.screens.tester.components.VideoTesterCard
import com.adviento.calendario.ui.screens.tester.components.PlatformerTesterCard
import com.adviento.calendario.ui.screens.tester.components.EasterEggTesterCard
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.ui.screens.tester.components.UseInAppControl
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

data class TesterActions(
    val onDaySelected: (Int) -> Unit = {},
    val onSimulatedDayChanged: (Int?) -> Unit = {},
    val onForcedChanged: (Boolean) -> Unit = {},
    val onUseInAppChanged: (Boolean) -> Unit = {},
    val onOpenDoor: () -> Unit = {},
    val onCodeChanged: (String) -> Unit = {},
    val onCodeSubmitted: () -> Unit = {},
    val onVouchersCleared: () -> Unit = {},
    val onHintSolvedChanged: (Boolean) -> Unit = {},
    val onReset: () -> Unit = {},
    val onTestNotification: (Int) -> Unit = {},
    val onShowEasterEgg: (EasterEggId) -> Unit = {},
    val onResetEasterEggs: () -> Unit = {},
    val onClearVideos: () -> Unit = {},
    val onOpenGame: () -> Unit = {},
    val onOpenPlatformer: () -> Unit = {},
    val onOpenHouse: () -> Unit = {},
    val onGiftCoins: () -> Unit = {},
)

@Composable
fun TesterScreen(
    uiState: TesterUiState,
    actions: TesterActions,
    modifier: Modifier = Modifier,
    currentEasterEgg: EasterEggId? = null,
) {
    when (uiState) {
        TesterUiState.Loading -> Unit
        is TesterUiState.ContentError -> MessagePanel(
            title = stringResource(R.string.content_error_title),
            body = stringResource(R.string.content_error_body, uiState.reason),
            modifier = modifier,
        )
        TesterUiState.StorageError -> MessagePanel(
            title = stringResource(R.string.storage_error_title),
            body = stringResource(R.string.storage_error_body),
            modifier = modifier,
        )
        is TesterUiState.Ready -> TesterContent(uiState, actions, currentEasterEgg, modifier)
    }
}

@Composable
private fun TesterContent(
    state: TesterUiState.Ready,
    actions: TesterActions,
    currentEasterEgg: EasterEggId?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.md, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Garland(Modifier.width(132.dp), swags = 3)
            Text(
                stringResource(R.string.tester_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                stringResource(R.string.tester_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SimulatedDayControl(state.simulatedDay, actions.onSimulatedDayChanged)
        UseInAppControl(state.useInApp, actions.onUseInAppChanged)
        TesterDoorGrid(state.doors, state.selected.day.day, actions.onDaySelected)
        DoorLegend()
        TesterDayPanel(state, actions)
        TestNotificationCard({ actions.onTestNotification(state.selected.day.day) })
        EasterEggTesterCard(currentEasterEgg, actions.onShowEasterEgg, actions.onResetEasterEggs)
        VideoTesterCard(actions.onClearVideos)
        PlatformerTesterCard(actions.onOpenGame, actions.onOpenPlatformer, actions.onOpenHouse, actions.onGiftCoins)
        ResetButton(actions.onReset)
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun TesterPreview() {
    val day = AdventDay(
        day = 2,
        code = "MATE02",
        drawing = Drawing("", "Mate"),
        hint = DayHint.Puzzle(PuzzleGame.Memory, 1, "Arriba de la heladera"),
    )
    AdvientoTheme {
        TesterScreen(
            uiState = TesterUiState.Ready(
                simulatedDay = 6,
                useInApp = false,
                doors = (1..24).map { TesterDoor(it, DoorStatus.entries[it % DoorStatus.entries.size]) },
                selected = TesterDay(day, DayProgress(openedAt = java.time.Instant.EPOCH), isForced = false),
                codeInput = "",
                feedback = TesterFeedback.DoorOpened,
            ),
            actions = TesterActions(),
        )
    }
}
