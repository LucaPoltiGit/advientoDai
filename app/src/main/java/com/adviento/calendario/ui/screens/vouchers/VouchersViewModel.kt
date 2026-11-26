package com.adviento.calendario.ui.screens.vouchers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.usecase.SetVoucherRedeemedUseCase
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VouchersViewModel(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    private val setVoucherRedeemed: SetVoucherRedeemedUseCase,
) : ViewModel() {

    private val saveFailed = MutableStateFlow(false)

    val uiState: StateFlow<VouchersUiState> = combine(
        flow { emit(contentRepository.load()) },
        progressRepository.progress,
        saveFailed,
    ) { content, progress, failed ->
        when (content) {
            is ContentResult.Invalid -> VouchersUiState.ContentError(content.reason)
            is ContentResult.Ready -> {
                val days = content.calendar.days.sortedBy { it.day }
                val opened = days.filter { progress.day(it.day).isOpened }
                val (redeemed, available) = opened.partition { progress.day(it.day).voucherRedeemedAt != null }
                val toItem = { day: com.adviento.calendario.model.AdventDay ->
                    VoucherItem(day.day, day.voucher.title, day.voucher.description)
                }
                VouchersUiState.Ready(
                    available = available.map(toItem),
                    redeemed = redeemed.map(toItem),
                    pendingCount = days.size - opened.size,
                    saveFailed = failed,
                )
            }
        }
    }.catch { error ->
        if (error is IOException) emit(VouchersUiState.StorageError) else throw error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VouchersUiState.Loading)

    fun onRedeemedChanged(day: Int, redeemed: Boolean) {
        viewModelScope.launch {
            try {
                saveFailed.value = false
                setVoucherRedeemed(day, redeemed)
            } catch (_: IOException) {
                saveFailed.value = true
            }
        }
    }
}
