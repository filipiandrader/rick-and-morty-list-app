package com.far.rickandmortyexplorer.di

import androidx.room.Room
import com.far.rickandmortyexplorer.data.local.database.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private const val DATABASE_NAME = "rick_and_morty.db"

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, DATABASE_NAME).build()
    }
    single { get<AppDatabase>().characterDao() }
    single { get<AppDatabase>().favoriteDao() }
}
