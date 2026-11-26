package com.adviento.calendario.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adviento.calendario.AdvientoApp

/** Las alarmas se pierden al reiniciar y quedan corridas si cambia la hora o la zona: se reprograman. */
class RescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in HANDLED_ACTIONS) return
        val pending = goAsync()
        (context.applicationContext as AdvientoApp).container.runReminderWork(pending::finish) { reschedule() }
    }

    private companion object {
        val HANDLED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }
}
