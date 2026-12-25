package com.far.rickandmortyexplorer.data.local.datasource

import com.far.rickandmortyexplorer.data.local.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

interface FavoriteLocalDataSource {
    fun observeFavorites(): Flow<List<CharacterEntity>>
    fun observeFavoriteIds(): Flow<List<Int>>
    suspend fun isFavorite(characterId: Int): Boolean
    suspend fun addFavorite(characterId: Int)
    suspend fun removeFavorite(characterId: Int)
}