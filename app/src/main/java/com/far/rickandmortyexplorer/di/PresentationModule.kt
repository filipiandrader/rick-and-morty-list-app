package com.far.rickandmortyexplorer.di

import com.far.rickandmortyexplorer.presentation.list.viewmodel.ListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    viewModelOf(::ListViewModel)
}
