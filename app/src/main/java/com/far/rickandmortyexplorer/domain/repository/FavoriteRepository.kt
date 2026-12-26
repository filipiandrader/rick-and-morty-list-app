package com.far.rickandmortyexplorer.domain.repository

import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.model.Character
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun observeFavorites(): Flow<List<Character>>
    fun observeFavoriteIds(): Flow<Set<Int>>
    suspend fun isFavorite(characterId: Int): Outcome<Boolean>
    suspend fun addFavorite(characterId: Int): Outcome<Unit>
    suspend fun removeFavorite(characterId: Int): Outcome<Unit>
}