package com.adviento.calendario.domain.repository

import kotlinx.coroutines.flow.Flow

/** En qué anda el video de un día. */
sealed interface VideoState {
    /** Bajándolo; [progress] de 0 a 1, o `null` si no se sabe el tamaño. */
    data class Downloading(val progress: Float?) : VideoState

    /** Listo en el celular, en [path]. */
    data class Ready(val path: String) : VideoState

    /** Todavía no se subió el video de ese día. */
    data object NotYet : VideoState

    /** No se pudo bajar (sin conexión o el servidor no respondió). */
    data object Offline : VideoState

    /** La app no tiene configurado de dónde bajar los videos. */
    data object NotConfigured : VideoState
}

/** Videos de los días: se bajan una vez y después se reproducen sin conexión. */
interface DayVideoRepository {
    /**
     * El video del día: el guardado, o lo baja si no está. Con [refresh] lo vuelve a bajar aunque
     * ya esté (por si se reemplazó en el repo); si no se puede, el guardado queda como estaba.
     */
    fun load(day: Int, refresh: Boolean = false): Flow<VideoState>

    /** Borra los videos ya bajados, para volver a buscarlos (por si se reemplazó alguno). */
    suspend fun clearDownloads()
}
