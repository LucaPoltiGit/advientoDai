package com.adviento.calendario

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.adviento.calendario.ui.AdvientoRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as AdvientoApp).container
        if (savedInstanceState == null) container.easterEggSession.startNewSession()
        setContent { AdvientoRoot(container) }
    }
}
