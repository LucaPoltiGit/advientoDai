package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.screens.tester.TesterFeedback
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun FeedbackBanner(feedback: TesterFeedback, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val error = feedback.isError()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.small,
        color = if (error) colors.secondaryContainer else colors.tertiaryContainer,
        contentColor = if (error) colors.onSecondaryContainer else colors.onTertiaryContainer,
    ) {
        Row(Modifier.padding(Spacing.sm + Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(8.dp), shape = CircleShape, color = if (error) colors.secondary else colors.tertiary) {}
            Text(
                stringResource(feedback.message()),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = Spacing.sm),
            )
        }
    }
}

private fun TesterFeedback.isError(): Boolean = when (this) {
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

@Preview(showBackground = true)
@Composable
private fun FeedbackBannerPreview() {
    AdvientoTheme { FeedbackBanner(TesterFeedback.RevealedWithGift) }
}
