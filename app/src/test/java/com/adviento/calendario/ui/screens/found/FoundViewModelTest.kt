package com.adviento.calendario.ui.screens.found

import com.adviento.calendario.FakeEasterEggRepository
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.model.EasterEggState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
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

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `lista todos los easter eggs y marca los encontrados`() = runTest(dispatcher) {
        val repository = FakeEasterEggRepository().apply {
            state.value = EasterEggState(found = setOf(EasterEggId.Roma, EasterEggId.Wire))
        }
        val viewModel = FoundViewModel(repository)
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        val state = viewModel.uiState.value as FoundUiState.Ready
        assertEquals(EasterEggId.entries, state.items.map { it.id })
        assertEquals(2, state.foundCount)
        assertEquals(listOf(EasterEggId.Wire, EasterEggId.Roma), state.items.filter { it.found }.map { it.id })
    }
}
