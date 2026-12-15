package com.adviento.calendario.ui.screens.found

import com.adviento.calendario.FakeEasterEggRepository
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.model.EasterEggState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FoundViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val eggs = FakeEasterEggRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.ready(): FoundUiState.Ready {
        val viewModel = FoundViewModel(eggs)
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel.uiState.value as FoundUiState.Ready
    }

    @Test
    fun `lista todos los easter eggs y marca los encontrados`() = runTest(dispatcher) {
        eggs.state.value = EasterEggState(found = setOf(EasterEggId.Roma, EasterEggId.Wire))
        val state = ready()
        assertEquals(EasterEggId.entries, state.items.map { it.id })
        assertEquals(2, state.foundCount)
        assertEquals(listOf(EasterEggId.Wire, EasterEggId.Roma), state.items.filter { it.found }.map { it.id })
    }
}
