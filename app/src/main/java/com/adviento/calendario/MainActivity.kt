package com.adviento.calendario

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.adviento.calendario.ui.AdvientoRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // En la de prueba el tema es siempre oscuro: íconos de la barra de estado claros.
        if (BuildConfig.DEBUG) {
            enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT))
        } else {
            enableEdgeToEdge()
        }
        val container = (application as AdvientoApp).container
        if (savedInstanceState == null) container.easterEggSession.startNewSession()
        setContent { AdvientoRoot(container) }
    }
}
