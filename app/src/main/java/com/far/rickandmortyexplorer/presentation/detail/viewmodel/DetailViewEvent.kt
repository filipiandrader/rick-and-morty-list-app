package com.far.rickandmortyexplorer.presentation.detail.viewmodel

import com.far.rickandmortyexplorer.presentation.base.ViewEvent

sealed interface DetailViewEvent : ViewEvent {
    data object NavigateBack : DetailViewEvent
    data object ShowFavoriteError : DetailViewEvent
}