package com.adviento.calendario.ui.screens.day.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.Voucher
import com.adviento.calendario.ui.components.SwitchRow
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing
import com.adviento.calendario.ui.theme.TicketShape

/** Vale con forma de ticket troquelado y su estado Disponible / Canjeado. */
@Composable
fun VoucherTicket(
    voucher: Voucher,
    redeemed: Boolean,
    onRedeemedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = TicketShape(),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Column(
            Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(stringResource(R.string.label_voucher), style = MaterialTheme.typography.labelLarge)
            Text(voucher.title, style = MaterialTheme.typography.titleLarge)
            Text(voucher.description, style = MaterialTheme.typography.bodyMedium)
            SwitchRow(
                label = stringResource(if (redeemed) R.string.voucher_state_redeemed else R.string.voucher_state_available),
                checked = redeemed,
                onCheckedChange = onRedeemedChange,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VoucherTicketPreview() {
    AdvientoTheme { VoucherTicket(Voucher("Una salida sorpresa", "Canjealo cuando quieras."), false, {}) }
}
