package com.far.rickandmortyexplorer.data.local.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.far.rickandmortyexplorer.data.local.entity.CharacterEntity

@Dao
interface CharacterDao {

    @Upsert
    suspend fun upsertAll(characters: List<CharacterEntity>)

    @Query(
        """
        SELECT * FROM characters
        WHERE (:name = '' OR instr(lower(name), lower(:name)) > 0)
          AND (:status IS NULL OR status = :status)
        ORDER BY id
        """,
    )
    suspend fun search(name: String, status: String?): List<CharacterEntity>

    @Query("SELECT * FROM characters WHERE id = :id")
    suspend fun findById(id: Int): CharacterEntity?
}