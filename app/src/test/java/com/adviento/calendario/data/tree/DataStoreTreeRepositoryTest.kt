package com.adviento.calendario.data.tree

import com.adviento.calendario.data.progress.treeDataStore
import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.model.TreeItem
import com.adviento.calendario.model.TreePoint
import com.adviento.calendario.model.TreeState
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

class DataStoreTreeRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private suspend fun <T> withRepository(block: suspend (DataStoreTreeRepository) -> T): T {
        val job = Job()
        try {
            val store = treeDataStore(File(folder.root, "tree.json"), CoroutineScope(Dispatchers.IO + job))
            return block(DataStoreTreeRepository(store))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `recuerda bolitas, trazos y botones`() = runTest {
        val points = listOf(TreePoint(0.1f, 0.2f), TreePoint(0.3f, 0.4f))
        val expected = TreeState(
            items = listOf(
                TreeItem.Ornament(1, "navidad_1", 0.5f, 0.5f),
                TreeItem.Garland(2, 8, GarlandWidth.Medium, points),
                TreeItem.Lights(3, 9, points),
            ),
            lightsOn = false,
            nightMode = true,
            seenKits = setOf(8),
            nextId = 4,
        )
        withRepository { it.update { expected } }
        assertEquals(expected, withRepository { it.state.first() })
    }
}
