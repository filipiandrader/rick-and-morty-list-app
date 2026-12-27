package com.far.rickandmortyexplorer.presentation.detail.viewmodel

import com.far.rickandmortyexplorer.presentation.base.ViewIntent

sealed interface DetailViewIntent : ViewIntent {
    data class LoadDetail(val characterId: Int) : DetailViewIntent
    data object Retry : DetailViewIntent
    data object ToggleFavorite : DetailViewIntent
    data object GoBack : DetailViewIntent
}