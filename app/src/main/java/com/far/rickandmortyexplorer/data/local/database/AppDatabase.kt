package com.far.rickandmortyexplorer.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.far.rickandmortyexplorer.data.local.entity.CharacterEntity
import com.far.rickandmortyexplorer.data.local.entity.FavoriteEntity

@Database(
    entities = [CharacterEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun favoriteDao(): FavoriteDao
}