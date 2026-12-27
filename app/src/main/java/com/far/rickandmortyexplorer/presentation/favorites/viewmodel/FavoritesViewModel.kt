package com.far.rickandmortyexplorer.presentation.favorites.viewmodel

import androidx.lifecycle.viewModelScope
import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoritesUseCase
import com.far.rickandmortyexplorer.domain.usecase.ToggleFavoriteUseCase
import com.far.rickandmortyexplorer.presentation.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : BaseViewModel<FavoritesViewState, FavoritesViewIntent, FavoritesViewEvent>(
    initialState = FavoritesViewState()
) {

    private var observeJob: Job? = null

    override fun onIntent(intent: FavoritesViewIntent) {
        when (intent) {
            FavoritesViewIntent.LoadFavorites -> loadFavorites()
            FavoritesViewIntent.Retry -> loadFavorites()
            FavoritesViewIntent.GoBack -> navigateBack()
            is FavoritesViewIntent.OpenCharacter -> navigateToDetail(intent.id)
            is FavoritesViewIntent.RemoveFavorite -> removeFavorite(intent.id)
        }
    }

    private fun navigateBack() {
        sendEvent(FavoritesViewEvent.NavigateBack)
    }

    private fun navigateToDetail(characterId: Int) {
        sendEvent(FavoritesViewEvent.NavigateToDetail(id = characterId))
    }

    private fun loadFavorites() {
        observeJob?.cancel()
        setState { copy(content = FavoritesViewState.Content.Loading) }
        observeJob = observeFavorites()
            .onEach { favorites ->
                val content =
                    if (favorites.isEmpty()) FavoritesViewState.Content.Empty else FavoritesViewState.Content.Loaded(
                        favorites
                    )
                setState { copy(content = content) }
            }
            .catch { setState { copy(content = FavoritesViewState.Content.Error(AppError.UNKNOWN)) } }
            .launchIn(viewModelScope)
    }

    private fun removeFavorite(id: Int) {
        viewModelScope.launch {
            if (toggleFavorite(id) is Outcome.Failure) sendEvent(FavoritesViewEvent.ShowFavoriteError)
        }
    }
}