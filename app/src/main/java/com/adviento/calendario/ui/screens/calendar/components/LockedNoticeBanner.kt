package com.adviento.calendario.ui.screens.calendar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.screens.calendar.LockedNotice
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing
import kotlinx.coroutines.delay

private const val VISIBLE_MILLIS = 3_500L

/**
 * Aviso de puerta bloqueada que no tapa la pantalla: se puede seguir tocando la puerta
 * (y descubrir la puerta impaciente). Se cierra solo o al tocarlo.
 */
@Composable
fun LockedNoticeBanner(notice: LockedNotice, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val dismiss by rememberUpdatedState(onDismiss)
    LaunchedEffect(notice) {
        delay(VISIBLE_MILLIS)
        dismiss()
    }
    val phrases = stringArrayResource(R.array.impatient_phrases)
    val impatient = notice is LockedNotice.Impatient
    val message = when (notice) {
        is LockedNotice.OnDate -> stringResource(R.string.locked_on_date, notice.day)
        is LockedNotice.InTime -> if (notice.hours == 0) {
            stringResource(R.string.locked_in_minutes, notice.day, notice.minutes)
        } else {
            stringResource(R.string.locked_in_time, notice.day, notice.hours, notice.minutes)
        }
        is LockedNotice.Impatient -> phrases[notice.variant % phrases.size]
    }
    Surface(
        onClick = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = if (impatient) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        contentColor = if (impatient) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary,
        shadowElevation = Spacing.xs,
    ) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            Text(
                stringResource(if (impatient) R.string.impatient_title else R.string.locked_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LockedNoticeBannerPreview() {
    AdvientoTheme { LockedNoticeBanner(LockedNotice.Impatient(7, 1), {}) }
}
