package com.adviento.calendario

import android.app.Application

class AdvientoApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
