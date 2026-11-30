package com.adviento.calendario.data.content

import com.adviento.calendario.domain.repository.ContentResult
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonContentRepositoryTest {
    private val realJson = File("src/main/assets/calendario.json").readText()

    private fun repository(read: () -> String) = JsonContentRepository(read, Dispatchers.Unconfined)

    private fun assertInvalid(result: ContentResult, expectedReason: String) {
        assertTrue("$result", result is ContentResult.Invalid)
        assertTrue("$result", (result as ContentResult.Invalid).reason.contains(expectedReason))
    }

    @Test
    fun `el calendario incluido es valido y no repite dibujos`() = runTest {
        val result = repository { realJson }.load()
        assertTrue("$result", result is ContentResult.Ready)
        val days = (result as ContentResult.Ready).calendar.days
        assertEquals(24, days.size)
        val assets = days.map { it.drawing.asset }
        assertEquals(assets.size, assets.toSet().size)
    }

    @Test
    fun `un json mal formado da un error`() = runTest {
        assertTrue(repository { "{ roto" }.load() is ContentResult.Invalid)
    }

    @Test
    fun `un calendario incompleto explica el problema`() = runTest {
        assertInvalid(repository { """{"days": []}""" }.load(), "días 1 a 24")
    }

    @Test
    fun `un codigo vacio indica el dia`() = runTest {
        assertInvalid(repository { realJson.replace("\"HORNERO\"", "\" \"") }.load(), "día 1 ")
    }

    @Test
    fun `una palabra de ahorcado con tilde indica el problema`() = runTest {
        assertInvalid(repository { realJson.replace("\"LIBROS\"", "\"LIBRÓS\"") }.load(), "LIBRÓS")
    }

    @Test
    fun `un archivo ilegible da un error`() = runTest {
        assertInvalid(repository { throw IOException("no está") }.load(), "no está")
    }
}
