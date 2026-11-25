package com.adviento.calendario.ui.screens.tester

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.model.Drawing
import com.adviento.calendario.model.Sticker
import com.adviento.calendario.model.Voucher
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.screens.tester.components.ResetButton
import com.adviento.calendario.ui.screens.tester.components.SimulatedDayControl
import com.adviento.calendario.ui.screens.tester.components.TesterDayPanel
import com.adviento.calendario.ui.screens.tester.components.TesterDoorGrid
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

data class TesterActions(
    val onDaySelected: (Int) -> Unit = {},
    val onSimulatedDayChanged: (Int?) -> Unit = {},
    val onForcedChanged: (Boolean) -> Unit = {},
    val onOpenDoor: () -> Unit = {},
    val onCodeChanged: (String) -> Unit = {},
    val onCodeSubmitted: () -> Unit = {},
    val onVoucherRedeemedChanged: (Boolean) -> Unit = {},
    val onReset: () -> Unit = {},
)

@Composable
fun TesterScreen(uiState: TesterUiState, actions: TesterActions, modifier: Modifier = Modifier) {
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
        is TesterUiState.Ready -> TesterContent(uiState, actions, modifier)
    }
}

@Composable
private fun TesterContent(state: TesterUiState.Ready, actions: TesterActions, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(stringResource(R.string.tester_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.tester_intro), style = MaterialTheme.typography.bodyMedium)
        SimulatedDayControl(state.simulatedDay, actions.onSimulatedDayChanged)
        TesterDoorGrid(state.doors, state.selected.day.day, actions.onDaySelected)
        HorizontalDivider()
        TesterDayPanel(state, actions)
        HorizontalDivider()
        ResetButton(actions.onReset)
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun TesterPreview() {
    val day = AdventDay(
        day = 2,
        code = "MATE02",
        drawing = Drawing("", "Mate"),
        stickers = listOf(Sticker("", "Sticker de mate")),
        voucher = Voucher("Una ronda de mates", ""),
        phrase = "Lo bueno se comparte calentito.",
        hint = "Está cerca de la yerba.",
    )
    AdvientoTheme {
        TesterScreen(
            uiState = TesterUiState.Ready(
                simulatedDay = 6,
                doors = (1..24).map { TesterDoor(it, DoorStatus.entries[it % DoorStatus.entries.size]) },
                selected = TesterDay(day, DayProgress(), isForced = false),
                codeInput = "",
                feedback = null,
            ),
            actions = TesterActions(),
        )
    }
}
