package com.far.rickandmortyexplorer.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["character_id"],
        ),
    ],
)
data class FavoriteEntity(
    @PrimaryKey @ColumnInfo(name = "character_id") val characterId: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)
