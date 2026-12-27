package com.far.rickandmortyexplorer.presentation.theme.viewmodel

import com.far.rickandmortyexplorer.domain.model.ThemeMode
import com.far.rickandmortyexplorer.domain.usecase.GetThemeModeUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveThemeModeUseCase
import com.far.rickandmortyexplorer.domain.usecase.SaveThemeModeUseCase
import com.far.rickandmortyexplorer.presentation.MainDispatcherRule
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ThemeViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val getTheme = mockk<GetThemeModeUseCase>()
    private val observeTheme = mockk<ObserveThemeModeUseCase>()
    private val saveTheme = mockk<SaveThemeModeUseCase>()
    private val themes = MutableStateFlow(ThemeMode.LIGHT)

    @Before
    fun setUp() {
        every { getTheme() } returns ThemeMode.LIGHT
        every { observeTheme() } returns themes
        justRun { saveTheme(any()) }
    }

    @Test
    fun `GIVEN a saved theme WHEN creating THEN the state starts with it`() {
        // GIVEN
        every { getTheme() } returns ThemeMode.DARK

        // WHEN
        val viewModel = viewModel()

        // THEN
        assertEquals(ThemeMode.DARK, viewModel.state.value.themeMode)
    }

    @Test
    fun `GIVEN an observed theme WHEN it changes THEN the state follows with one observer`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()
            viewModel.onIntent(ThemeViewIntent.ObserveTheme)
            viewModel.onIntent(ThemeViewIntent.ObserveTheme)

            // WHEN
            themes.value = ThemeMode.DARK
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(ThemeMode.DARK, viewModel.state.value.themeMode)
            verify(exactly = 1) { observeTheme() }
        }

    @Test
    fun `GIVEN the picker closed WHEN opening and dismissing THEN nothing is saved`() {
        // GIVEN
        val viewModel = viewModel()

        // WHEN
        viewModel.onIntent(ThemeViewIntent.OpenPicker)
        assertTrue(viewModel.state.value.isPickerOpen)
        viewModel.onIntent(ThemeViewIntent.DismissPicker)

        // THEN
        assertFalse(viewModel.state.value.isPickerOpen)
        verify(exactly = 0) { saveTheme(any()) }
    }

    @Test
    fun `GIVEN the picker open WHEN confirming THEN the theme is saved and applied`() {
        // GIVEN
        val viewModel = viewModel()
        viewModel.onIntent(ThemeViewIntent.OpenPicker)

        // WHEN
        viewModel.onIntent(ThemeViewIntent.ConfirmTheme(ThemeMode.DARK))

        // THEN
        assertEquals(ThemeViewState(ThemeMode.DARK, isPickerOpen = false), viewModel.state.value)
        verify(exactly = 1) { saveTheme(ThemeMode.DARK) }
    }

    private fun viewModel() = ThemeViewModel(getTheme, observeTheme, saveTheme)
}
