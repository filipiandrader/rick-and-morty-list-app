package com.far.rickandmortyexplorer.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.far.rickandmortyexplorer.R
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterStatus

@Composable
fun CharacterListItem(
    character: Character,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.clickable(
                onClickLabel = stringResource(R.string.action_open_details),
                onClick = onClick,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = character.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(96.dp),
                )
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(character.name, style = MaterialTheme.typography.titleMedium)
                    StatusLabel(character.status)
                }
            }
            FavoriteButton(
                characterName = character.name,
                isFavorite = isFavorite,
                onToggle = onFavoriteClick,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

private class ListItemProvider : PreviewParameterProvider<Pair<Character, Boolean>> {
    override val values = sequenceOf(
        previewCharacter() to false,
        previewCharacter() to true,
        previewCharacter(name = "Birdperson", status = CharacterStatus.DEAD) to false,
        previewCharacter(name = "Mr. Meeseeks", status = CharacterStatus.UNKNOWN) to false,
        previewCharacter(name = "Abradolf Lincler, o Clone de Nome Muito Longo") to true,
    )
}

@PreviewLightDark
@Composable
private fun CharacterListItemPreview(
    @PreviewParameter(ListItemProvider::class) scenario: Pair<Character, Boolean>,
) {
    val (character, isFavorite) = scenario
    PreviewSurface {
        CharacterListItem(
            character = character,
            isFavorite = isFavorite,
            onClick = {},
            onFavoriteClick = {},
            modifier = Modifier.padding(8.dp),
        )
    }
}

@PreviewFontScale
@Composable
private fun CharacterListItemFontScalePreview() {
    PreviewSurface {
        CharacterListItem(previewCharacter(), isFavorite = true, onClick = {}, onFavoriteClick = {})
    }
}
