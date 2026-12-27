package com.far.rickandmortyexplorer.presentation.list.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.far.rickandmortyexplorer.domain.model.CharacterFilter
import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.domain.model.CharacterPage
import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.usecase.GetCharacterLayoutUseCase
import com.far.rickandmortyexplorer.domain.usecase.GetCharactersUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoriteIdsUseCase
import com.far.rickandmortyexplorer.domain.usecase.SaveCharacterLayoutUseCase
import com.far.rickandmortyexplorer.domain.usecase.ToggleFavoriteUseCase
import com.far.rickandmortyexplorer.presentation.base.BaseViewModel
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class ListViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val getCharacters: GetCharactersUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val observeFavoriteIds: ObserveFavoriteIdsUseCase,
    private val getCharacterLayout: GetCharacterLayoutUseCase,
    private val saveCharacterLayout: SaveCharacterLayoutUseCase,
) : BaseViewModel<ListViewState, ListViewIntent, ListViewEvent>(
    initialState = ListViewState(
        query = savedStateHandle.get<String>(KEY_QUERY).orEmpty(),
        selectedStatus = savedStateHandle.get<String>(KEY_STATUS)?.let(CharacterStatus::valueOf),
        layout = getCharacterLayout(),
    )
) {

    private var loadJob: Job? = null
    private var favoritesJob: Job? = null

    override fun onIntent(intent: ListViewIntent) {
        when (intent) {
            ListViewIntent.LoadFirstPage -> {
                // o layout também pode ser trocado na tela de favoritos
                setState { copy(layout = getCharacterLayout()) }
                observeFavorites()
                if (!hasResult() && loadJob?.isActive != true) loadFirstPage()
            }

            ListViewIntent.LoadNextPage -> loadNextPage()
            ListViewIntent.RetryNextPage -> retryNextPage()
            ListViewIntent.Retry -> loadFirstPage()
            is ListViewIntent.ChangeQuery -> changeQuery(intent.query)
            is ListViewIntent.SelectStatus -> selectStatus(intent.status)
            is ListViewIntent.OpenCharacter -> navigateToDetail(intent.id)
            is ListViewIntent.ToggleFavorite -> changeFavorite(intent.id)
            ListViewIntent.OpenFavorites -> navigateToFavorites()
            ListViewIntent.ToggleLayout -> toggleLayout()
        }
    }

    private fun navigateToDetail(id: Int) {
        sendEvent(ListViewEvent.NavigateToDetail(id = id))
    }

    private fun navigateToFavorites() {
        sendEvent(ListViewEvent.NavigateToFavorites)
    }

    private fun changeQuery(query: String) {
        if (query == state.value.query) return
        savedStateHandle[KEY_QUERY] = query
        setState { copy(query = query) }
        loadFirstPage(debounceMillis = SEARCH_DEBOUNCE_MILLIS)
    }

    private fun selectStatus(status: CharacterStatus?) {
        if (status == state.value.selectedStatus) return
        savedStateHandle[KEY_STATUS] = status?.name
        setState { copy(selectedStatus = status) }
        loadFirstPage()
    }

    private fun toggleLayout() {
        val layout = when (state.value.layout) {
            CharacterLayout.GRID -> CharacterLayout.LIST
            CharacterLayout.LIST -> CharacterLayout.GRID
        }
        saveCharacterLayout(layout)
        setState { copy(layout = layout) }
    }

    private fun observeFavorites() {
        // o ON_START se repete; um único coletor basta
        if (favoritesJob?.isActive == true) return
        favoritesJob = observeFavoriteIds()
            .onEach { ids -> setState { copy(favoriteIds = ids) } }
            .catch { sendEvent(ListViewEvent.ShowFavoriteError) }
            .launchIn(viewModelScope)
    }

    private fun loadFirstPage(debounceMillis: Long = 0) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            delay(debounceMillis.milliseconds)
            setState { copy(content = ListViewState.Content.Loading) }
            val content = when (val result = getCharacters(FIRST_PAGE, currentFilter())) {
                is Outcome.Failure -> ListViewState.Content.Error(result.error)
                is Outcome.Success -> result.data.toContent()
            }
            setState { copy(content = content) }
        }
    }

    private fun loadNextPage() {
        // durante o debounce a lista ainda é da busca anterior
        if (loadJob?.isActive == true) return
        val pagination = loadedContent()?.pagination as? ListViewState.Pagination.HasMore ?: return
        loadPage(pagination.nextPage)
    }

    private fun retryNextPage() {
        if (loadJob?.isActive == true) return
        val pagination = loadedContent()?.pagination as? ListViewState.Pagination.Error ?: return
        loadPage(pagination.failedPage)
    }

    private fun loadPage(page: Int) {
        updateLoaded { copy(pagination = ListViewState.Pagination.Loading(page)) }
        loadJob = viewModelScope.launch {
            when (val result = getCharacters(page, currentFilter())) {
                is Outcome.Failure -> updateLoaded {
                    copy(
                        pagination = ListViewState.Pagination.Error(
                            result.error,
                            failedPage = page
                        )
                    )
                }

                is Outcome.Success -> updateLoaded {
                    copy(
                        characters = (characters + result.data.characters).distinctBy { it.id },
                        pagination = result.data.toPagination(),
                    )
                }
            }
        }
    }

    private fun changeFavorite(id: Int) {
        viewModelScope.launch {
            if (toggleFavorite(id) is Outcome.Failure) sendEvent(ListViewEvent.ShowFavoriteError)
        }
    }

    private fun currentFilter() =
        CharacterFilter(name = state.value.query, status = state.value.selectedStatus)

    // o ON_START se repete; voltar para a tela não pode descartar as páginas já carregadas
    private fun hasResult() = state.value.content.let {
        it is ListViewState.Content.Loaded || it is ListViewState.Content.Empty
    }

    private fun loadedContent() = state.value.content as? ListViewState.Content.Loaded

    private fun updateLoaded(reducer: ListViewState.Content.Loaded.() -> ListViewState.Content.Loaded) =
        setState {
            if (content is ListViewState.Content.Loaded) copy(content = content.reducer()) else this
        }

    private fun CharacterPage.toContent() = if (characters.isEmpty()) {
        ListViewState.Content.Empty
    } else {
        ListViewState.Content.Loaded(
            characters = characters,
            pagination = toPagination(),
            isOffline = isFromCache
        )
    }

    private fun CharacterPage.toPagination() = nextPage?.let {
        ListViewState.Pagination.HasMore(it)
    } ?: ListViewState.Pagination.EndReached

    private companion object {
        const val FIRST_PAGE = 1
        const val SEARCH_DEBOUNCE_MILLIS = 400L
        const val KEY_QUERY = "query"
        const val KEY_STATUS = "status"
    }
}