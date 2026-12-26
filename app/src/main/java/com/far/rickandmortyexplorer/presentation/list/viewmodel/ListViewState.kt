package com.far.rickandmortyexplorer.presentation.list.viewmodel

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import com.far.rickandmortyexplorer.presentation.base.ViewState
import com.far.rickandmortyexplorer.presentation.component.CharacterLayout

data class ListViewState(
    val query: String = "",
    val selectedStatus: CharacterStatus? = null,
    val content: Content = Content.Loading,
    val favoriteIds: Set<Int> = emptySet(),
    val layout: CharacterLayout = CharacterLayout.GRID,
) : ViewState {

    sealed interface Content {
        data object Loading : Content
        data object Empty : Content
        data class Error(val error: AppError) : Content
        data class Loaded(
            val characters: List<Character>,
            val pagination: Pagination,
            val isOffline: Boolean,
        ) : Content
    }

    sealed interface Pagination {
        data class HasMore(val nextPage: Int) : Pagination
        data class Loading(val page: Int) : Pagination
        data class Error(val error: AppError, val failedPage: Int) : Pagination
        data object EndReached : Pagination
    }
}
