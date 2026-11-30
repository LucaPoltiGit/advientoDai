package com.adviento.calendario.ui.screens.vouchers.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.adviento.calendario.R
import com.adviento.calendario.model.VoucherKind
import com.adviento.calendario.ui.components.titleRes

/** Confirmación antes de canjear; [count] es cuántos hay ahora (se ignora en los infinitos). */
@Composable
fun RedeemConfirmDialog(kind: VoucherKind, count: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val remaining = count - 1
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.voucher_confirm_title, stringResource(kind.titleRes()).lowercase())) },
        text = {
            Text(
                when {
                    kind.unlimited -> stringResource(R.string.voucher_confirm_unlimited)
                    remaining <= 0 -> stringResource(R.string.voucher_confirm_last)
                    else -> pluralStringResource(R.plurals.voucher_confirm_remaining, remaining, remaining)
                },
            )
        },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.voucher_redeem)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.voucher_confirm_cancel)) } },
    )
}

@Composable
fun ClauseDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.voucher_clause_title)) },
        text = { Text(stringResource(R.string.voucher_clause_body)) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.voucher_clause_ok)) } },
    )
}
