package com.far.rickandmortyexplorer.data.repository

import com.far.rickandmortyexplorer.data.character
import com.far.rickandmortyexplorer.data.characterDto
import com.far.rickandmortyexplorer.data.characterEntity
import com.far.rickandmortyexplorer.data.httpException
import com.far.rickandmortyexplorer.data.local.datasource.CharacterLocalDataSource
import com.far.rickandmortyexplorer.data.remote.datasource.CharacterRemoteDataSource
import com.far.rickandmortyexplorer.data.remote.dto.CharacterPageDto
import com.far.rickandmortyexplorer.data.remote.dto.PageInfoDto
import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.CharacterFilter
import com.far.rickandmortyexplorer.domain.model.CharacterPage
import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import com.far.rickandmortyexplorer.domain.model.Outcome
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CharacterRepositoryImplTest {

    private val remote = mockk<CharacterRemoteDataSource>()
    private val local = mockk<CharacterLocalDataSource>()
    private val repository = CharacterRepositoryImpl(remote, local)

    @Before
    fun setUp() {
        coJustRun { local.saveCharacters(any()) }
    }

    @Test
    fun `GIVEN a page with a next one WHEN getting characters THEN they are saved and returned`() =
        runTest {
            // GIVEN
            givenRemotePage(next = "next")

            // WHEN
            val result = repository.getCharacters(1, CharacterFilter())

            // THEN
            assertEquals(Outcome.Success(CharacterPage(listOf(character()), nextPage = 2)), result)
            coVerify(exactly = 1) { local.saveCharacters(listOf(characterEntity())) }
        }

    @Test
    fun `GIVEN the last page WHEN getting characters THEN there is no next page`() = runTest {
        // GIVEN
        givenRemotePage(next = null)

        // WHEN
        val result = repository.getCharacters(3, CharacterFilter())

        // THEN
        assertEquals(Outcome.Success(CharacterPage(listOf(character()), nextPage = null)), result)
    }

    @Test
    fun `GIVEN a filter WHEN getting characters THEN it is sent in the api format`() = runTest {
        // GIVEN
        givenRemotePage(next = null)

        // WHEN
        repository.getCharacters(1, CharacterFilter("rick", CharacterStatus.DEAD))

        // THEN
        coVerify { remote.getCharacters(page = 1, name = "rick", status = "dead") }
    }

    @Test
    fun `GIVEN a response without results WHEN getting characters THEN the page is empty`() =
        runTest {
            // GIVEN
            coEvery { remote.getCharacters(any(), any(), any()) } returns CharacterPageDto()

            // WHEN
            val result = repository.getCharacters(1, CharacterFilter())

            // THEN
            assertEquals(Outcome.Success(CharacterPage(emptyList(), nextPage = null)), result)
        }

    @Test
    fun `GIVEN no connection and a cache WHEN getting the first page THEN returns the cache`() =
        runTest {
            // GIVEN
            coEvery { remote.getCharacters(any(), any(), any()) } throws IOException()
            coEvery { local.searchCharacters("rick", "ALIVE") } returns listOf(characterEntity())

            // WHEN
            val result =
                repository.getCharacters(1, CharacterFilter("rick", CharacterStatus.ALIVE))

            // THEN
            val expected = CharacterPage(listOf(character()), nextPage = null, isFromCache = true)
            assertEquals(Outcome.Success(expected), result)
        }

    @Test
    fun `GIVEN no connection and no cache WHEN getting the first page THEN returns the failure`() =
        runTest {
            // GIVEN
            coEvery { remote.getCharacters(any(), any(), any()) } throws IOException()
            coEvery { local.searchCharacters(any(), any()) } returns emptyList()

            // WHEN
            val result = repository.getCharacters(1, CharacterFilter())

            // THEN
            assertEquals(Outcome.Failure(AppError.NO_CONNECTION), result)
        }

    @Test
    fun `GIVEN no connection and a broken cache WHEN getting characters THEN keeps the failure`() =
        runTest {
            // GIVEN
            coEvery { remote.getCharacters(any(), any(), any()) } throws IOException()
            coEvery { local.searchCharacters(any(), any()) } throws IllegalStateException()

            // WHEN
            val result = repository.getCharacters(1, CharacterFilter())

            // THEN
            assertEquals(Outcome.Failure(AppError.NO_CONNECTION), result)
        }

    @Test
    fun `GIVEN no connection WHEN getting a later page THEN the cache is not read`() = runTest {
        // GIVEN
        coEvery { remote.getCharacters(any(), any(), any()) } throws IOException()

        // WHEN
        val result = repository.getCharacters(2, CharacterFilter())

        // THEN
        assertEquals(Outcome.Failure(AppError.NO_CONNECTION), result)
        coVerify(exactly = 0) { local.searchCharacters(any(), any()) }
    }

    @Test
    fun `GIVEN a server error WHEN getting characters THEN the cache is not read`() = runTest {
        // GIVEN
        coEvery { remote.getCharacters(any(), any(), any()) } throws httpException(500)

        // WHEN
        val result = repository.getCharacters(1, CharacterFilter())

        // THEN
        assertEquals(Outcome.Failure(AppError.SERVER), result)
        coVerify(exactly = 0) { local.searchCharacters(any(), any()) }
    }

    @Test
    fun `GIVEN a remote character WHEN getting it THEN it is saved and returned`() = runTest {
        // GIVEN
        coEvery { remote.getCharacter(1) } returns characterDto()

        // WHEN
        val result = repository.getCharacter(1)

        // THEN
        assertEquals(Outcome.Success(character()), result)
        coVerify(exactly = 1) { local.saveCharacters(listOf(characterEntity())) }
    }

    @Test
    fun `GIVEN no connection and a cached character WHEN getting it THEN returns the cache`() =
        runTest {
            // GIVEN
            coEvery { remote.getCharacter(1) } throws IOException()
            coEvery { local.getCharacter(1) } returns characterEntity()

            // WHEN
            val result = repository.getCharacter(1)

            // THEN
            assertEquals(Outcome.Success(character()), result)
        }

    @Test
    fun `GIVEN no connection and no cached character WHEN getting it THEN returns the failure`() =
        runTest {
            // GIVEN
            coEvery { remote.getCharacter(1) } throws IOException()
            coEvery { local.getCharacter(1) } returns null

            // WHEN
            val result = repository.getCharacter(1)

            // THEN
            assertEquals(Outcome.Failure(AppError.NO_CONNECTION), result)
        }

    private fun givenRemotePage(next: String?) {
        coEvery { remote.getCharacters(any(), any(), any()) } returns
            CharacterPageDto(PageInfoDto(next), listOf(characterDto()))
    }
}
