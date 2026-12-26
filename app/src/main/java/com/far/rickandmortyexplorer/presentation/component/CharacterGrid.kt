package com.far.rickandmortyexplorer.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.far.rickandmortyexplorer.domain.model.Character

@Composable
fun CharacterGrid(
    characters: List<Character>,
    isFavorite: (Int) -> Boolean,
    onCharacterClick: (Int) -> Unit,
    onFavoriteClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    footer: LazyGridScope.() -> Unit = {},
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = modifier.fillMaxSize(),
        state = gridState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = characters, key = { it.id }) { character ->
            CharacterCard(
                character = character,
                isFavorite = isFavorite(character.id),
                onClick = { onCharacterClick(character.id) },
                onFavoriteClick = { onFavoriteClick(character.id) },
            )
        }
        footer()
    }
}

private class GridProvider : PreviewParameterProvider<List<Character>> {
    override val values = sequenceOf(
        previewCharacters,
        previewCharacters.take(1),
        previewCharacters.take(3),
    )
}

@PreviewLightDark
@Composable
private fun CharacterGridPreview(
    @PreviewParameter(GridProvider::class) characters: List<Character>,
) {
    PreviewSurface {
        CharacterGrid(
            characters = characters,
            isFavorite = { it == 1 },
            onCharacterClick = {},
            onFavoriteClick = {},
        )
    }
}
