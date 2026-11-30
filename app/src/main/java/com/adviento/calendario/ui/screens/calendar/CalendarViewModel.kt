package com.adviento.calendario.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.core.helper.ceilMinutes
import com.adviento.calendario.domain.eastereggs.ActivateUiiaiUseCase
import com.adviento.calendario.domain.eastereggs.ImpatienceDetector
import com.adviento.calendario.domain.eastereggs.MarkEasterEggFoundUseCase
import com.adviento.calendario.domain.eastereggs.SessionEgg
import com.adviento.calendario.domain.repository.AppSettingsRepository
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.time.AppClock
import com.adviento.calendario.domain.time.DoorAccess
import com.adviento.calendario.model.AppSettings
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.sound.AppSound
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.doorStatus
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalendarViewModel(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    private val doorAccess: DoorAccess,
    private val appSettingsRepository: AppSettingsRepository,
    usingTesterData: Flow<Boolean>,
    sessionEasterEgg: Flow<SessionEgg?>,
    uiiaiActivated: Flow<Boolean>,
    private val markEasterEggFound: MarkEasterEggFoundUseCase,
    private val activateUiiai: ActivateUiiaiUseCase,
    private val clock: AppClock,
    private val sound: AppSound = AppSound {},
) : ViewModel() {

    private data class Extras(
        val settings: AppSettings,
        val usingTester: Boolean,
        val notice: LockedNotice?,
        val egg: SessionEgg?,
        val uiiaiActivated: Boolean,
    )

    private val notice = MutableStateFlow<LockedNotice?>(null)
    private val impatience = ImpatienceDetector()
    private var impatientCount = 0

    private val extras = combine(
        appSettingsRepository.settings,
        usingTesterData,
        notice,
        sessionEasterEgg,
        uiiaiActivated,
        ::Extras,
    )

    val uiState: StateFlow<CalendarUiState> = combine(
        flow { emit(contentRepository.load()) },
        progressRepository.progress,
        doorAccess.unlockedDays,
        extras,
    ) { content, progress, unlocked, extras ->
        when (content) {
            is ContentResult.Invalid -> CalendarUiState.ContentError(content.reason)
            is ContentResult.Ready -> CalendarUiState.Ready(
                doors = content.calendar.days.sortedBy { it.day }.map {
                    CalendarDoor(it.day, doorStatus(progress.day(it.day), it.day in unlocked))
                },
                soundEnabled = extras.settings.soundEnabled,
                usingTesterData = extras.usingTester,
                lockedNotice = extras.notice,
                notificationPromptDismissed = extras.settings.notificationPromptDismissed,
                notificationPermissionAsked = extras.settings.notificationPermissionAsked,
                notificationsEnabled = extras.settings.notificationsEnabled,
                easterEgg = extras.egg?.id,
                easterEggForcedTimes = extras.egg?.forcedTimes ?: 0,
                uiiaiActivated = extras.uiiaiActivated,
            )
        }
    }.catch { error ->
        if (error is IOException) emit(CalendarUiState.StorageError) else throw error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), CalendarUiState.Loading)

    fun onLockedDoorClick(day: Int) {
        if (impatience.register(day, clock.now().toEpochMilli())) {
            viewModelScope.launch { sound.play(SoundEffect.Boing) }
            notice.value = LockedNotice.Impatient(day, impatientCount++)
            onEasterEggFound(EasterEggId.ImpatientDoor)
            return
        }
        viewModelScope.launch {
            sound.play(SoundEffect.LockedKnock)
            val wait = doorAccess.timeUntilUnlock(day) ?: return@launch
            val minutes = wait.ceilMinutes()
            notice.value = if (minutes >= MINUTES_PER_DAY) {
                LockedNotice.OnDate(day)
            } else {
                LockedNotice.InTime(day, hours = (minutes / 60).toInt(), minutes = (minutes % 60).toInt())
            }
        }
    }

    /** Una puerta disponible empieza a levantar la solapa. */
    fun onDoorOpening() {
        viewModelScope.launch { sound.play(SoundEffect.DoorFlap) }
    }

    fun onNoticeDismissed() {
        notice.value = null
    }

    fun onEasterEggFound(egg: EasterEggId) {
        viewModelScope.launch {
            try {
                markEasterEggFound(egg)
            } catch (_: IOException) {
                // Si no se pudo guardar, el easter egg se podrá volver a encontrar en otra apertura.
            }
        }
    }

    fun onUiiaiActivated() {
        viewModelScope.launch {
            try {
                activateUiiai()
            } catch (_: IOException) {
                // Baila igual en esta apertura; la próxima quizás vuelva a esperar el primer toque.
            }
        }
    }

    /** Al prender el sonido suena un aviso cortito; al apagarlo, nada. */
    fun onSoundToggled() = updateSettings(after = { sound.play(SoundEffect.SoundOn) }) {
        it.copy(soundEnabled = !it.soundEnabled)
    }

    fun onNotificationPromptDismissed() = updateSettings { it.copy(notificationPromptDismissed = true) }

    fun onNotificationPermissionRequested() = updateSettings { it.copy(notificationPermissionAsked = true) }

    private fun updateSettings(after: suspend () -> Unit = {}, transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            try {
                appSettingsRepository.update(transform)
                after()
            } catch (_: IOException) {
                // El ajuste conserva su valor anterior y la pantalla sigue mostrándolo.
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MINUTES_PER_DAY = 24 * 60L
    }
}
