package com.far.rickandmortyexplorer.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
fun CharacterCard(
    character: Character,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Box {
            Column(
                Modifier.clickable(
                    onClickLabel = stringResource(R.string.action_open_details),
                    onClick = onClick,
                ),
            ) {
                AsyncImage(
                    model = character.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(character.name, style = MaterialTheme.typography.titleMedium)
                    StatusLabel(character.status)
                }
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            ) {
                FavoriteButton(
                    characterName = character.name,
                    isFavorite = isFavorite,
                    onToggle = onFavoriteClick,
                )
            }
        }
    }
}

private data class CardScenario(val character: Character, val isFavorite: Boolean)

private class CardProvider : PreviewParameterProvider<CardScenario> {
    override val values = sequenceOf(
        CardScenario(previewCharacter(), isFavorite = false),
        CardScenario(previewCharacter(), isFavorite = true),
        CardScenario(previewCharacter(name = "Birdperson", status = CharacterStatus.DEAD), false),
        CardScenario(previewCharacter(name = "Mr. Meeseeks", status = CharacterStatus.UNKNOWN), false),
        CardScenario(previewCharacter(name = "Abradolf Lincler, o Clone de Nome Muito Longo"), true),
    )
}

@PreviewLightDark
@Composable
private fun CharacterCardPreview(@PreviewParameter(CardProvider::class) scenario: CardScenario) {
    PreviewSurface {
        CharacterCard(
            character = scenario.character,
            isFavorite = scenario.isFavorite,
            onClick = {},
            onFavoriteClick = {},
            modifier = Modifier
                .width(180.dp)
                .padding(8.dp),
        )
    }
}

@PreviewFontScale
@Composable
private fun CharacterCardFontScalePreview() {
    PreviewSurface {
        CharacterCard(previewCharacter(), isFavorite = true, onClick = {}, onFavoriteClick = {})
    }
}
