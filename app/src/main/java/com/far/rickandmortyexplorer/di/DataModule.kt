package com.far.rickandmortyexplorer.di

import com.far.rickandmortyexplorer.data.local.datasource.CharacterLocalDataSource
import com.far.rickandmortyexplorer.data.local.datasource.CharacterLocalDataSourceImpl
import com.far.rickandmortyexplorer.data.local.datasource.FavoriteLocalDataSource
import com.far.rickandmortyexplorer.data.local.datasource.FavoriteLocalDataSourceImpl
import com.far.rickandmortyexplorer.data.remote.datasource.CharacterRemoteDataSource
import com.far.rickandmortyexplorer.data.remote.datasource.CharacterRemoteDataSourceImpl
import com.far.rickandmortyexplorer.data.repository.CharacterRepositoryImpl
import com.far.rickandmortyexplorer.data.repository.FavoriteRepositoryImpl
import com.far.rickandmortyexplorer.domain.repository.CharacterRepository
import com.far.rickandmortyexplorer.domain.repository.FavoriteRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule = module {
    singleOf(::CharacterRemoteDataSourceImpl) bind CharacterRemoteDataSource::class
    singleOf(::CharacterLocalDataSourceImpl) bind CharacterLocalDataSource::class
    // sem singleOf: o relógio tem valor padrão e não deve ser resolvido pelo Koin
    single<FavoriteLocalDataSource> { FavoriteLocalDataSourceImpl(get()) }

    singleOf(::CharacterRepositoryImpl) bind CharacterRepository::class
    singleOf(::FavoriteRepositoryImpl) bind FavoriteRepository::class
}
