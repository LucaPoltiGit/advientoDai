package com.adviento.calendario.ui.screens.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.AppSettingsRepository
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.DayVideoRepository
import com.adviento.calendario.domain.usecase.DayVideoPlayback
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.usecase.OpenDoorResult
import com.adviento.calendario.domain.usecase.OpenDoorUseCase
import com.adviento.calendario.domain.usecase.SolveHintUseCase
import com.adviento.calendario.domain.usecase.DrawVouchersUseCase
import com.adviento.calendario.domain.usecase.VoucherPlan
import com.adviento.calendario.domain.tree.TreeCatalog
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
    private val drawVouchers: DrawVouchersUseCase,
    private val solveHint: SolveHintUseCase,
    private val soundEffects: SoundEffects,
    dayVideos: DayVideoRepository,
) : ViewModel() {

    private data class Form(
        val locked: Boolean = false,
        val codeInput: String = "",
        val wrongCode: Boolean = false,
        val celebrating: Boolean = false,
        val vouchersSpinning: Boolean = false,
        val treeInvitation: Boolean = false,
        val saveFailed: Boolean = false,
    )

    private val form = MutableStateFlow(Form())
    private val video = DayVideoPlayback(viewModelScope, dayVideos, day)

    val uiState: StateFlow<DayUiState> = combine(
        flow { emit(contentRepository.load()) },
        progressRepository.progress,
        form,
        video.state,
    ) { content, progress, form, video ->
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
                celebrating = form.celebrating,
                vouchersSpinning = form.vouchersSpinning,
                saveFailed = form.saveFailed,
                video = video,
                spinsRoulette = VoucherPlan.spinsRoulette(day),
                bonusVouchers = if (VoucherPlan.spinsRoulette(day)) VoucherPlan.bonus(day).size else 0,
                treeInvitation = form.treeInvitation,
                treeKit = TreeCatalog.kit(day),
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

    fun onCelebrationFinished() = form.update { it.copy(celebrating = false) }

    /** Ahorcado o puzzle resuelto, o pista extra pedida: queda guardado para siempre. */
    fun onHintSolved() = launchWrite {
        if (solveHint(day)) play(SoundEffect.HintSolved)
    }

    /** Sonidos de los minijuegos; respetan el silencio de la app. */
    fun onGameSound(effect: SoundEffect) {
        viewModelScope.launch { play(effect) }
    }

    /** Toque en la caja: la ruleta arranca a girar ya y frena cuando se guardó lo que salió. */
    fun onVoucherBoxOpened() {
        if (!VoucherPlan.spinsRoulette(day)) return openTreeInvitation()
        if (form.value.vouchersSpinning) return
        form.update { it.copy(vouchersSpinning = true, saveFailed = false) }
        viewModelScope.launch {
            play(SoundEffect.BoxOpened)
            try {
                if (drawVouchers(day) == null) form.update { it.copy(vouchersSpinning = false) }
            } catch (_: IOException) {
                form.update { it.copy(vouchersSpinning = false, saveFailed = true) }
            }
        }
    }

    /** El 8: sin ruleta, se guardan los vales de regalo y aparece la invitación al arbolito. */
    private fun openTreeInvitation() {
        form.update { it.copy(saveFailed = false) }
        viewModelScope.launch {
            play(SoundEffect.BoxOpened)
            try {
                if (drawVouchers(day) != null && VoucherPlan.invitesToTree(day)) {
                    play(SoundEffect.RouletteWin)
                    form.update { it.copy(treeInvitation = true) }
                }
            } catch (_: IOException) {
                form.update { it.copy(saveFailed = true) }
            }
        }
    }

    fun onPlayVideo() = video.play()

    fun onReloadVideo() = video.reload()

    fun onVideoClosed() = video.close()

    private suspend fun handleCode(adventDay: AdventDay, code: String) {
        when (validateCode(adventDay, code)) {
            ValidateCodeResult.Revealed -> {
                form.update { it.copy(codeInput = "", celebrating = true) }
                play(SoundEffect.CodeRevealed)
            }
            ValidateCodeResult.WrongCode -> {
                form.update { it.copy(wrongCode = true) }
                play(SoundEffect.WrongCode)
            }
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
