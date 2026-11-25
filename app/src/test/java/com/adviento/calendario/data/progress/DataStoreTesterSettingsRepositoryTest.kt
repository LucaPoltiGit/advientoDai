package com.adviento.calendario.data.progress

import com.adviento.calendario.model.TesterSettings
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

class DataStoreTesterSettingsRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `conserva el dia simulado y los forzados al reiniciar`() = runTest {
        val file = File(folder.root, "settings.json")
        val expected = TesterSettings(simulatedDay = 7, forcedDays = setOf(20, 24))
        val first = Job()
        DataStoreTesterSettingsRepository(testerSettingsDataStore(file, CoroutineScope(Dispatchers.IO + first)))
            .update { expected }
        first.cancelAndJoin()
        val second = Job()
        val reopened =
            DataStoreTesterSettingsRepository(testerSettingsDataStore(file, CoroutineScope(Dispatchers.IO + second)))
        assertEquals(expected, reopened.settings.first())
        second.cancelAndJoin()
    }
}
