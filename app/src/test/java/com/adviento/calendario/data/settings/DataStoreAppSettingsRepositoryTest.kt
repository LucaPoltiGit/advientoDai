package com.adviento.calendario.data.settings

import com.adviento.calendario.data.progress.appSettingsDataStore
import com.adviento.calendario.model.AppSettings
import com.adviento.calendario.model.AppTheme
import java.io.File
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

class DataStoreAppSettingsRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private suspend fun <T> withRepository(block: suspend (DataStoreAppSettingsRepository) -> T): T {
        val job = Job()
        try {
            val store = appSettingsDataStore(File(folder.root, "app.json"), CoroutineScope(Dispatchers.IO + job))
            return block(DataStoreAppSettingsRepository(store))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `el sonido arranca prendido`() = runTest {
        assertTrue(withRepository { it.settings.first() }.soundEnabled)
    }

    @Test
    fun `recuerda el silencio al reiniciar`() = runTest {
        withRepository { it.update { s -> s.copy(soundEnabled = false) } }
        assertEquals(AppSettings(soundEnabled = false), withRepository { it.settings.first() })
    }

    @Test
    fun `recuerda los colores elegidos y los ajustes viejos no tienen ninguno`() = runTest {
        File(folder.root, "app.json").writeText("""{"soundEnabled":false}""")
        assertEquals(null, withRepository { it.settings.first() }.theme)
        withRepository { it.update { s -> s.copy(theme = AppTheme.Colorful) } }
        assertEquals(AppSettings(soundEnabled = false, theme = AppTheme.Colorful), withRepository { it.settings.first() })
    }
}
