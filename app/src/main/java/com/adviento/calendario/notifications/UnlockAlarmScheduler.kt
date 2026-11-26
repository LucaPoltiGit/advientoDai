package com.adviento.calendario.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.adviento.calendario.domain.time.AppClock
import com.adviento.calendario.domain.time.UnlockPolicy
import java.time.Instant

/**
 * Programa una sola alarma: la de la próxima puerta. Al sonar, el receptor avisa y programa la siguiente.
 * Usa alarmas exactas si el sistema lo permite; si no, una aproximada que igual despierta al celular.
 */
class UnlockAlarmScheduler(
    private val context: Context,
    private val clock: AppClock,
    private val policy: UnlockPolicy,
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun scheduleNext() {
        val next = policy.nextUnlock(clock.now(), clock.zone())
        if (next == null) {
            alarmManager.cancel(alarmIntent(day = 0, force = false))
            return
        }
        setAlarm(next.at, alarmIntent(next.day, force = false))
    }

    fun hasUpcoming(): Boolean = policy.nextUnlock(clock.now(), clock.zone()) != null

    /** El aviso corresponde si la puerta ya está habilitada; protege de alarmas adelantadas. */
    fun isUnlockedNow(day: Int): Boolean = day in policy.unlockedDays(clock.today())

    /** Solo para el Modo Tester: avisa de [day] dentro de unos segundos, esté habilitada o no. */
    fun scheduleTest(day: Int, delaySeconds: Long) {
        setAlarm(clock.now().plusSeconds(delaySeconds), alarmIntent(day, force = true, requestCode = TEST_REQUEST))
    }

    private fun setAlarm(at: Instant, intent: PendingIntent) {
        val millis = at.toEpochMilli()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, intent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, intent)
        }
    }

    private fun alarmIntent(day: Int, force: Boolean, requestCode: Int = UNLOCK_REQUEST): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, UnlockAlarmReceiver::class.java)
                .putExtra(UnlockAlarmReceiver.EXTRA_DAY, day)
                .putExtra(UnlockAlarmReceiver.EXTRA_FORCE, force),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private companion object {
        const val UNLOCK_REQUEST = 100
        const val TEST_REQUEST = 101
    }
}
