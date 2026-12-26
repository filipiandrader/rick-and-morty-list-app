package com.far.rickandmortyexplorer.presentation.list.viewmodel

import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import com.far.rickandmortyexplorer.presentation.base.ViewIntent

interface ListViewIntent : ViewIntent {
    data class ChangeQuery(val query: String) : ListViewIntent
    data class SelectStatus(val status: CharacterStatus?) : ListViewIntent
    data object LoadFirstPage : ListViewIntent
    data object LoadNextPage : ListViewIntent
    data object RetryNextPage : ListViewIntent
    data object Retry : ListViewIntent
    data class OpenCharacter(val id: Int) : ListViewIntent
    data class ToggleFavorite(val id: Int) : ListViewIntent
    data object OpenFavorites : ListViewIntent
    data object ToggleLayout : ListViewIntent
}