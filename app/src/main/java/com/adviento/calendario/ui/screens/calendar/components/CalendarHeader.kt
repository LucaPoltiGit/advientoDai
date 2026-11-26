package com.adviento.calendario.ui.screens.calendar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.Garland
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun CalendarHeader(
    soundEnabled: Boolean,
    onSoundToggled: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTester: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Garland(Modifier.width(132.dp), swags = 3)
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onSoundToggled) {
                    Icon(
                        painter = painterResource(if (soundEnabled) R.drawable.ic_sound_on else R.drawable.ic_sound_off),
                        contentDescription = stringResource(
                            if (soundEnabled) R.string.sound_mute else R.string.sound_unmute,
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        painter = painterResource(R.drawable.ic_notifications),
                        contentDescription = stringResource(R.string.settings_open),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                if (onOpenTester != null) {
                    IconButton(onClick = onOpenTester) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tester),
                            contentDescription = stringResource(R.string.open_tester),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Text(
            stringResource(R.string.calendar_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            stringResource(R.string.calendar_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CalendarHeaderPreview() {
    AdvientoTheme { CalendarHeader(soundEnabled = true, onSoundToggled = {}, onOpenSettings = {}, onOpenTester = {}) }
}
