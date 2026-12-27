package com.far.rickandmortyexplorer.data.repository

import com.far.rickandmortyexplorer.data.character
import com.far.rickandmortyexplorer.data.characterEntity
import com.far.rickandmortyexplorer.data.local.datasource.FavoriteLocalDataSource
import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Outcome
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteRepositoryImplTest {

    private val local = mockk<FavoriteLocalDataSource>()
    private val repository = FavoriteRepositoryImpl(local)

    @Test
    fun `GIVEN favorite entities WHEN observing favorites THEN emits characters`() = runTest {
        // GIVEN
        every { local.observeFavorites() } returns flowOf(listOf(characterEntity()))

        // WHEN
        val result = repository.observeFavorites().first()

        // THEN
        assertEquals(listOf(character()), result)
    }

    @Test
    fun `GIVEN repeated ids WHEN observing favorite ids THEN emits a set`() = runTest {
        // GIVEN
        every { local.observeFavoriteIds() } returns flowOf(listOf(1, 2, 1))

        // WHEN
        val result = repository.observeFavoriteIds().first()

        // THEN
        assertEquals(setOf(1, 2), result)
    }

    @Test
    fun `GIVEN a favorite WHEN checking it THEN returns success true`() = runTest {
        // GIVEN
        coEvery { local.isFavorite(1) } returns true

        // WHEN
        val result = repository.isFavorite(1)

        // THEN
        assertEquals(Outcome.Success(true), result)
    }

    @Test
    fun `GIVEN a working database WHEN adding a favorite THEN returns success`() = runTest {
        // GIVEN
        coJustRun { local.addFavorite(1) }

        // WHEN
        val result = repository.addFavorite(1)

        // THEN
        assertEquals(Outcome.Success(Unit), result)
    }

    @Test
    fun `GIVEN a working database WHEN removing a favorite THEN returns success`() = runTest {
        // GIVEN
        coJustRun { local.removeFavorite(1) }

        // WHEN
        val result = repository.removeFavorite(1)

        // THEN
        assertEquals(Outcome.Success(Unit), result)
    }

    @Test
    fun `GIVEN a database error WHEN adding a favorite THEN returns unknown failure`() = runTest {
        // GIVEN
        coEvery { local.addFavorite(1) } throws IllegalStateException()

        // WHEN
        val result = repository.addFavorite(1)

        // THEN
        assertEquals(Outcome.Failure(AppError.UNKNOWN), result)
    }
}
