package com.far.rickandmortyexplorer.presentation.detail.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.far.rickandmortyexplorer.R
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterGender
import com.far.rickandmortyexplorer.presentation.base.ObserveEvents
import com.far.rickandmortyexplorer.presentation.component.BackButton
import com.far.rickandmortyexplorer.presentation.component.ErrorState
import com.far.rickandmortyexplorer.presentation.component.FavoriteButton
import com.far.rickandmortyexplorer.presentation.component.LoadingState
import com.far.rickandmortyexplorer.presentation.component.ScreenTitle
import com.far.rickandmortyexplorer.presentation.component.labelRes
import com.far.rickandmortyexplorer.presentation.detail.viewmodel.DetailViewEvent
import com.far.rickandmortyexplorer.presentation.detail.viewmodel.DetailViewIntent
import com.far.rickandmortyexplorer.presentation.detail.viewmodel.DetailViewModel
import com.far.rickandmortyexplorer.presentation.detail.viewmodel.DetailViewState
import org.koin.androidx.compose.koinViewModel

@Composable
fun CharacterDetailRoute(
    characterId: Int,
    onBack: () -> Unit,
    viewModel: DetailViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val favoriteError = stringResource(R.string.error_favorite)

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onIntent(DetailViewIntent.LoadDetail(characterId))
    }

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            DetailViewEvent.NavigateBack -> onBack()
            DetailViewEvent.ShowFavoriteError -> snackbarHostState.showSnackbar(favoriteError)
        }
    }

    CharacterDetailScreen(
        state = state,
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState
    )
}

@Composable
private fun CharacterDetailScreen(
    state: DetailViewState,
    onIntent: (DetailViewIntent) -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val content = state.content

    Scaffold(
        topBar = {
            TopAppBar(
                title = { ScreenTitle(stringResource(R.string.detail_title)) },
                navigationIcon = { BackButton(onClick = { onIntent(DetailViewIntent.GoBack) }) },
                actions = {
                    if (content is DetailViewState.Content.Loaded) {
                        FavoriteButton(
                            characterName = content.character.name,
                            isFavorite = state.isFavorite,
                            onToggle = { onIntent(DetailViewIntent.ToggleFavorite) },
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (content) {
            DetailViewState.Content.Loading -> LoadingState(modifier)
            is DetailViewState.Content.Error -> ErrorState(
                error = content.error,
                onRetry = { onIntent(DetailViewIntent.Retry) },
                modifier = modifier,
            )

            is DetailViewState.Content.Loaded -> CharacterDetails(content.character, modifier)
        }
    }
}

@Composable
private fun CharacterDetails(character: Character, modifier: Modifier = Modifier) {
    val unknownPlace = stringResource(R.string.detail_place_unknown)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = character.imageUrl,
                    contentDescription = stringResource(R.string.detail_image, character.name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .widthIn(max = 300.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(MaterialTheme.shapes.large),
                )
            }
            Text(
                text = character.name,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
            )
            DetailItem(R.string.detail_status, stringResource(character.status.labelRes))
            DetailItem(R.string.detail_species, character.species)
            character.type?.let { DetailItem(R.string.detail_type, it) }
            DetailItem(R.string.detail_gender, stringResource(character.gender.labelRes))
            DetailItem(R.string.detail_origin, character.origin ?: unknownPlace)
            DetailItem(R.string.detail_location, character.location ?: unknownPlace)
            DetailItem(
                R.string.detail_episodes,
                pluralStringResource(
                    R.plurals.detail_episode_count,
                    character.episodeCount,
                    character.episodeCount,
                ),
            )
        }
    }
}

@Composable
private fun DetailItem(@StringRes label: Int, value: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@get:StringRes
private val CharacterGender.labelRes: Int
    get() = when (this) {
        CharacterGender.FEMALE -> R.string.gender_female
        CharacterGender.MALE -> R.string.gender_male
        CharacterGender.GENDERLESS -> R.string.gender_genderless
        CharacterGender.UNKNOWN -> R.string.gender_unknown
    }