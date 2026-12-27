package com.far.rickandmortyexplorer.data.repository

import android.content.SharedPreferences
import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class LayoutPreferenceRepositoryImplTest {

    private val preferences = mockk<SharedPreferences>()
    private val repository = LayoutPreferenceRepositoryImpl(preferences)

    @Test
    fun `GIVEN nothing saved WHEN reading THEN returns GRID`() {
        // GIVEN
        every { preferences.getString("character_layout", null) } returns null

        // WHEN
        val result = repository.getLayout()

        // THEN
        assertEquals(CharacterLayout.GRID, result)
    }

    @Test
    fun `GIVEN a saved value WHEN reading THEN returns it`() {
        // GIVEN
        every { preferences.getString("character_layout", null) } returns "LIST"

        // WHEN
        val result = repository.getLayout()

        // THEN
        assertEquals(CharacterLayout.LIST, result)
    }

    @Test
    fun `GIVEN an invalid value WHEN reading THEN returns GRID`() {
        // GIVEN
        every { preferences.getString("character_layout", null) } returns "INVALID"

        // WHEN
        val result = repository.getLayout()

        // THEN
        assertEquals(CharacterLayout.GRID, result)
    }

    @Test
    fun `GIVEN a choice WHEN saving THEN its name is persisted`() {
        // GIVEN
        val editor = mockk<SharedPreferences.Editor>(relaxed = true)
        every { preferences.edit() } returns editor

        // WHEN
        repository.saveLayout(CharacterLayout.LIST)

        // THEN
        verifyOrder {
            editor.putString("character_layout", "LIST")
            editor.apply()
        }
    }
}
