package com.adviento.calendario.ui.screens.vouchers

sealed interface VouchersUiState {
    data object Loading : VouchersUiState
    data class ContentError(val reason: String) : VouchersUiState
    data object StorageError : VouchersUiState
    data class Ready(
        val available: List<VoucherItem>,
        val redeemed: List<VoucherItem>,
        /** Vales que todavía no salieron porque su puerta no se abrió. */
        val pendingCount: Int,
        val saveFailed: Boolean,
    ) : VouchersUiState
}

data class VoucherItem(val day: Int, val title: String, val description: String)
