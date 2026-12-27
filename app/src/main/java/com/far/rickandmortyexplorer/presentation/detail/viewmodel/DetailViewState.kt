package com.far.rickandmortyexplorer.presentation.detail.viewmodel

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.presentation.base.ViewState

data class DetailViewState(
    val content: Content = Content.Loading,
    val characterId: Int? = null,
    val isFavorite: Boolean = false,
) : ViewState {

    sealed interface Content {
        data object Loading : Content
        data class Error(val error: AppError) : Content
        data class Loaded(val character: Character) : Content
    }
}
