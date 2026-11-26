package com.adviento.calendario.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adviento.calendario.AdvientoApp

/** Suena a la hora del aviso: avisa de la puerta y deja programada la siguiente. */
class UnlockAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val day = intent.getIntExtra(EXTRA_DAY, 0)
        val force = intent.getBooleanExtra(EXTRA_FORCE, false)
        if (day <= 0) return
        val pending = goAsync()
        (context.applicationContext as AdvientoApp).container.runReminderWork(pending::finish) { onAlarm(day, force) }
    }

    companion object {
        const val EXTRA_DAY = "day"
        const val EXTRA_FORCE = "force"
    }
}
