package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.repository.FavoriteRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveFavoritesUseCaseImplTest {

    private val repository = mockk<FavoriteRepository>()
    private val useCase = ObserveFavoritesUseCaseImpl(repository)

    @Test
    fun `GIVEN favorites WHEN observing THEN they are emitted`() = runTest {
        // GIVEN
        every { repository.observeFavorites() } returns flowOf(listOf(character()))

        // WHEN
        val result = useCase().toList()

        // THEN
        assertEquals(listOf(listOf(character())), result)
    }
}
