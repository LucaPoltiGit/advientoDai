package com.adviento.calendario

import android.app.Application

class AdvientoApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        container.doorNotifier.createChannel()
        // Cada arranque deja programada la próxima puerta, por si algo canceló la alarma.
        container.unlockAlarms.scheduleNext()
    }
}
