package com.far.rickandmortyexplorer.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.far.rickandmortyexplorer.data.local.entity.CharacterEntity
import com.far.rickandmortyexplorer.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query(
        """
        SELECT characters.* FROM characters
        INNER JOIN favorites ON favorites.character_id = characters.id
        ORDER BY favorites.created_at DESC
        """,
    )
    fun observeFavorites(): Flow<List<CharacterEntity>>

    @Query("SELECT character_id FROM favorites")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE character_id = :characterId)")
    suspend fun isFavorite(characterId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE character_id = :characterId")
    suspend fun delete(characterId: Int)
}