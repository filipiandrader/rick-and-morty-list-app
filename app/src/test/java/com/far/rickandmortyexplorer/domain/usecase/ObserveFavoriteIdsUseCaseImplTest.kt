package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.repository.FavoriteRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveFavoriteIdsUseCaseImplTest {

    private val repository = mockk<FavoriteRepository>()
    private val useCase = ObserveFavoriteIdsUseCaseImpl(repository)

    @Test
    fun `GIVEN repeated emissions WHEN observing ids THEN only changes are emitted`() = runTest {
        // GIVEN
        every { repository.observeFavoriteIds() } returns
            flowOf(setOf(1), setOf(1), setOf(1, 2))

        // WHEN
        val result = useCase().toList()

        // THEN
        assertEquals(listOf(setOf(1), setOf(1, 2)), result)
    }
}
