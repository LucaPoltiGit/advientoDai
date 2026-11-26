package com.adviento.calendario.notifications

import com.adviento.calendario.domain.time.UpcomingUnlock

/** Alarma única del sistema que despierta la app para avisar de una puerta. */
interface ReminderAlarms {
    fun set(next: UpcomingUnlock)

    fun cancel()
}

/** Publica el aviso de una puerta. */
fun interface DoorNotifications {
    fun notifyDoorOpened(day: Int)
}
