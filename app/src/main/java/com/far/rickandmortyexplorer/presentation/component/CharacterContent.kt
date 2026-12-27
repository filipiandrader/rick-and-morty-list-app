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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterLayout

@Composable
fun CharacterContent(
    characters: List<Character>,
    isFavorite: (Int) -> Boolean,
    onCharacterClick: (Int) -> Unit,
    onFavoriteClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    layout: CharacterLayout = CharacterLayout.GRID,
    gridState: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    footer: LazyGridScope.() -> Unit = {},
) {
    // com fonte ampliada as colunas ficam mais largas, e o grid passa a ter menos colunas
    val minCardWidth = 160.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    LazyVerticalGrid(
        columns = when (layout) {
            CharacterLayout.GRID -> GridCells.Adaptive(minSize = minCardWidth)
            CharacterLayout.LIST -> GridCells.Fixed(1)
        },
        modifier = modifier.fillMaxSize(),
        state = gridState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = characters, key = { it.id }) { character ->
            when (layout) {
                CharacterLayout.GRID -> CharacterCard(
                    character = character,
                    isFavorite = isFavorite(character.id),
                    onClick = { onCharacterClick(character.id) },
                    onFavoriteClick = { onFavoriteClick(character.id) },
                )

                CharacterLayout.LIST -> CharacterListItem(
                    character = character,
                    isFavorite = isFavorite(character.id),
                    onClick = { onCharacterClick(character.id) },
                    onFavoriteClick = { onFavoriteClick(character.id) },
                )
            }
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
        CharacterContent(
            characters = characters,
            isFavorite = { it == 1 },
            onCharacterClick = {},
            onFavoriteClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun CharacterGridContentLayoutPreview() {
    PreviewSurface {
        CharacterContent(
            characters = previewCharacters,
            isFavorite = { it == 1 },
            onCharacterClick = {},
            onFavoriteClick = {},
            layout = CharacterLayout.LIST,
        )
    }
}

@PreviewFontScale
@Composable
private fun CharacterContentFontScalePreview() {
    PreviewSurface {
        CharacterContent(
            characters = previewCharacters,
            isFavorite = { it == 1 },
            onCharacterClick = {},
            onFavoriteClick = {},
        )
    }
}
