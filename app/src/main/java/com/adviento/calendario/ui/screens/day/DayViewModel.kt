package com.adviento.calendario.ui.screens.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.AppSettingsRepository
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.usecase.OpenDoorResult
import com.adviento.calendario.domain.usecase.OpenDoorUseCase
import com.adviento.calendario.domain.usecase.SetVoucherRedeemedUseCase
import com.adviento.calendario.domain.usecase.ValidateCodeResult
import com.adviento.calendario.domain.usecase.ValidateCodeUseCase
import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.sound.SoundEffects
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DayViewModel(
    private val day: Int,
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    private val appSettingsRepository: AppSettingsRepository,
    private val openDoor: OpenDoorUseCase,
    private val validateCode: ValidateCodeUseCase,
    private val setVoucherRedeemed: SetVoucherRedeemedUseCase,
    private val soundEffects: SoundEffects,
) : ViewModel() {

    private data class Form(
        val locked: Boolean = false,
        val codeInput: String = "",
        val wrongCode: Boolean = false,
        val celebration: Celebration? = null,
        val saveFailed: Boolean = false,
    )

    private val form = MutableStateFlow(Form())

    val uiState: StateFlow<DayUiState> = combine(
        flow { emit(contentRepository.load()) },
        progressRepository.progress,
        form,
    ) { content, progress, form ->
        val dayProgress = progress.day(day)
        when {
            content is ContentResult.Invalid -> DayUiState.ContentError(content.reason)
            form.locked -> DayUiState.Locked(day)
            // Hasta que se registre la apertura no se muestra nada del día.
            !dayProgress.isOpened -> DayUiState.Loading
            content is ContentResult.Ready -> DayUiState.Ready(
                day = content.calendar.day(day),
                progress = dayProgress,
                codeInput = form.codeInput,
                wrongCode = form.wrongCode,
                celebration = form.celebration,
                saveFailed = form.saveFailed,
            )
            else -> DayUiState.Loading
        }
    }.catch { error ->
        if (error is IOException) emit(DayUiState.StorageError) else throw error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DayUiState.Loading)

    init {
        launchWrite {
            when (openDoor(day)) {
                OpenDoorResult.Opened -> play(SoundEffect.DoorOpened)
                OpenDoorResult.AlreadyOpen -> Unit
                OpenDoorResult.Locked -> form.update { it.copy(locked = true) }
            }
        }
    }

    fun onCodeChanged(code: String) = form.update { it.copy(codeInput = code, wrongCode = false) }

    fun onCodeSubmitted() {
        val adventDay = (uiState.value as? DayUiState.Ready)?.day ?: return
        val code = form.value.codeInput
        launchWrite { handleCode(adventDay, code) }
    }

    fun onCelebrationFinished() = form.update { it.copy(celebration = null) }

    fun onVoucherRedeemedChanged(redeemed: Boolean) = launchWrite { setVoucherRedeemed(day, redeemed) }

    private suspend fun handleCode(adventDay: AdventDay, code: String) {
        when (val result = validateCode(adventDay, code)) {
            is ValidateCodeResult.Revealed -> {
                val celebration = if (result.gift == null) Celebration.Revealed else Celebration.Gift
                form.update { it.copy(codeInput = "", celebration = celebration) }
                play(if (result.gift == null) SoundEffect.CodeRevealed else SoundEffect.GiftRevealed)
            }
            ValidateCodeResult.WrongCode -> form.update { it.copy(wrongCode = true) }
            ValidateCodeResult.AlreadyRevealed, ValidateCodeResult.DoorClosed -> Unit
        }
    }

    private suspend fun play(effect: SoundEffect) {
        if (appSettingsRepository.settings.first().soundEnabled) soundEffects.play(effect)
    }

    private fun launchWrite(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                form.update { it.copy(saveFailed = false) }
                block()
            } catch (_: IOException) {
                form.update { it.copy(saveFailed = true) }
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
