package com.far.rickandmortyexplorer.data.remote.datasource

import com.far.rickandmortyexplorer.data.characterDto
import com.far.rickandmortyexplorer.data.httpException
import com.far.rickandmortyexplorer.data.remote.api.RickAndMortyApi
import com.far.rickandmortyexplorer.data.remote.dto.CharacterPageDto
import com.far.rickandmortyexplorer.data.remote.dto.PageInfoDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException

class CharacterRemoteDataSourceImplTest {

    private val api = mockk<RickAndMortyApi>()
    private val dataSource = CharacterRemoteDataSourceImpl(api)

    @Test
    fun `GIVEN a page from the api WHEN getting characters THEN it is returned`() = runTest {
        // GIVEN
        val page = CharacterPageDto(PageInfoDto("next"), listOf(characterDto()))
        coEvery { api.getCharacters(1, "rick", "alive") } returns page

        // WHEN
        val result = dataSource.getCharacters(1, "rick", "alive")

        // THEN
        assertEquals(page, result)
    }

    @Test
    fun `GIVEN a 404 response WHEN getting characters THEN returns an empty last page`() = runTest {
        // GIVEN
        coEvery { api.getCharacters(any(), any(), any()) } throws httpException(404)

        // WHEN
        val result = dataSource.getCharacters(1, "nobody", null)

        // THEN
        assertTrue(result.results.orEmpty().isEmpty())
        assertNull(result.info?.next)
    }

    @Test
    fun `GIVEN a server error WHEN getting characters THEN the exception is thrown`() {
        // GIVEN
        coEvery { api.getCharacters(any(), any(), any()) } throws httpException(500)

        // WHEN
        val exception = assertThrows(HttpException::class.java) {
            runBlocking { dataSource.getCharacters(1, null, null) }
        }

        // THEN
        assertEquals(500, exception.code())
    }

    @Test
    fun `GIVEN a character in the api WHEN getting it by id THEN it is returned`() = runTest {
        // GIVEN
        coEvery { api.getCharacter(1) } returns characterDto()

        // WHEN
        val result = dataSource.getCharacter(1)

        // THEN
        assertEquals(characterDto(), result)
    }
}
