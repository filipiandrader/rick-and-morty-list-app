package com.far.rickandmortyexplorer.presentation.favorites.viewmodel

import com.far.rickandmortyexplorer.presentation.base.ViewEvent

sealed interface FavoritesViewEvent : ViewEvent {
    data class NavigateToDetail(val id: Int) : FavoritesViewEvent
    data object NavigateBack : FavoritesViewEvent
    data object ShowFavoriteError : FavoritesViewEvent
}