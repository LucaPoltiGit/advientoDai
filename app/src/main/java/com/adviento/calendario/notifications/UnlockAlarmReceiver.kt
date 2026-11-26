package com.adviento.calendario.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adviento.calendario.AdvientoApp

/** Suena a las 00:00: avisa de la puerta nueva y deja programada la siguiente. */
class UnlockAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val container = (context.applicationContext as AdvientoApp).container
        val day = intent.getIntExtra(EXTRA_DAY, 0)
        val force = intent.getBooleanExtra(EXTRA_FORCE, false)
        if (day > 0 && (force || container.unlockAlarms.isUnlockedNow(day))) {
            container.doorNotifier.notifyDoorOpened(day)
        }
        if (!force) container.unlockAlarms.scheduleNext()
    }

    companion object {
        const val EXTRA_DAY = "day"
        const val EXTRA_FORCE = "force"
    }
}
