package com.far.rickandmortyexplorer.presentation.list.viewmodel

import com.far.rickandmortyexplorer.presentation.base.ViewEvent

interface ListViewEvent : ViewEvent {
    data class NavigateToDetail(val id: Int) : ListViewEvent
    data object NavigateToFavorites : ListViewEvent
    data object ShowFavoriteError : ListViewEvent
}