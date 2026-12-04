package com.adviento.calendario.ui.screens.day

import com.adviento.calendario.domain.repository.VideoState
import com.adviento.calendario.domain.tree.TreeKit

import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.DayProgress

sealed interface DayUiState {
    data object Loading : DayUiState
    data class ContentError(val reason: String) : DayUiState
    data object StorageError : DayUiState
    data class Locked(val day: Int) : DayUiState
    data class Ready(
        val day: AdventDay,
        val progress: DayProgress,
        val codeInput: String,
        val wrongCode: Boolean,
        val celebrating: Boolean,
        val vouchersSpinning: Boolean,
        val saveFailed: Boolean,
        val video: VideoState? = null,
        /** La ruleta de este día; el 8 la caja no gira. */
        val spinsRoulette: Boolean = true,
        /** Vales extra que trae la caja además de la ruleta (el 24). */
        val bonusVouchers: Int = 0,
        /** Recién abierta la caja del 8: invita a armar el arbolito y lleva a la pestaña. */
        val treeInvitation: Boolean = false,
        /** Los adornos que trae esta puerta, del 8 en adelante. */
        val treeKit: TreeKit? = null,
    ) : DayUiState
}
