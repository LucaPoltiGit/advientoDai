package com.adviento.calendario.domain.usecase

import com.adviento.calendario.domain.repository.DayVideoRepository
import com.adviento.calendario.domain.repository.VideoState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * El video de un día pedido desde una pantalla: [play] lo busca (o lo baja) y [state] cuenta en qué
 * anda; `null` es que no se pidió o ya se cerró.
 */
class DayVideoPlayback(
    private val scope: CoroutineScope,
    private val repository: DayVideoRepository,
    private val day: Int,
) {
    private val current = MutableStateFlow<VideoState?>(null)
    val state: StateFlow<VideoState?> = current.asStateFlow()
    private var job: Job? = null

    fun play() = start(refresh = false)

    /** Lo vuelve a bajar aunque ya esté guardado (por si se reemplazó) y lo reproduce. */
    fun reload() = start(refresh = true)

    private fun start(refresh: Boolean) {
        if (current.value is VideoState.Downloading) return
        job?.cancel()
        job = scope.launch { repository.load(day, refresh).collect { current.value = it } }
    }

    fun close() {
        job?.cancel()
        current.value = null
    }
}
