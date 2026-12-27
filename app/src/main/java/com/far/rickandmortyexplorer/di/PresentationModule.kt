package com.far.rickandmortyexplorer.di

import com.far.rickandmortyexplorer.presentation.detail.viewmodel.DetailViewModel
import com.far.rickandmortyexplorer.presentation.favorites.viewmodel.FavoritesViewModel
import com.far.rickandmortyexplorer.presentation.list.viewmodel.ListViewModel
import com.far.rickandmortyexplorer.presentation.theme.viewmodel.ThemeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    viewModelOf(::ListViewModel)
    viewModelOf(::DetailViewModel)
    viewModelOf(::FavoritesViewModel)
    viewModelOf(::ThemeViewModel)
}
