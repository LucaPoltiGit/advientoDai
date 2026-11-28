package com.adviento.calendario.data.eastereggs

import com.adviento.calendario.data.progress.easterEggDataStore
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.model.EasterEggState
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreEasterEggRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private suspend fun <T> withRepository(block: suspend (DataStoreEasterEggRepository) -> T): T {
        val job = Job()
        try {
            val store = easterEggDataStore(File(folder.root, "eggs.json"), CoroutineScope(Dispatchers.IO + job))
            return block(DataStoreEasterEggRepository(store))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `recuerda los encontrados y el ultimo mostrado`() = runTest {
        val expected = EasterEggState(found = setOf(EasterEggId.Uiiai), lastShown = EasterEggId.Pigeon, uiiaiActivated = true)
        withRepository { it.update { expected } }
        assertEquals(expected, withRepository { it.state.first() })
    }
}
