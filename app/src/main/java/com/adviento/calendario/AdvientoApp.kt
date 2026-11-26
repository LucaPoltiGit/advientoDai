package com.adviento.calendario

import android.app.Application

class AdvientoApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        container.doorNotifier.createChannel()
        // Programa el próximo aviso al arrancar y cada vez que cambian los ajustes de avisos.
        container.startReminders()
    }
}
