package com.far.rickandmortyexplorer.data.repository

import com.far.rickandmortyexplorer.data.local.datasource.FavoriteLocalDataSource
import com.far.rickandmortyexplorer.data.mapper.toDomain
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepositoryImpl(
    private val localDataSource: FavoriteLocalDataSource,
) : FavoriteRepository {

    override fun observeFavorites(): Flow<List<Character>> =
        localDataSource.observeFavorites().map { favorites -> favorites.map { it.toDomain() } }

    override fun observeFavoriteIds(): Flow<Set<Int>> =
        localDataSource.observeFavoriteIds().map { it.toSet() }

    override suspend fun isFavorite(characterId: Int): Outcome<Boolean> =
        safeCall { localDataSource.isFavorite(characterId) }

    override suspend fun addFavorite(characterId: Int): Outcome<Unit> =
        safeCall { localDataSource.addFavorite(characterId) }

    override suspend fun removeFavorite(characterId: Int): Outcome<Unit> =
        safeCall { localDataSource.removeFavorite(characterId) }
}