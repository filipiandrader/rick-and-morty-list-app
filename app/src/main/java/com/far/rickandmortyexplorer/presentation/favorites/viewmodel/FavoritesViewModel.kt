package com.far.rickandmortyexplorer.presentation.favorites.viewmodel

import androidx.lifecycle.viewModelScope
import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.usecase.GetCharacterLayoutUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoritesUseCase
import com.far.rickandmortyexplorer.domain.usecase.SaveCharacterLayoutUseCase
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
    private val getCharacterLayout: GetCharacterLayoutUseCase,
    private val saveCharacterLayout: SaveCharacterLayoutUseCase,
) : BaseViewModel<FavoritesViewState, FavoritesViewIntent, FavoritesViewEvent>(
    initialState = FavoritesViewState(layout = getCharacterLayout())
) {

    private var observeJob: Job? = null

    override fun onIntent(intent: FavoritesViewIntent) {
        when (intent) {
            FavoritesViewIntent.LoadFavorites -> openFavorites()
            FavoritesViewIntent.Retry -> loadFavorites()
            FavoritesViewIntent.GoBack -> navigateBack()
            is FavoritesViewIntent.OpenCharacter -> navigateToDetail(intent.id)
            is FavoritesViewIntent.RemoveFavorite -> removeFavorite(intent.id)
            FavoritesViewIntent.ToggleLayout -> toggleLayout()
        }
    }

    private fun navigateBack() {
        sendEvent(FavoritesViewEvent.NavigateBack)
    }

    private fun navigateToDetail(characterId: Int) {
        sendEvent(FavoritesViewEvent.NavigateToDetail(id = characterId))
    }

    private fun toggleLayout() {
        val layout = when (state.value.layout) {
            CharacterLayout.GRID -> CharacterLayout.LIST
            CharacterLayout.LIST -> CharacterLayout.GRID
        }
        saveCharacterLayout(layout)
        setState { copy(layout = layout) }
    }

    // Sent on every ON_START: an active observer already keeps the list up to date.
    private fun openFavorites() {
        // the layout can also be changed on the character list screen
        setState { copy(layout = getCharacterLayout()) }
        if (observeJob?.isActive != true) loadFavorites()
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