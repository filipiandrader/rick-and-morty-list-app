package com.far.rickandmortyexplorer.data.repository

import android.content.SharedPreferences
import com.far.rickandmortyexplorer.domain.model.ThemeMode
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePreferenceRepositoryImplTest {

    private val preferences = mockk<SharedPreferences>()
    private val repository = ThemePreferenceRepositoryImpl(preferences)

    @Test
    fun `GIVEN nothing saved WHEN reading THEN returns SYSTEM`() {
        // GIVEN
        every { preferences.getString("theme_mode", null) } returns null

        // WHEN
        val result = repository.getThemeMode()

        // THEN
        assertEquals(ThemeMode.SYSTEM, result)
    }

    @Test
    fun `GIVEN a saved value WHEN reading THEN returns it`() {
        // GIVEN
        every { preferences.getString("theme_mode", null) } returns "DARK"

        // WHEN
        val result = repository.getThemeMode()

        // THEN
        assertEquals(ThemeMode.DARK, result)
    }

    @Test
    fun `GIVEN an invalid value WHEN reading THEN returns SYSTEM`() {
        // GIVEN
        every { preferences.getString("theme_mode", null) } returns "INVALID"

        // WHEN
        val result = repository.getThemeMode()

        // THEN
        assertEquals(ThemeMode.SYSTEM, result)
    }

    @Test
    fun `GIVEN a choice WHEN saving THEN its name is persisted`() {
        // GIVEN
        val editor = mockk<SharedPreferences.Editor>(relaxed = true)
        every { preferences.edit() } returns editor

        // WHEN
        repository.saveThemeMode(ThemeMode.DARK)

        // THEN
        verifyOrder {
            editor.putString("theme_mode", "DARK")
            editor.apply()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `GIVEN an observer WHEN the preference changes THEN emits the new mode and unregisters`() =
        runTest {
            // GIVEN
            val listener = slot<SharedPreferences.OnSharedPreferenceChangeListener>()
            justRun { preferences.registerOnSharedPreferenceChangeListener(capture(listener)) }
            justRun { preferences.unregisterOnSharedPreferenceChangeListener(any()) }
            every { preferences.getString("theme_mode", null) } returns null
            val emitted = mutableListOf<ThemeMode>()
            val job = launch(UnconfinedTestDispatcher(testScheduler)) {
                repository.observeThemeMode().toList(emitted)
            }

            // WHEN
            every { preferences.getString("theme_mode", null) } returns "DARK"
            listener.captured.onSharedPreferenceChanged(preferences, "theme_mode")
            listener.captured.onSharedPreferenceChanged(preferences, "theme_mode")
            job.cancel()
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(listOf(ThemeMode.SYSTEM, ThemeMode.DARK), emitted)
            verify(exactly = 1) {
                preferences.unregisterOnSharedPreferenceChangeListener(listener.captured)
            }
        }
}
