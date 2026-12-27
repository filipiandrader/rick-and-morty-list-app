package com.far.rickandmortyexplorer.data.local.datasource

import com.far.rickandmortyexplorer.data.characterEntity
import com.far.rickandmortyexplorer.data.local.database.FavoriteDao
import com.far.rickandmortyexplorer.data.local.entity.FavoriteEntity
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoriteLocalDataSourceImplTest {

    private val dao = mockk<FavoriteDao>()
    private val dataSource = FavoriteLocalDataSourceImpl(dao, currentTimeMillis = { NOW })

    @Test
    fun `GIVEN favorites in the dao WHEN observing THEN they are emitted`() = runTest {
        // GIVEN
        every { dao.observeFavorites() } returns flowOf(listOf(characterEntity()))

        // WHEN
        val result = dataSource.observeFavorites().first()

        // THEN
        assertEquals(listOf(characterEntity()), result)
    }

    @Test
    fun `GIVEN favorite ids in the dao WHEN observing THEN they are emitted`() = runTest {
        // GIVEN
        every { dao.observeFavoriteIds() } returns flowOf(listOf(1, 2))

        // WHEN
        val result = dataSource.observeFavoriteIds().first()

        // THEN
        assertEquals(listOf(1, 2), result)
    }

    @Test
    fun `GIVEN a favorite WHEN checking it THEN returns true`() = runTest {
        // GIVEN
        coEvery { dao.isFavorite(1) } returns true

        // WHEN
        val result = dataSource.isFavorite(1)

        // THEN
        assertTrue(result)
    }

    @Test
    fun `GIVEN a character id WHEN adding a favorite THEN it is inserted with the current time`() =
        runTest {
            // GIVEN
            coJustRun { dao.insert(any()) }

            // WHEN
            dataSource.addFavorite(1)

            // THEN
            coVerify(exactly = 1) { dao.insert(FavoriteEntity(characterId = 1, createdAt = NOW)) }
        }

    @Test
    fun `GIVEN a character id WHEN removing a favorite THEN it is deleted`() = runTest {
        // GIVEN
        coJustRun { dao.delete(1) }

        // WHEN
        dataSource.removeFavorite(1)

        // THEN
        coVerify(exactly = 1) { dao.delete(1) }
    }

    private companion object {
        const val NOW = 1_000L
    }
}
