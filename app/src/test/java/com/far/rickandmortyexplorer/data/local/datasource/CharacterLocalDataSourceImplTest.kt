package com.far.rickandmortyexplorer.data.local.datasource

import com.far.rickandmortyexplorer.data.characterEntity
import com.far.rickandmortyexplorer.data.local.database.CharacterDao
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterLocalDataSourceImplTest {

    private val dao = mockk<CharacterDao>()
    private val dataSource = CharacterLocalDataSourceImpl(dao)

    @Test
    fun `GIVEN characters WHEN saving THEN they are upserted`() = runTest {
        // GIVEN
        val characters = listOf(characterEntity())
        coJustRun { dao.upsertAll(characters) }

        // WHEN
        dataSource.saveCharacters(characters)

        // THEN
        coVerify(exactly = 1) { dao.upsertAll(characters) }
    }

    @Test
    fun `GIVEN a filter WHEN searching THEN the dao result is returned`() = runTest {
        // GIVEN
        val characters = listOf(characterEntity())
        coEvery { dao.search("rick", "ALIVE") } returns characters

        // WHEN
        val result = dataSource.searchCharacters("rick", "ALIVE")

        // THEN
        assertEquals(characters, result)
    }

    @Test
    fun `GIVEN a saved character WHEN getting it by id THEN it is returned`() = runTest {
        // GIVEN
        coEvery { dao.findById(1) } returns characterEntity()

        // WHEN
        val result = dataSource.getCharacter(1)

        // THEN
        assertEquals(characterEntity(), result)
    }
}
