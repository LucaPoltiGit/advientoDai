package com.adviento.calendario.data.video

import com.adviento.calendario.domain.repository.VideoState
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.concurrent.thread
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GitHubVideoRepositoryTest {
    private val video = ByteArray(200_000) { (it % 251).toByte() }
    private val requests = mutableListOf<Pair<String, String?>>()
    private lateinit var server: ServerSocket
    private lateinit var folder: File

    /** Servidor HTTP mínimo: responde el video para `dia_03.mp4` y 404 para el resto. */
    @Before
    fun setUp() {
        folder = Files.createTempDirectory("videos").toFile()
        server = ServerSocket(0, 50, InetAddress.getLoopbackAddress())
        thread(isDaemon = true) {
            while (!server.isClosed) {
                val socket = try {
                    server.accept()
                } catch (_: java.io.IOException) {
                    break
                }
                socket.use { client ->
                    val reader = client.getInputStream().bufferedReader()
                    val path = reader.readLine().orEmpty().split(" ").getOrElse(1) { "" }
                    var authorization: String? = null
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (line.isEmpty()) break
                        if (line.startsWith("Authorization:", ignoreCase = true)) authorization = line.substringAfter(":").trim()
                    }
                    synchronized(requests) { requests += path to authorization }
                    val out = client.getOutputStream()
                    if (path.substringBefore("?").endsWith("dia_03.mp4")) {
                        out.write(headers("200 OK", video.size))
                        out.write(video)
                    } else {
                        out.write(headers("404 Not Found", 0))
                    }
                    out.flush()
                }
            }
        }
    }

    private fun headers(status: String, length: Int) =
        listOf("HTTP/1.1 $status", "Content-Length: $length", "Connection: close", "", "")
            .joinToString("\r\n")
            .toByteArray()

    @After
    fun tearDown() {
        server.close()
        folder.deleteRecursively()
    }

    private fun repository(repo: String = "alguien/videos", token: String = "clave") = GitHubVideoRepository(
        folder = folder,
        repo = repo,
        token = token,
        io = Dispatchers.IO,
        apiBase = "http://127.0.0.1:${server.localPort}",
        rawBase = "http://127.0.0.1:${server.localPort}/raw",
    )

    @Test
    fun `baja el video con la clave, lo guarda y la segunda vez no lo vuelve a pedir`() = runTest {
        val states = repository().load(3).toList()
        val ready = states.last() as VideoState.Ready
        assertTrue(states.first() is VideoState.Downloading)
        assertEquals(1f, (states[states.size - 2] as VideoState.Downloading).progress)
        assertArrayEquals(video, File(ready.path).readBytes())
        assertEquals(listOf("/repos/alguien/videos/contents/dia_03.mp4" to "Bearer clave"), requests)

        assertEquals(listOf(ready), repository().load(3).toList())
        assertEquals(1, requests.size)
    }

    @Test
    fun `un repo publico se baja directo, sin clave`() = runTest {
        assertTrue(repository(token = "").load(3).toList().last() is VideoState.Ready)
        assertEquals(listOf("/raw/alguien/videos/main/dia_03.mp4" to null), requests)
    }

    @Test
    fun `un dia sin video avisa que todavia no esta y no deja nada guardado`() = runTest {
        assertEquals(VideoState.NotYet, repository().load(9).toList().last())
        assertTrue(folder.listFiles().isNullOrEmpty())
    }

    @Test
    fun `sin repo configurado no intenta bajar nada`() = runTest {
        assertEquals(listOf(VideoState.NotConfigured), repository(repo = "").load(3).toList())
        assertTrue(requests.isEmpty())
    }

    @Test
    fun `sin conexion avisa`() = runTest {
        server.close()
        assertEquals(VideoState.Offline, repository().load(3).toList().last())
    }

    @Test
    fun `borrar las descargas obliga a bajarlo de nuevo`() = runTest {
        repository().load(3).toList()
        repository().clearDownloads()
        repository().load(3).toList()
        assertEquals(2, requests.size)
    }

    @Test
    fun `recargar lo vuelve a pedir sin cache aunque ya este guardado`() = runTest {
        repository(token = "").load(3).toList()
        val states = repository(token = "").load(3, refresh = true).toList()
        assertTrue(states.last() is VideoState.Ready)
        assertEquals(2, requests.size)
        assertTrue(requests.last().first.startsWith("/raw/alguien/videos/main/dia_03.mp4?v="))
        assertEquals(listOf("dia_03.mp4"), folder.list()?.toList())
    }

    @Test
    fun `si recargar falla queda el video que ya estaba`() = runTest {
        val ready = repository().load(3).toList().last() as VideoState.Ready
        server.close()
        assertEquals(VideoState.Offline, repository().load(3, refresh = true).toList().last())
        assertArrayEquals(video, File(ready.path).readBytes())
    }
}
