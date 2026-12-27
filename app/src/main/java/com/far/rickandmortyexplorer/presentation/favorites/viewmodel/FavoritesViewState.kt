package com.far.rickandmortyexplorer.presentation.favorites.viewmodel

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.presentation.base.ViewState

data class FavoritesViewState(
    val content: Content = Content.Loading,
    val layout: CharacterLayout = CharacterLayout.GRID,
) : ViewState {

    sealed interface Content {
        data object Loading : Content
        data object Empty : Content
        data class Error(val error: AppError) : Content
        data class Loaded(val characters: List<Character>) : Content
    }
}
