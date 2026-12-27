package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.domain.repository.LayoutPreferenceRepository
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterLayoutUseCasesTest {

    private val repository = mockk<LayoutPreferenceRepository>()

    @Test
    fun `GIVEN a saved layout WHEN getting it THEN it is returned`() {
        // GIVEN
        every { repository.getLayout() } returns CharacterLayout.LIST

        // WHEN
        val result = GetCharacterLayoutUseCaseImpl(repository)()

        // THEN
        assertEquals(CharacterLayout.LIST, result)
    }

    @Test
    fun `GIVEN a layout WHEN saving it THEN the repository receives it`() {
        // GIVEN
        justRun { repository.saveLayout(any()) }

        // WHEN
        SaveCharacterLayoutUseCaseImpl(repository)(CharacterLayout.LIST)

        // THEN
        verify(exactly = 1) { repository.saveLayout(CharacterLayout.LIST) }
    }
}
