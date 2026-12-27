package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.ThemeMode
import com.far.rickandmortyexplorer.domain.repository.ThemePreferenceRepository
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeUseCasesTest {

    private val repository = mockk<ThemePreferenceRepository>()

    @Test
    fun `GIVEN a saved theme WHEN getting it THEN it is returned`() {
        // GIVEN
        every { repository.getThemeMode() } returns ThemeMode.DARK

        // WHEN
        val result = GetThemeModeUseCaseImpl(repository)()

        // THEN
        assertEquals(ThemeMode.DARK, result)
    }

    @Test
    fun `GIVEN theme changes WHEN observing THEN they are emitted`() = runTest {
        // GIVEN
        every { repository.observeThemeMode() } returns flowOf(ThemeMode.SYSTEM, ThemeMode.LIGHT)

        // WHEN
        val result = ObserveThemeModeUseCaseImpl(repository)().toList()

        // THEN
        assertEquals(listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT), result)
    }

    @Test
    fun `GIVEN a theme WHEN saving it THEN the repository receives it`() {
        // GIVEN
        justRun { repository.saveThemeMode(any()) }

        // WHEN
        SaveThemeModeUseCaseImpl(repository)(ThemeMode.DARK)

        // THEN
        verify(exactly = 1) { repository.saveThemeMode(ThemeMode.DARK) }
    }
}
