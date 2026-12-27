package com.far.rickandmortyexplorer.presentation.detail.viewmodel

import androidx.lifecycle.viewModelScope
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.usecase.GetCharacterDetailUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoriteIdsUseCase
import com.far.rickandmortyexplorer.domain.usecase.ToggleFavoriteUseCase
import com.far.rickandmortyexplorer.presentation.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class DetailViewModel(
    private val getCharacterDetail: GetCharacterDetailUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val observeFavoriteIds: ObserveFavoriteIdsUseCase,
) : BaseViewModel<DetailViewState, DetailViewIntent, DetailViewEvent>(
    initialState = DetailViewState()
) {

    private var loadJob: Job? = null
    private var favoritesJob: Job? = null

    override fun onIntent(intent: DetailViewIntent) {
        when (intent) {
            is DetailViewIntent.LoadDetail -> openDetail(intent.characterId)
            DetailViewIntent.ToggleFavorite -> changeFavorite()
            DetailViewIntent.Retry -> loadDetail(state.value.characterId ?: -1)
            DetailViewIntent.GoBack -> navigateBack()
        }
    }

    // Sent on every ON_START, so it must not reload or observe again what is already there.
    private fun openDetail(characterId: Int) {
        val isSameCharacter = state.value.characterId == characterId
        if (!isSameCharacter || favoritesJob?.isActive != true) {
            observeFavoriteIds(characterId)
        }
        val isLoadedOrLoading = state.value.content is DetailViewState.Content.Loaded ||
            loadJob?.isActive == true
        if (!isSameCharacter || !isLoadedOrLoading) {
            loadDetail(characterId)
        }
    }

    private fun navigateBack() {
        sendEvent(DetailViewEvent.NavigateBack)
    }

    private fun observeFavoriteIds(characterId: Int) {
        setState { copy(characterId = characterId) }
        favoritesJob?.cancel()
        favoritesJob = observeFavoriteIds()
            .onEach { ids -> setState { copy(isFavorite = characterId in ids) } }
            .catch { sendEvent(DetailViewEvent.ShowFavoriteError) }
            .launchIn(viewModelScope)
    }

    private fun loadDetail(characterId: Int) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            setState { copy(content = DetailViewState.Content.Loading) }
            val content = when (val result = getCharacterDetail(characterId)) {
                is Outcome.Failure -> DetailViewState.Content.Error(result.error)
                is Outcome.Success -> DetailViewState.Content.Loaded(result.data)
            }
            setState { copy(content = content) }
        }
    }

    private fun changeFavorite() {
        viewModelScope.launch {
            if (toggleFavorite(state.value.characterId ?: -1) is Outcome.Failure) {
                sendEvent(DetailViewEvent.ShowFavoriteError)
            }
        }
    }
}