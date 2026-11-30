package com.adviento.calendario.ui.screens.vouchers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.usecase.RedeemVoucherUseCase
import com.adviento.calendario.model.VoucherKind
import com.adviento.calendario.sound.AppSound
import com.adviento.calendario.sound.SoundEffect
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
    private val redeemVoucher: RedeemVoucherUseCase,
    private val sound: AppSound = AppSound {},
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
                val available = progress.availableVouchers()
                VouchersUiState.Ready(
                    unlimited = VoucherKind.entries.filter { it.unlimited },
                    available = VoucherKind.prizes.mapNotNull { kind -> available[kind]?.let { VoucherStack(kind, it) } },
                    closedBoxes = content.calendar.days.count { progress.day(it.day).vouchers == null },
                    saveFailed = failed,
                )
            }
        }
    }.catch { error ->
        if (error is IOException) emit(VouchersUiState.StorageError) else throw error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VouchersUiState.Loading)

    fun onRedeem(kind: VoucherKind) {
        viewModelScope.launch {
            try {
                saveFailed.value = false
                redeemVoucher(kind)
                sound.play(if (kind.unlimited) SoundEffect.Kiss else SoundEffect.Stamp)
            } catch (_: IOException) {
                saveFailed.value = true
            }
        }
    }
}
