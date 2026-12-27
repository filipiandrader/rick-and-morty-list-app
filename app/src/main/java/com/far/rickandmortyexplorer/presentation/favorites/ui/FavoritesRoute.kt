package com.far.rickandmortyexplorer.presentation.favorites.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.far.rickandmortyexplorer.R
import com.far.rickandmortyexplorer.presentation.base.ObserveEvents
import com.far.rickandmortyexplorer.presentation.component.BackButton
import com.far.rickandmortyexplorer.presentation.component.CharacterContent
import com.far.rickandmortyexplorer.presentation.component.ErrorState
import com.far.rickandmortyexplorer.presentation.component.LayoutToggle
import com.far.rickandmortyexplorer.presentation.component.LoadingState
import com.far.rickandmortyexplorer.presentation.component.MessageState
import com.far.rickandmortyexplorer.presentation.component.ScreenTitle
import com.far.rickandmortyexplorer.presentation.favorites.viewmodel.FavoritesViewEvent
import com.far.rickandmortyexplorer.presentation.favorites.viewmodel.FavoritesViewIntent
import com.far.rickandmortyexplorer.presentation.favorites.viewmodel.FavoritesViewModel
import com.far.rickandmortyexplorer.presentation.favorites.viewmodel.FavoritesViewState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FavoritesRoute(
    onBack: () -> Unit,
    onOpenCharacter: (Int) -> Unit,
    viewModel: FavoritesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val favoriteError = stringResource(R.string.error_favorite)

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onIntent(FavoritesViewIntent.LoadFavorites)
    }

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is FavoritesViewEvent.NavigateToDetail -> onOpenCharacter(event.id)
            FavoritesViewEvent.NavigateBack -> onBack()
            FavoritesViewEvent.ShowFavoriteError -> snackbarHostState.showSnackbar(favoriteError)
        }
    }

    FavoritesScreen(
        state = state,
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun FavoritesScreen(
    state: FavoritesViewState,
    onIntent: (FavoritesViewIntent) -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { ScreenTitle(stringResource(R.string.favorites_title)) },
                navigationIcon = { BackButton(onClick = { onIntent(FavoritesViewIntent.GoBack) }) },
                actions = {
                    LayoutToggle(
                        layout = state.layout,
                        onToggle = { onIntent(FavoritesViewIntent.ToggleLayout) },
                    )
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (val content = state.content) {
            FavoritesViewState.Content.Loading -> LoadingState(modifier)
            FavoritesViewState.Content.Empty -> MessageState(
                title = stringResource(R.string.favorites_empty_title),
                message = stringResource(R.string.favorites_empty_message),
                modifier = modifier,
            )

            is FavoritesViewState.Content.Error -> ErrorState(
                error = content.error,
                onRetry = { onIntent(FavoritesViewIntent.Retry) },
                modifier = modifier,
            )

            is FavoritesViewState.Content.Loaded -> CharacterContent(
                characters = content.characters,
                isFavorite = { true },
                onCharacterClick = { onIntent(FavoritesViewIntent.OpenCharacter(it)) },
                onFavoriteClick = { onIntent(FavoritesViewIntent.RemoveFavorite(it)) },
                modifier = modifier,
                layout = state.layout,
            )
        }
    }
}