package com.adviento.calendario.domain.eastereggs

import com.adviento.calendario.FakeEasterEggRepository
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.model.EasterEggState
import kotlin.random.Random
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EasterEggSessionTest {
    private val repository = FakeEasterEggRepository()

    @Test
    fun `cada apertura sortea uno distinto y lo recuerda`() = runTest(UnconfinedTestDispatcher()) {
        repository.state.value = EasterEggState(lastShown = EasterEggId.Wire)
        val session = EasterEggSession(backgroundScope, repository, Random(1))
        assertNull(session.current.value)
        session.startNewSession()
        val drawn = session.current.value
        assertNotEquals(EasterEggId.Wire, drawn)
        assertEquals(drawn, repository.state.value.lastShown)
    }

    @Test
    fun `el tester puede forzar cualquiera`() = runTest(UnconfinedTestDispatcher()) {
        val session = EasterEggSession(backgroundScope, repository, Random(1))
        session.force(EasterEggId.Roma)
        assertEquals(EasterEggId.Roma, session.current.value)
    }

    @Test
    fun `marcar encontrado no duplica y se puede reiniciar`() = runTest {
        val markFound = MarkEasterEggFoundUseCase(repository)
        markFound(EasterEggId.Pigeon)
        markFound(EasterEggId.Pigeon)
        assertEquals(setOf(EasterEggId.Pigeon), repository.state.value.found)
        ResetEasterEggsUseCase(repository)()
        assertEquals(emptySet<EasterEggId>(), repository.state.value.found)
    }
}
