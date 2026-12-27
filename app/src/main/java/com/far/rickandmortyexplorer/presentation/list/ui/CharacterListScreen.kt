package com.far.rickandmortyexplorer.presentation.list.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.far.rickandmortyexplorer.R
import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import com.far.rickandmortyexplorer.presentation.base.ObserveEvents
import com.far.rickandmortyexplorer.presentation.component.CharacterContent
import com.far.rickandmortyexplorer.presentation.component.ErrorState
import com.far.rickandmortyexplorer.presentation.component.LayoutToggle
import com.far.rickandmortyexplorer.presentation.component.LoadingState
import com.far.rickandmortyexplorer.presentation.component.MessageState
import com.far.rickandmortyexplorer.presentation.component.PreviewSurface
import com.far.rickandmortyexplorer.presentation.component.ScreenTitle
import com.far.rickandmortyexplorer.presentation.component.ThemePickerSheet
import com.far.rickandmortyexplorer.presentation.component.labelRes
import com.far.rickandmortyexplorer.presentation.component.messageRes
import com.far.rickandmortyexplorer.presentation.component.previewCharacters
import com.far.rickandmortyexplorer.presentation.list.viewmodel.ListViewEvent
import com.far.rickandmortyexplorer.presentation.list.viewmodel.ListViewIntent
import com.far.rickandmortyexplorer.presentation.list.viewmodel.ListViewModel
import com.far.rickandmortyexplorer.presentation.list.viewmodel.ListViewState
import com.far.rickandmortyexplorer.presentation.theme.viewmodel.ThemeViewIntent
import com.far.rickandmortyexplorer.presentation.theme.viewmodel.ThemeViewModel
import org.koin.androidx.compose.koinViewModel

private const val LOAD_MORE_THRESHOLD = 6

@Composable
fun CharacterListRoute(
    onOpenCharacter: (Int) -> Unit,
    onOpenFavorites: () -> Unit,
    viewModel: ListViewModel = koinViewModel(),
    themeViewModel: ThemeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val favoriteError = stringResource(R.string.error_favorite)
    val themeState by themeViewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onIntent(ListViewIntent.LoadFirstPage)
    }

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is ListViewEvent.NavigateToDetail -> onOpenCharacter(event.id)
            ListViewEvent.NavigateToFavorites -> onOpenFavorites()
            ListViewEvent.ShowFavoriteError -> snackbarHostState.showSnackbar(favoriteError)
        }
    }

    CharacterListScreen(
        state = state,
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState,
        onOpenTheme = { themeViewModel.onIntent(ThemeViewIntent.OpenPicker) },
    )

    if (themeState.isPickerOpen) {
        ThemePickerSheet(
            currentMode = themeState.themeMode,
            onConfirm = { themeViewModel.onIntent(ThemeViewIntent.ConfirmTheme(it)) },
            onDismiss = { themeViewModel.onIntent(ThemeViewIntent.DismissPicker) },
        )
    }
}

@Composable
fun CharacterListScreen(
    state: ListViewState,
    onIntent: (ListViewIntent) -> Unit,
    snackbarHostState: SnackbarHostState,
    onOpenTheme: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { ScreenTitle(stringResource(R.string.list_title)) },
                actions = {
                    IconButton(onClick = onOpenTheme) {
                        Icon(
                            painterResource(R.drawable.ic_theme),
                            contentDescription = stringResource(R.string.theme_open),
                        )
                    }
                    LayoutToggle(
                        layout = state.layout,
                        onToggle = { onIntent(ListViewIntent.ToggleLayout) },
                    )
                    IconButton(onClick = { onIntent(ListViewIntent.OpenFavorites) }) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = stringResource(R.string.list_open_favorites)
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            SearchField(
                query = state.query,
                onQueryChange = { onIntent(ListViewIntent.ChangeQuery(it)) },
            )
            StatusFilter(
                selected = state.selectedStatus,
                onSelect = { onIntent(ListViewIntent.SelectStatus(it)) },
            )
            when (val content = state.content) {
                ListViewState.Content.Loading -> LoadingState()
                ListViewState.Content.Empty -> MessageState(
                    title = stringResource(R.string.list_empty_title),
                    message = stringResource(R.string.list_empty_message),
                )

                is ListViewState.Content.Error -> ErrorState(
                    error = content.error,
                    onRetry = { onIntent(ListViewIntent.Retry) },
                )

                is ListViewState.Content.Loaded -> LoadedContent(
                    content = content,
                    favoriteIds = state.favoriteIds,
                    layout = state.layout,
                    onIntent = onIntent,
                )
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        label = { Text(stringResource(R.string.list_search_label)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = stringResource(R.string.list_search_clear)
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}

@Composable
private fun StatusFilter(selected: CharacterStatus?, onSelect: (CharacterStatus?) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text(stringResource(R.string.list_filter_all)) },
        )
        CharacterStatus.entries.forEach { status ->
            FilterChip(
                selected = selected == status,
                onClick = { onSelect(status) },
                label = { Text(stringResource(status.labelRes)) },
            )
        }
    }
}

@Composable
private fun LoadedContent(
    content: ListViewState.Content.Loaded,
    favoriteIds: Set<Int>,
    layout: CharacterLayout,
    onIntent: (ListViewIntent) -> Unit,
) {
    val gridState = rememberLazyGridState()

    LoadMoreEffect(
        gridState = gridState,
        pagination = content.pagination,
        onLoadMore = { onIntent(ListViewIntent.LoadNextPage) },
    )

    Column {
        if (content.isOffline) OfflineBanner(onRetry = { onIntent(ListViewIntent.Retry) })
        CharacterContent(
            characters = content.characters,
            isFavorite = { it in favoriteIds },
            onCharacterClick = { onIntent(ListViewIntent.OpenCharacter(it)) },
            onFavoriteClick = { onIntent(ListViewIntent.ToggleFavorite(it)) },
            layout = layout,
            gridState = gridState,
            footer = {
                paginationFooter(
                    pagination = content.pagination,
                    onRetry = { onIntent(ListViewIntent.RetryNextPage) },
                )
            },
        )
    }
}

@Composable
private fun LoadMoreEffect(
    gridState: LazyGridState,
    pagination: ListViewState.Pagination,
    onLoadMore: () -> Unit
) {
    val isNearEnd by remember(gridState) {
        derivedStateOf {
            val layoutInfo = gridState.layoutInfo
            val lastVisible =
                layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisible >= layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
        }
    }
    LaunchedEffect(isNearEnd, pagination) {
        if (isNearEnd && pagination is ListViewState.Pagination.HasMore) onLoadMore()
    }
}

private fun LazyGridScope.paginationFooter(
    pagination: ListViewState.Pagination,
    onRetry: () -> Unit
) {
    when (pagination) {
        is ListViewState.Pagination.HasMore, ListViewState.Pagination.EndReached -> Unit
        is ListViewState.Pagination.Loading -> item(span = { GridItemSpan(maxLineSpan) }) {
            val description = stringResource(R.string.loading)
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp), contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    Modifier.semantics {
                        contentDescription = description
                        liveRegion = LiveRegionMode.Polite
                    },
                )
            }
        }

        is ListViewState.Pagination.Error -> item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(pagination.error.messageRes),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
            }
        }
    }
}

