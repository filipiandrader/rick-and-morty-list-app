package com.far.rickandmortyexplorer.data.local.datasource

import com.far.rickandmortyexplorer.data.local.database.FavoriteDao
import com.far.rickandmortyexplorer.data.local.entity.CharacterEntity
import com.far.rickandmortyexplorer.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

class FavoriteLocalDataSourceImpl(
    private val favoriteDao: FavoriteDao,
    private val currentTimeMillis: () -> Long = System::currentTimeMillis,
) : FavoriteLocalDataSource {

    override fun observeFavorites(): Flow<List<CharacterEntity>> = favoriteDao.observeFavorites()

    override fun observeFavoriteIds(): Flow<List<Int>> = favoriteDao.observeFavoriteIds()

    override suspend fun isFavorite(characterId: Int): Boolean = favoriteDao.isFavorite(characterId)

    override suspend fun addFavorite(characterId: Int) =
        favoriteDao.insert(
            FavoriteEntity(
                characterId = characterId,
                createdAt = currentTimeMillis()
            )
        )

    override suspend fun removeFavorite(characterId: Int) = favoriteDao.delete(characterId)
}