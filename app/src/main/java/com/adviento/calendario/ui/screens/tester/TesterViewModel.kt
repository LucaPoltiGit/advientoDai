package com.adviento.calendario.ui.screens.tester

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.core.constants.FIRST_DAY
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.repository.TreeRepository
import com.adviento.calendario.model.TreeState
import com.adviento.calendario.domain.repository.TesterSettingsRepository
import com.adviento.calendario.domain.time.DoorAccess
import com.adviento.calendario.domain.usecase.OpenDoorResult
import com.adviento.calendario.domain.usecase.OpenDoorUseCase
import com.adviento.calendario.domain.usecase.SolveHintUseCase
import com.adviento.calendario.domain.usecase.DrawVouchersUseCase
import com.adviento.calendario.domain.usecase.ValidateCodeResult
import com.adviento.calendario.domain.usecase.ValidateCodeUseCase
import com.adviento.calendario.model.AdventCalendar
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.TesterSettings
import com.adviento.calendario.ui.components.doorStatus
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.adviento.calendario.domain.repository.GameProgressRepository
import com.adviento.calendario.domain.repository.HouseRepository
import com.adviento.calendario.model.game16.GameProgress
import com.adviento.calendario.model.house.HouseState

class TesterViewModel(
    private val contentRepository: ContentRepository,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: TesterSettingsRepository,
    doorAccess: DoorAccess,
    private val openDoor: OpenDoorUseCase,
    private val validateCode: ValidateCodeUseCase,
    private val drawVouchers: DrawVouchersUseCase,
    private val solveHint: SolveHintUseCase,
    private val treeRepository: TreeRepository,
    private val houseRepository: HouseRepository,
    private val gameRepository: GameProgressRepository,
) : ViewModel() {

    private data class Form(
        val selectedDay: Int = FIRST_DAY,
        val codeInput: String = "",
        val feedback: TesterFeedback? = null,
    )

    private val form = MutableStateFlow(Form())

    val uiState: StateFlow<TesterUiState> = combine(
        flow { emit(contentRepository.load()) },
        progressRepository.progress,
        settingsRepository.settings,
        doorAccess.unlockedDays,
        form,
    ) { content, progress, settings, unlocked, form ->
        when (content) {
            is ContentResult.Invalid -> TesterUiState.ContentError(content.reason)
            is ContentResult.Ready -> readyState(content.calendar, progress, settings, unlocked, form)
        }
    }.catch { error ->
        if (error is IOException) emit(TesterUiState.StorageError) else throw error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), TesterUiState.Loading)

    fun onDaySelected(day: Int) {
        form.value = Form(selectedDay = day)
    }

    fun onSimulatedDayChanged(day: Int?) = launchWrite {
        settingsRepository.update { it.copy(simulatedDay = day) }
        if (day != null) onDaySelected(day)
    }

    fun onUseInAppChanged(useInApp: Boolean) = launchWrite {
        settingsRepository.update { it.copy(useInApp = useInApp) }
    }

    fun onForcedChanged(forced: Boolean) {
        val day = form.value.selectedDay
        launchWrite {
            settingsRepository.update {
                it.copy(forcedDays = if (forced) it.forcedDays + day else it.forcedDays - day)
            }
        }
    }

    fun onOpenDoor() {
        val day = form.value.selectedDay
        launchWrite {
            val feedback = when (openDoor(day)) {
                OpenDoorResult.Opened -> TesterFeedback.DoorOpened
                OpenDoorResult.AlreadyOpen -> TesterFeedback.DoorAlreadyOpen
                OpenDoorResult.Locked -> TesterFeedback.DoorLocked
            }
            showFeedback(day, feedback)
        }
    }

    fun onCodeChanged(code: String) = form.update { it.copy(codeInput = code, feedback = null) }

    fun onCodeSubmitted() {
        val selected = (uiState.value as? TesterUiState.Ready)?.selected?.day ?: return
        val code = form.value.codeInput
        launchWrite {
            val result = validateCode(selected, code)
            val feedback = when (result) {
                ValidateCodeResult.Revealed -> TesterFeedback.Revealed
                ValidateCodeResult.AlreadyRevealed -> TesterFeedback.AlreadyRevealed
                ValidateCodeResult.WrongCode -> TesterFeedback.WrongCode
                ValidateCodeResult.DoorClosed -> TesterFeedback.DoorClosed
            }
            if (result is ValidateCodeResult.Revealed) form.update { it.copy(codeInput = "") }
            showFeedback(selected.day, feedback)
        }
    }

    /** Vuelve a cerrar la caja de vales del día elegido, para tirar la ruleta otra vez. */
    fun onVouchersCleared() {
        val day = form.value.selectedDay
        launchWrite { drawVouchers.clear(day) }
    }

    /** Marca la pista del día elegido como resuelta, o la vuelve a cerrar. */
    fun onHintSolvedChanged(solved: Boolean) {
        val day = form.value.selectedDay
        launchWrite { if (solved) solveHint(day) else solveHint.clear(day) }
    }

    fun onReset() = launchWrite {
        progressRepository.reset()
        treeRepository.update { TreeState() }
        houseRepository.update { HouseState() }
        gameRepository.update { GameProgress() }
        settingsRepository.update { TesterSettings() }
        form.value = Form(feedback = TesterFeedback.ResetDone)
    }

    private fun showFeedback(day: Int, feedback: TesterFeedback) = form.update {
        if (it.selectedDay == day) it.copy(feedback = feedback) else it
    }

    private fun launchWrite(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (_: IOException) {
                form.update { it.copy(feedback = TesterFeedback.StorageFailed) }
            }
        }
    }

    private fun readyState(
        calendar: AdventCalendar,
        progress: AdventProgress,
        settings: TesterSettings,
        unlocked: Set<Int>,
        form: Form,
    ) = TesterUiState.Ready(
        simulatedDay = settings.simulatedDay,
        useInApp = settings.useInApp,
        doors = calendar.days.sortedBy { it.day }.map {
            TesterDoor(it.day, doorStatus(progress.day(it.day), it.day in unlocked))
        },
        selected = TesterDay(
            day = calendar.day(form.selectedDay),
            progress = progress.day(form.selectedDay),
            isForced = form.selectedDay in settings.forcedDays,
        ),
        codeInput = form.codeInput,
        feedback = form.feedback,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
