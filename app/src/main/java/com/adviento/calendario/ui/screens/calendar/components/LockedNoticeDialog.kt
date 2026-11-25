package com.adviento.calendario.ui.screens.calendar.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.adviento.calendario.R
import com.adviento.calendario.ui.screens.calendar.LockedNotice

@Composable
fun LockedNoticeDialog(notice: LockedNotice, onDismiss: () -> Unit) {
    val message = when (notice) {
        is LockedNotice.OnDate -> stringResource(R.string.locked_on_date, notice.day)
        is LockedNotice.InTime -> if (notice.hours == 0) {
            stringResource(R.string.locked_in_minutes, notice.day, notice.minutes)
        } else {
            stringResource(R.string.locked_in_time, notice.day, notice.hours, notice.minutes)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = { Text(stringResource(R.string.locked_title)) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.understood)) } },
    )
}
