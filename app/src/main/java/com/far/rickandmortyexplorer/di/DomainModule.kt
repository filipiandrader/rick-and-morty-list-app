package com.far.rickandmortyexplorer.di

import com.far.rickandmortyexplorer.domain.usecase.GetCharacterDetailUseCase
import com.far.rickandmortyexplorer.domain.usecase.GetCharacterDetailUseCaseImpl
import com.far.rickandmortyexplorer.domain.usecase.GetCharacterLayoutUseCase
import com.far.rickandmortyexplorer.domain.usecase.GetCharacterLayoutUseCaseImpl
import com.far.rickandmortyexplorer.domain.usecase.GetCharactersUseCase
import com.far.rickandmortyexplorer.domain.usecase.GetCharactersUseCaseImpl
import com.far.rickandmortyexplorer.domain.usecase.GetThemeModeUseCase
import com.far.rickandmortyexplorer.domain.usecase.GetThemeModeUseCaseImpl
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoriteIdsUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoriteIdsUseCaseImpl
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoritesUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoritesUseCaseImpl
import com.far.rickandmortyexplorer.domain.usecase.ObserveThemeModeUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveThemeModeUseCaseImpl
import com.far.rickandmortyexplorer.domain.usecase.SaveCharacterLayoutUseCase
import com.far.rickandmortyexplorer.domain.usecase.SaveCharacterLayoutUseCaseImpl
import com.far.rickandmortyexplorer.domain.usecase.SaveThemeModeUseCase
import com.far.rickandmortyexplorer.domain.usecase.SaveThemeModeUseCaseImpl
import com.far.rickandmortyexplorer.domain.usecase.ToggleFavoriteUseCase
import com.far.rickandmortyexplorer.domain.usecase.ToggleFavoriteUseCaseImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val domainModule = module {
    factoryOf(::GetCharactersUseCaseImpl) bind GetCharactersUseCase::class
    factoryOf(::GetCharacterDetailUseCaseImpl) bind GetCharacterDetailUseCase::class
    factoryOf(::ObserveFavoritesUseCaseImpl) bind ObserveFavoritesUseCase::class
    factoryOf(::ObserveFavoriteIdsUseCaseImpl) bind ObserveFavoriteIdsUseCase::class
    factoryOf(::GetCharacterLayoutUseCaseImpl) bind GetCharacterLayoutUseCase::class
    factoryOf(::SaveCharacterLayoutUseCaseImpl) bind SaveCharacterLayoutUseCase::class
    factoryOf(::GetThemeModeUseCaseImpl) bind GetThemeModeUseCase::class
    factoryOf(::ObserveThemeModeUseCaseImpl) bind ObserveThemeModeUseCase::class
    factoryOf(::SaveThemeModeUseCaseImpl) bind SaveThemeModeUseCase::class
    // single: o Mutex precisa ser o mesmo em todas as telas
    singleOf(::ToggleFavoriteUseCaseImpl) bind ToggleFavoriteUseCase::class
}
