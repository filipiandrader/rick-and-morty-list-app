package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.repository.FavoriteRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ToggleFavoriteUseCaseImplTest {

    private val repository = mockk<FavoriteRepository>()
    private val useCase = ToggleFavoriteUseCaseImpl(repository)

    @Test
    fun `GIVEN a character that is not favorite WHEN toggling THEN it is added`() = runTest {
        // GIVEN
        coEvery { repository.isFavorite(1) } returns Outcome.Success(false)
        coEvery { repository.addFavorite(1) } returns Outcome.Success(Unit)

        // WHEN
        val result = useCase(1)

        // THEN
        assertEquals(Outcome.Success(Unit), result)
        coVerify(exactly = 1) { repository.addFavorite(1) }
        coVerify(exactly = 0) { repository.removeFavorite(any()) }
    }

    @Test
    fun `GIVEN a favorite character WHEN toggling THEN it is removed`() = runTest {
        // GIVEN
        coEvery { repository.isFavorite(1) } returns Outcome.Success(true)
        coEvery { repository.removeFavorite(1) } returns Outcome.Success(Unit)

        // WHEN
        val result = useCase(1)

        // THEN
        assertEquals(Outcome.Success(Unit), result)
        coVerify(exactly = 1) { repository.removeFavorite(1) }
        coVerify(exactly = 0) { repository.addFavorite(any()) }
    }

    @Test
    fun `GIVEN a failure reading the favorite WHEN toggling THEN nothing changes`() = runTest {
        // GIVEN
        coEvery { repository.isFavorite(1) } returns Outcome.Failure(AppError.UNKNOWN)

        // WHEN
        val result = useCase(1)

        // THEN
        assertEquals(Outcome.Failure(AppError.UNKNOWN), result)
        coVerify(exactly = 0) { repository.addFavorite(any()) }
        coVerify(exactly = 0) { repository.removeFavorite(any()) }
    }

    @Test
    fun `GIVEN two quick taps WHEN toggling THEN they run one after the other`() = runTest {
        // GIVEN
        var favorite = false
        coEvery { repository.isFavorite(1) } coAnswers {
            val current = favorite
            delay(10)
            Outcome.Success(current)
        }
        coEvery { repository.addFavorite(1) } coAnswers {
            favorite = true
            Outcome.Success(Unit)
        }
        coEvery { repository.removeFavorite(1) } coAnswers {
            favorite = false
            Outcome.Success(Unit)
        }

        // WHEN
        launch { useCase(1) }
        launch { useCase(1) }
        testScheduler.advanceUntilIdle()

        // THEN
        coVerifyOrder {
            repository.addFavorite(1)
            repository.removeFavorite(1)
        }
    }
}
