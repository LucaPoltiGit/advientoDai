package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.SwitchRow
import com.adviento.calendario.ui.components.labelRes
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
    DetailLine(R.string.label_hint, day.hint)
    DetailLine(R.string.label_phrase, day.phrase)
    DetailLine(R.string.label_voucher, day.voucher.title)
    SwitchRow(
        label = stringResource(R.string.voucher_redeemed),
        checked = selected.progress.voucherRedeemedAt != null,
        onCheckedChange = actions.onVoucherRedeemedChanged,
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    if (selected.progress.isRevealed) {
        DetailLine(R.string.label_drawing, day.drawing.title)
        DetailLine(
            R.string.label_stickers,
            pluralStringResource(R.plurals.day_stickers, day.stickers.size, day.stickers.size),
        )
        day.gift?.let { DetailLine(R.string.label_gift, it.description) }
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
private fun DetailLine(label: Int, value: String) {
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