@Composable
private fun OfflineBanner(onRetry: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        // o botão vai para a linha de baixo quando o texto ampliado não deixa espaço
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.list_offline),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
        }
    }
}

private fun previewLoaded(
    pagination: ListViewState.Pagination = ListViewState.Pagination.HasMore(nextPage = 2),
    isOffline: Boolean = false,
    count: Int = previewCharacters.size,
) = ListViewState.Content.Loaded(
    characters = previewCharacters.take(count),
    pagination = pagination,
    isOffline = isOffline,
)

private class ListStateProvider : PreviewParameterProvider<ListViewState> {
    override val values = sequenceOf(
        ListViewState(content = ListViewState.Content.Loading),
        ListViewState(content = previewLoaded(), favoriteIds = setOf(1)),
        ListViewState(content = previewLoaded(isOffline = true)),
        ListViewState(content = previewLoaded(), layout = CharacterLayout.LIST),
        ListViewState(query = "xyz", content = ListViewState.Content.Empty),
        ListViewState(content = ListViewState.Content.Error(AppError.NO_CONNECTION)),
        ListViewState(
            query = "Rick",
            selectedStatus = CharacterStatus.ALIVE,
            content = previewLoaded(ListViewState.Pagination.EndReached, count = 1),
        ),
    )
}

@PreviewLightDark
@Composable
private fun CharacterListScreenPreview(
    @PreviewParameter(ListStateProvider::class) state: ListViewState,
) {
    PreviewSurface {
        CharacterListScreen(
            state = state,
            onIntent = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

private class QueryProvider : PreviewParameterProvider<String> {
    override val values = sequenceOf("", "Rick", "Um nome de personagem longo demais para o campo")
}

@PreviewLightDark
@Composable
private fun SearchFieldPreview(@PreviewParameter(QueryProvider::class) query: String) {
    PreviewSurface {
        SearchField(query = query, onQueryChange = {})
    }
}

private class SelectedStatusProvider : PreviewParameterProvider<CharacterStatus?> {
    override val values = sequenceOf(null) + CharacterStatus.entries.asSequence()
}

@PreviewLightDark
@Composable
private fun StatusFilterPreview(
    @PreviewParameter(SelectedStatusProvider::class) selected: CharacterStatus?,
) {
    PreviewSurface {
        StatusFilter(selected = selected, onSelect = {})
    }
}

private class LoadedProvider : PreviewParameterProvider<ListViewState.Content.Loaded> {
    override val values = sequenceOf(
        previewLoaded(),
        previewLoaded(isOffline = true),
        previewLoaded(ListViewState.Pagination.Loading(page = 2), count = 2),
        previewLoaded(
            ListViewState.Pagination.Error(AppError.SERVER, failedPage = 2),
            count = 2,
        ),
        previewLoaded(ListViewState.Pagination.EndReached, count = 1),
    )
}

@PreviewLightDark
@Composable
private fun LoadedContentPreview(
    @PreviewParameter(LoadedProvider::class) content: ListViewState.Content.Loaded,
) {
    PreviewSurface {
        LoadedContent(
            content = content,
            favoriteIds = setOf(1),
            layout = CharacterLayout.GRID,
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun OfflineBannerPreview() {
    PreviewSurface {
        OfflineBanner(onRetry = {})
    }
}
