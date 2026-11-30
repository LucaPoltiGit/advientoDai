package com.adviento.calendario.data.progress

import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.model.VoucherKind
import java.io.File
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreProgressRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val full = DayProgress(
        openedAt = Instant.parse("2026-12-03T10:00:00Z"),
        codeValidatedAt = Instant.parse("2026-12-03T11:00:00.123Z"),
        vouchers = listOf(VoucherKind.Mate, VoucherKind.Mate, VoucherKind.Food),
        note = "Qué lindo, ñandú",
        photoUri = "content://foto/1",
    )

    private suspend fun <T> withRepository(file: File, block: suspend (DataStoreProgressRepository) -> T): T {
        val job = Job()
        try {
            return block(DataStoreProgressRepository(progressDataStore(file, CoroutineScope(Dispatchers.IO + job))))
        } finally {
            job.cancelAndJoin()
        }
    }

    private fun file(name: String) = File(folder.root, name)

    @Test
    fun `empieza vacio`() = runTest {
        assertEquals(AdventProgress(), withRepository(file("a.json")) { it.progress.first() })
    }

    @Test
    fun `conserva todos los campos al reiniciar`() = runTest {
        val file = file("a.json")
        withRepository(file) { it.update { p -> p.with(3, full).redeem(VoucherKind.Mate) } }
        val saved = withRepository(file) { it.progress.first() }
        assertEquals(full, saved.day(3))
        assertEquals(mapOf(VoucherKind.Mate to 1), saved.redeemedVouchers)
    }

    @Test
    fun `reset borra el progreso tambien al reiniciar`() = runTest {
        val file = file("a.json")
        withRepository(file) {
            it.update { p -> p.with(3, full) }
            it.reset()
        }
        assertEquals(AdventProgress(), withRepository(file) { it.progress.first() })
    }

    @Test
    fun `resetear el tester no toca el progreso real`() = runTest {
        withRepository(file("real.json")) { real ->
            withRepository(file("tester.json")) { tester ->
                real.update { it.with(1, full) }
                tester.update { it.with(1, full) }
                tester.reset()
                assertEquals(full, real.progress.first().day(1))
                assertEquals(DayProgress(), tester.progress.first().day(1))
            }
        }
    }

    @Test
    fun `un archivo daniado se resguarda y arranca vacio`() = runTest {
        val file = file("a.json").apply { writeText("{ roto") }
        withRepository(file) {
            assertEquals(AdventProgress(), it.progress.first())
            it.update { p -> p.with(1, full) }
        }
        val backups = folder.root.listFiles().orEmpty().filter { it.name.startsWith("a.json.corrupt-") }
        assertEquals(1, backups.size)
        assertEquals("{ roto", backups.single().readText())
    }

    @Test
    fun `ignora campos desconocidos de otra version`() = runTest {
        val file = file("a.json").apply { writeText("""{"days":{"1":{"note":"hola","nuevo":1}},"v":9}""") }
        assertEquals("hola", withRepository(file) { it.progress.first() }.day(1).note)
        assertTrue(folder.root.listFiles().orEmpty().none { "corrupt" in it.name })
    }
}
