package com.adviento.calendario.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.adviento.calendario.domain.time.AppClock
import com.adviento.calendario.domain.time.UpcomingUnlock
import java.time.Instant

/**
 * Alarma del sistema para el próximo aviso. Usa alarmas exactas si el sistema lo permite;
 * si no, una aproximada que igual despierta al celular.
 */
class UnlockAlarmScheduler(
    private val context: Context,
    private val clock: AppClock,
) : ReminderAlarms {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun set(next: UpcomingUnlock) = setAlarm(next.at, alarmIntent(next.day, force = false))

    override fun cancel() = alarmManager.cancel(alarmIntent(day = 0, force = false))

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
