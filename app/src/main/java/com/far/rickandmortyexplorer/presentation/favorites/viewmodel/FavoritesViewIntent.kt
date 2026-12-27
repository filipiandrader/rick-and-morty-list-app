package com.far.rickandmortyexplorer.presentation.favorites.viewmodel

import com.far.rickandmortyexplorer.presentation.base.ViewIntent

sealed interface FavoritesViewIntent : ViewIntent {
    data object LoadFavorites : FavoritesViewIntent
    data object Retry : FavoritesViewIntent
    data class RemoveFavorite(val id: Int) : FavoritesViewIntent
    data class OpenCharacter(val id: Int) : FavoritesViewIntent
    data object GoBack : FavoritesViewIntent
    data object ToggleLayout : FavoritesViewIntent
}