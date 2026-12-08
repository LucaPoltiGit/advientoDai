package com.adviento.calendario.data.video

import com.adviento.calendario.domain.repository.DayVideoRepository
import com.adviento.calendario.domain.repository.VideoState
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Baja `dia_NN.mp4` de la rama `main` de un repo de GitHub ([repo] = "usuario/nombre") y lo guarda
 * en [folder]. Repo público ([token] vacío): por `raw.githubusercontent.com`, sin límite de pedidos.
 * Repo privado: por la API de contenidos con la clave de solo lectura. Si ya está guardado no vuelve
 * a bajarlo. Un 404 significa que ese día todavía no tiene video.
 */
class GitHubVideoRepository(
    private val folder: File,
    private val repo: String,
    private val token: String,
    private val io: CoroutineDispatcher,
    private val apiBase: String = "https://api.github.com",
    private val rawBase: String = "https://raw.githubusercontent.com",
) : DayVideoRepository {

    override fun load(day: Int, refresh: Boolean): Flow<VideoState> = flow {
        val target = File(folder, fileName(day))
        when {
            !refresh && target.isFile && target.length() > 0 -> emit(VideoState.Ready(target.path))
            repo.isBlank() -> emit(VideoState.NotConfigured)
            else -> emit(download(day, target, refresh))
        }
    }.flowOn(io)

    /**
     * Con [fresh] pide que no le den una copia vieja: GitHub guarda los archivos unos minutos en su
     * caché, y sin esto un video recién reemplazado podía volver a bajar el anterior.
     */
    private suspend fun FlowCollector<VideoState>.download(day: Int, target: File, fresh: Boolean): VideoState {
        emit(VideoState.Downloading(null))
        val connection = try {
            val base = if (token.isBlank()) {
                "$rawBase/$repo/$BRANCH/${fileName(day)}"
            } else {
                "$apiBase/repos/$repo/contents/${fileName(day)}"
            }
            val url = if (fresh) "$base?v=${System.currentTimeMillis()}" else base
            (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MILLIS
                readTimeout = TIMEOUT_MILLIS
                if (fresh) {
                    useCaches = false
                    setRequestProperty("Cache-Control", "no-cache")
                }
                if (token.isNotBlank()) {
                    setRequestProperty("Accept", "application/vnd.github.raw")
                    setRequestProperty("Authorization", "Bearer $token")
                }
            }
        } catch (_: IOException) {
            return VideoState.Offline
        }
        return try {
            when (connection.responseCode) {
                HttpURLConnection.HTTP_OK -> save(connection, target)
                HttpURLConnection.HTTP_NOT_FOUND -> VideoState.NotYet
                else -> VideoState.Offline
            }
        } catch (_: IOException) {
            VideoState.Offline
        } finally {
            connection.disconnect()
        }
    }

    /** Escribe primero a un `.part` y lo renombra al final: un corte a mitad no deja un video roto. */
    private suspend fun FlowCollector<VideoState>.save(
        connection: HttpURLConnection,
        target: File,
    ): VideoState {
        folder.mkdirs()
        val partial = File(folder, target.name + ".part")
        val total = connection.contentLengthLong.takeIf { it > 0 }
        var lastReported = -1
        connection.inputStream.use { input ->
            partial.outputStream().use { output ->
                val buffer = ByteArray(BUFFER_BYTES)
                var copied = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    copied += read
                    if (total != null) {
                        val percent = (copied * 100 / total).toInt()
                        if (percent != lastReported) {
                            lastReported = percent
                            emit(VideoState.Downloading(percent / 100f))
                        }
                    }
                }
            }
        }
        // Al recargar, el viejo se borra recién ahora que el nuevo bajó entero.
        if (target.exists()) target.delete()
        if (!partial.renameTo(target)) throw IOException("No se pudo guardar ${target.name}")
        return VideoState.Ready(target.path)
    }

    override suspend fun clearDownloads() {
        withContext(io) { folder.listFiles()?.forEach { it.delete() } }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 15_000
        private const val BRANCH = "main"
        private const val BUFFER_BYTES = 64 * 1024

        fun fileName(day: Int) = "dia_${day.toString().padStart(2, '0')}.mp4"
    }
}
