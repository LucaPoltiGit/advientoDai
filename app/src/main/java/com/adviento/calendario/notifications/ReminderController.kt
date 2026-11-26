package com.adviento.calendario.notifications

import com.adviento.calendario.domain.repository.AppSettingsRepository
import com.adviento.calendario.domain.time.AppClock
import com.adviento.calendario.domain.time.UnlockPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Decide qué alarma corresponde según los ajustes y si un aviso tiene que salir. */
class ReminderController(
    private val clock: AppClock,
    private val policy: UnlockPolicy,
    private val settingsRepository: AppSettingsRepository,
    private val alarms: ReminderAlarms,
    private val notifications: DoorNotifications,
) {
    suspend fun reschedule() {
        val settings = settingsRepository.settings.first()
        val next = if (settings.notificationsEnabled) {
            policy.nextReminder(clock.now(), clock.zone(), settings.reminderTime)
        } else {
            null
        }
        if (next == null) alarms.cancel() else alarms.set(next)
    }

    /** [force] lo usa solo el Modo Tester: avisa igual y no toca la programación. */
    suspend fun onAlarm(day: Int, force: Boolean) {
        if (force) {
            notifications.notifyDoorOpened(day)
            return
        }
        val enabled = settingsRepository.settings.first().notificationsEnabled
        // Si la alarma llega antes de tiempo, la puerta todavía no está habilitada: no se avisa.
        if (enabled && day in policy.unlockedDays(clock.today())) notifications.notifyDoorOpened(day)
        reschedule()
    }

    /** Reprograma cada vez que cambian el interruptor o la hora. */
    fun watchSettings(scope: CoroutineScope): Job = scope.launch {
        settingsRepository.settings
            .map { it.notificationsEnabled to it.reminderMinuteOfDay }
            .distinctUntilChanged()
            .collect { reschedule() }
    }

    /** Quedan puertas por habilitarse esta temporada. */
    fun seasonHasUpcoming(): Boolean = policy.nextUnlock(clock.now(), clock.zone()) != null
}
