package com.adviento.calendario.ui.screens.house.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.theme.AdvientoTheme

/** Pregunta antes de vaciar el ambiente [room]: no se deshace. */
@Composable
fun StoreAllDialog(room: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.house_store_all_title)) },
        text = { Text(stringResource(R.string.house_store_all_text, room)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.house_store_all)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Preview
@Composable
private fun StoreAllDialogPreview() {
    AdvientoTheme { StoreAllDialog("Dormitorio", {}, {}) }
}
