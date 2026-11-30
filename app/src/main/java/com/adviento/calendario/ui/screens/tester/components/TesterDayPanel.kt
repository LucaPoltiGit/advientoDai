package com.adviento.calendario.ui.screens.tester.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.adviento.calendario.R
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.SwitchRow
import com.adviento.calendario.ui.components.kindRes
import com.adviento.calendario.ui.components.labelRes
import com.adviento.calendario.ui.components.titleRes
import com.adviento.calendario.ui.screens.tester.TesterActions
import com.adviento.calendario.ui.screens.tester.TesterDay
import com.adviento.calendario.ui.screens.tester.TesterUiState
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun TesterDayPanel(state: TesterUiState.Ready, actions: TesterActions, modifier: Modifier = Modifier) {
    val selected = state.selected
    val status = state.doors.first { it.day == selected.day.day }.status
    SectionCard(modifier) {
        Text(
            stringResource(R.string.tester_day_title, selected.day.day),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            stringResource(status.labelRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SwitchRow(stringResource(R.string.tester_force), selected.isForced, actions.onForcedChanged)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        if (selected.progress.isOpened) {
            OpenedContent(selected, state.codeInput, actions)
        } else {
            PrimaryButton(stringResource(R.string.tester_open), actions.onOpenDoor)
        }
        state.feedback?.let { FeedbackBanner(it) }
    }
}

@Composable
private fun OpenedContent(selected: TesterDay, codeInput: String, actions: TesterActions) {
    val day = selected.day
    HintDetails(selected, actions)
    day.phrase?.let { DetailLine(R.string.label_phrase, it) }
    val vouchers = selected.progress.vouchers
    DetailLine(
        R.string.label_vouchers,
        vouchers?.map { stringResource(it.titleRes()) }?.joinToString(", ")
            ?: stringResource(R.string.tester_vouchers_closed),
    )
    if (vouchers != null) {
        OutlinedButton(
            onClick = actions.onVouchersCleared,
            shape = ButtonShape,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.touchTarget),
        ) { Text(stringResource(R.string.tester_vouchers_redraw)) }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    if (selected.progress.isRevealed) {
        DetailLine(R.string.label_drawing, day.drawing.title)
    } else {
        OutlinedTextField(
            value = codeInput,
            onValueChange = actions.onCodeChanged,
            label = { Text(stringResource(R.string.code_label)) },
            supportingText = { Text(stringResource(R.string.tester_expected_code, day.code)) },
            singleLine = true,
            shape = ButtonShape,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { actions.onCodeSubmitted() }),
            modifier = Modifier.fillMaxWidth(),
        )
        PrimaryButton(stringResource(R.string.code_submit), actions.onCodeSubmitted)
    }
}

@Composable
private fun HintDetails(selected: TesterDay, actions: TesterActions) {
    val hint = selected.day.hint
    val solved = selected.progress.isHintSolved
    val kind = when (hint) {
        is DayHint.Hangman -> "${stringResource(hint.kindRes())} (${hint.answer})"
        is DayHint.Puzzle -> "${stringResource(hint.kindRes())}, ${stringResource(R.string.hint_puzzle_level, hint.level)}"
        is DayHint.Riddle -> stringResource(hint.kindRes())
    }
    DetailLine(R.string.label_hint, stringResource(R.string.tester_hint_kind, kind))
    Text(stringResource(R.string.tester_hint_place, hint.place), style = MaterialTheme.typography.bodyMedium)
    Text(
        stringResource(if (solved) R.string.tester_hint_solved else R.string.tester_hint_pending),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    OutlinedButton(
        onClick = { actions.onHintSolvedChanged(!solved) },
        shape = ButtonShape,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.touchTarget),
    ) { Text(stringResource(if (solved) R.string.tester_hint_clear else R.string.tester_hint_solve)) }
}

@Composable
private fun DetailLine(@StringRes label: Int, value: String) {
    Column {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = ButtonShape,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.touchTarget),
    ) { Text(text) }
}
