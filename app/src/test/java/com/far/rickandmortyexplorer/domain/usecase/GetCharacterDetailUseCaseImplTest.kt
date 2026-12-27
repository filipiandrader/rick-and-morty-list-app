package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.repository.CharacterRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCharacterDetailUseCaseImplTest {

    private val repository = mockk<CharacterRepository>()
    private val useCase = GetCharacterDetailUseCaseImpl(repository)

    @Test
    fun `GIVEN a valid id WHEN getting the detail THEN returns the repository result`() = runTest {
        // GIVEN
        coEvery { repository.getCharacter(1) } returns Outcome.Success(character())

        // WHEN
        val result = useCase(1)

        // THEN
        assertEquals(Outcome.Success(character()), result)
    }

    @Test
    fun `GIVEN an invalid id WHEN getting the detail THEN returns not found without searching`() =
        runTest {
            // GIVEN
            val invalidId = 0

            // WHEN
            val result = useCase(invalidId)

            // THEN
            assertEquals(Outcome.Failure(AppError.NOT_FOUND), result)
            coVerify(exactly = 0) { repository.getCharacter(any()) }
        }
}
