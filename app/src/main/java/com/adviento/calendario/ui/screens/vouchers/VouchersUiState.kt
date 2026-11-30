package com.adviento.calendario.ui.screens.vouchers

import com.adviento.calendario.model.VoucherKind

sealed interface VouchersUiState {
    data object Loading : VouchersUiState
    data class ContentError(val reason: String) : VouchersUiState
    data object StorageError : VouchersUiState
    data class Ready(
        val unlimited: List<VoucherKind>,
        val available: List<VoucherStack>,
        /** Puertas cuya caja de vales todavía no se abrió. */
        val closedBoxes: Int,
        val saveFailed: Boolean,
    ) : VouchersUiState {
        val totalAvailable: Int get() = available.sumOf { it.count }
    }
}

data class VoucherStack(val kind: VoucherKind, val count: Int)
