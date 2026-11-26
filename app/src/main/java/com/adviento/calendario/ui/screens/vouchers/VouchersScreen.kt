package com.adviento.calendario.ui.screens.vouchers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.Voucher
import com.adviento.calendario.ui.components.EmptyState
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.ScreenHeader
import com.adviento.calendario.ui.components.VoucherTicket
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun VouchersScreen(
    uiState: VouchersUiState,
    onRedeemedChanged: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        VouchersUiState.Loading -> Unit
        is VouchersUiState.ContentError -> MessagePanel(
            stringResource(R.string.content_error_title),
            stringResource(R.string.content_error_body, uiState.reason),
            modifier,
        )
        VouchersUiState.StorageError -> MessagePanel(
            stringResource(R.string.storage_error_title),
            stringResource(R.string.storage_error_body),
            modifier,
        )
        is VouchersUiState.Ready -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item {
                ScreenHeader(
                    stringResource(R.string.vouchers_title),
                    pluralStringResource(R.plurals.vouchers_pending, uiState.pendingCount, uiState.pendingCount),
                )
            }
            if (uiState.saveFailed) {
                item { Text(stringResource(R.string.feedback_storage), color = MaterialTheme.colorScheme.error) }
            }
            if (uiState.available.isEmpty() && uiState.redeemed.isEmpty()) {
                item { EmptyState(stringResource(R.string.vouchers_empty)) }
            }
            if (uiState.available.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.vouchers_available_section)) }
                items(uiState.available, key = { "a${it.day}" }) { item ->
                    VoucherTicket(Voucher(item.title, item.description), false, { onRedeemedChanged(item.day, it) })
                }
            }
            if (uiState.redeemed.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.vouchers_redeemed_section)) }
                items(uiState.redeemed, key = { "r${it.day}" }) { item ->
                    VoucherTicket(Voucher(item.title, item.description), true, { onRedeemedChanged(item.day, it) })
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = Spacing.sm),
    )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun VouchersPreview() {
    AdvientoTheme {
        VouchersScreen(
            VouchersUiState.Ready(
                available = listOf(VoucherItem(1, "Un desayuno en la cama", "Canjealo cuando quieras.")),
                redeemed = listOf(VoucherItem(2, "Una ronda de mates", "Canjealo cuando quieras.")),
                pendingCount = 22,
                saveFailed = false,
            ),
            { _, _ -> },
        )
    }
}
