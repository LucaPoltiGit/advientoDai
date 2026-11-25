package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.SwitchRow
import com.adviento.calendario.ui.screens.tester.TesterActions
import com.adviento.calendario.ui.screens.tester.TesterDay
import com.adviento.calendario.ui.screens.tester.TesterFeedback
import com.adviento.calendario.ui.screens.tester.TesterUiState
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun TesterDayPanel(state: TesterUiState.Ready, actions: TesterActions, modifier: Modifier = Modifier) {
    val selected = state.selected
    val status = state.doors.first { it.day == selected.day.day }.status
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            stringResource(R.string.door_description, selected.day.day, stringResource(status.label())),
            style = MaterialTheme.typography.titleLarge,
        )
        SwitchRow(stringResource(R.string.tester_force), selected.isForced, actions.onForcedChanged)
        if (selected.progress.isOpened) {
            OpenedContent(selected, state.codeInput, actions)
        } else {
            Button(onClick = actions.onOpenDoor, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.tester_open))
            }
        }
        FeedbackText(state.feedback)
    }
}

@Composable
private fun OpenedContent(selected: TesterDay, codeInput: String, actions: TesterActions) {
    val day = selected.day
    Text(stringResource(R.string.day_hint, day.hint))
    Text(stringResource(R.string.day_phrase, day.phrase))
    Text(stringResource(R.string.day_voucher, day.voucher.title))
    SwitchRow(
        label = stringResource(R.string.voucher_redeemed),
        checked = selected.progress.voucherRedeemedAt != null,
        onCheckedChange = actions.onVoucherRedeemedChanged,
    )
    if (selected.progress.isRevealed) {
        Text(stringResource(R.string.day_drawing, day.drawing.title))
        Text(pluralStringResource(R.plurals.day_stickers, day.stickers.size, day.stickers.size))
        day.gift?.let { Text(stringResource(R.string.day_gift, it.description)) }
    } else {
        OutlinedTextField(
            value = codeInput,
            onValueChange = actions.onCodeChanged,
            label = { Text(stringResource(R.string.code_label)) },
            supportingText = { Text(stringResource(R.string.tester_expected_code, day.code)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { actions.onCodeSubmitted() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = actions.onCodeSubmitted, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.code_submit))
        }
    }
}

@Composable
private fun FeedbackText(feedback: TesterFeedback?) {
    Text(
        text = feedback?.let { stringResource(it.message()) }.orEmpty(),
        color = if (feedback.isError()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

private fun TesterFeedback?.isError(): Boolean = when (this) {
    TesterFeedback.DoorLocked,
    TesterFeedback.DoorClosed,
    TesterFeedback.WrongCode,
    TesterFeedback.StorageFailed,
    -> true
    else -> false
}

private fun TesterFeedback.message(): Int = when (this) {
    TesterFeedback.DoorOpened -> R.string.feedback_opened
    TesterFeedback.DoorAlreadyOpen -> R.string.feedback_already_open
    TesterFeedback.DoorLocked -> R.string.feedback_locked
    TesterFeedback.DoorClosed -> R.string.feedback_closed
    TesterFeedback.WrongCode -> R.string.feedback_wrong_code
    TesterFeedback.Revealed -> R.string.feedback_revealed
    TesterFeedback.RevealedWithGift -> R.string.feedback_revealed_gift
    TesterFeedback.AlreadyRevealed -> R.string.feedback_already_revealed
    TesterFeedback.ResetDone -> R.string.feedback_reset
    TesterFeedback.StorageFailed -> R.string.feedback_storage
}
