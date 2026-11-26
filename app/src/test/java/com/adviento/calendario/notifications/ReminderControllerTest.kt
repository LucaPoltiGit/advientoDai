package com.adviento.calendario.notifications

import com.adviento.calendario.FakeAppSettingsRepository
import com.adviento.calendario.FakeClock
import com.adviento.calendario.domain.time.UnlockPolicy
import com.adviento.calendario.domain.time.UpcomingUnlock
import com.adviento.calendario.model.AppSettings
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderControllerTest {
    private val zone = ZoneId.of("America/Argentina/Buenos_Aires")
    private val clock = FakeClock("2026-12-05T07:00:00")
    private val settings = FakeAppSettingsRepository()
    private val alarms = FakeAlarms()
    private val notified = mutableListOf<Int>()
    private val controller = ReminderController(clock, UnlockPolicy(2026), settings, alarms) { notified += it }

    private class FakeAlarms : ReminderAlarms {
        val scheduled = mutableListOf<UpcomingUnlock?>()

        override fun set(next: UpcomingUnlock) {
            scheduled += next
        }

        override fun cancel() {
            scheduled += null
        }
    }

    private fun at(local: String) = LocalDateTime.parse(local).atZone(zone).toInstant()

    @Test
    fun `programa la proxima puerta a la hora elegida`() = runTest {
        settings.settings.value = AppSettings(reminderMinuteOfDay = 8 * 60 + 30)
        controller.reschedule()
        assertEquals(listOf(UpcomingUnlock(5, at("2026-12-05T08:30:00"))), alarms.scheduled)
    }

    @Test
    fun `con los avisos apagados cancela la alarma`() = runTest {
        settings.settings.value = AppSettings(notificationsEnabled = false)
        controller.reschedule()
        assertEquals(listOf<UpcomingUnlock?>(null), alarms.scheduled)
    }

    @Test
    fun `al sonar avisa una puerta habilitada y programa la siguiente`() = runTest {
        clock.setLocal("2026-12-05T00:00:00")
        controller.onAlarm(day = 5, force = false)
        assertEquals(listOf(5), notified)
        assertEquals(listOf(UpcomingUnlock(6, at("2026-12-06T00:00:00"))), alarms.scheduled)
    }

    @Test
    fun `una alarma adelantada no avisa`() = runTest {
        clock.setLocal("2026-12-04T23:59:00")
        controller.onAlarm(day = 5, force = false)
        assertTrue(notified.isEmpty())
    }

    @Test
    fun `si se apagaron los avisos no avisa aunque suene`() = runTest {
        clock.setLocal("2026-12-05T00:00:00")
        settings.settings.value = AppSettings(notificationsEnabled = false)
        controller.onAlarm(day = 5, force = false)
        assertTrue(notified.isEmpty())
    }

    @Test
    fun `la prueba del tester avisa siempre y no toca la programacion`() = runTest {
        settings.settings.value = AppSettings(notificationsEnabled = false)
        controller.onAlarm(day = 20, force = true)
        assertEquals(listOf(20), notified)
        assertTrue(alarms.scheduled.isEmpty())
    }
}
