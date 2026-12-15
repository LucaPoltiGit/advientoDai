package com.adviento.calendario.ui.screens.vouchers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.VoucherKind
import com.adviento.calendario.ui.components.EmptyState
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.ScreenHeader
import com.adviento.calendario.ui.components.VoucherCard
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.screens.vouchers.components.ClauseDialog
import com.adviento.calendario.ui.screens.vouchers.components.HeartsBurst
import com.adviento.calendario.ui.screens.vouchers.components.RedeemConfirmDialog
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing
import kotlinx.coroutines.launch

@Composable
fun VouchersScreen(
    uiState: VouchersUiState,
    onOpenMenu: () -> Unit,
    onRedeem: (VoucherKind) -> Unit,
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
        is VouchersUiState.Ready -> VouchersContent(uiState, onOpenMenu, onRedeem, modifier)
    }
}

@Composable
private fun VouchersContent(
    state: VouchersUiState.Ready,
    onOpenMenu: () -> Unit,
    onRedeem: (VoucherKind) -> Unit,
    modifier: Modifier,
) {
    var confirming by rememberSaveable { mutableStateOf<VoucherKind?>(null) }
    var showClause by rememberSaveable { mutableStateOf(false) }
    var hearts by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()
    val redeemedMessage = stringResource(R.string.voucher_redeemed_done)
    val countOf = { kind: VoucherKind -> state.available.firstOrNull { it.kind == kind }?.count ?: 0 }

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item {
                ScreenHeader(
                    stringResource(R.string.vouchers_title),
                    if (state.totalAvailable > 0) {
                        pluralStringResource(R.plurals.vouchers_count, state.totalAvailable, state.totalAvailable)
                    } else {
                        pluralStringResource(R.plurals.vouchers_pending_doors, state.closedBoxes, state.closedBoxes)
                    },
                    onOpenMenu,
                )
            }
            if (state.saveFailed) {
                item { Text(stringResource(R.string.feedback_storage), color = MaterialTheme.colorScheme.error) }
            }
            item { SectionTitle(stringResource(R.string.vouchers_available_section)) }
            if (state.available.isEmpty()) {
                item { EmptyState(stringResource(R.string.vouchers_empty)) }
            }
            items(state.available, key = { it.kind.name }) { stack ->
                VoucherCard(
                    stack.kind,
                    count = stack.count,
                    onRedeem = { confirming = stack.kind },
                    onClause = { showClause = true },
                    modifier = Modifier.animateItem(),
                )
            }
            item { SectionTitle(stringResource(R.string.vouchers_unlimited_section)) }
            items(state.unlimited, key = { it.name }) { kind ->
                VoucherCard(kind, onRedeem = { confirming = kind }, onClause = { showClause = true })
            }
        }
        HeartsBurst(hearts, reducedMotion)
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }

    confirming?.let { kind ->
        RedeemConfirmDialog(
            kind = kind,
            count = countOf(kind),
            onConfirm = {
                confirming = null
                onRedeem(kind)
                if (kind.unlimited) hearts++
                scope.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    snackbar.showSnackbar(redeemedMessage)
                }
            },
            onDismiss = { confirming = null },
        )
    }
    if (showClause) ClauseDialog(onDismiss = { showClause = false })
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

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun VouchersPreview() {
    AdvientoTheme {
        VouchersScreen(
            VouchersUiState.Ready(
                unlimited = listOf(VoucherKind.Kisses, VoucherKind.Hugs),
                available = listOf(VoucherStack(VoucherKind.Mate, 2), VoucherStack(VoucherKind.Tickles, 1)),
                closedBoxes = 20,
                saveFailed = false,
            ),
            onOpenMenu = {},
            onRedeem = {},
        )
    }
}
