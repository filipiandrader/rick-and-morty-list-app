package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.CharacterFilter
import com.far.rickandmortyexplorer.domain.model.CharacterPage
import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.repository.CharacterRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCharactersUseCaseImplTest {

    private val repository = mockk<CharacterRepository>()
    private val useCase = GetCharactersUseCaseImpl(repository)

    @Test
    fun `GIVEN a name with extra spaces WHEN searching THEN the name is normalized`() = runTest {
        // GIVEN
        val page = CharacterPage(emptyList(), nextPage = null)
        coEvery { repository.getCharacters(any(), any()) } returns Outcome.Success(page)

        // WHEN
        useCase(1, CharacterFilter("  rick    sanchez ", CharacterStatus.ALIVE))

        // THEN
        coVerify {
            repository.getCharacters(1, CharacterFilter("rick sanchez", CharacterStatus.ALIVE))
        }
    }

    @Test
    fun `GIVEN repeated characters WHEN searching THEN each id appears once`() = runTest {
        // GIVEN
        val characters = listOf(character(1), character(2), character(1))
        coEvery { repository.getCharacters(any(), any()) } returns
            Outcome.Success(CharacterPage(characters, nextPage = 2))

        // WHEN
        val result = useCase(1, CharacterFilter())

        // THEN
        val expected = CharacterPage(listOf(character(1), character(2)), nextPage = 2)
        assertEquals(Outcome.Success(expected), result)
    }

    @Test
    fun `GIVEN a repository failure WHEN searching THEN returns the failure`() = runTest {
        // GIVEN
        coEvery { repository.getCharacters(any(), any()) } returns
            Outcome.Failure(AppError.NO_CONNECTION)

        // WHEN
        val result = useCase(1, CharacterFilter())

        // THEN
        assertEquals(Outcome.Failure(AppError.NO_CONNECTION), result)
    }
}
