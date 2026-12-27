package com.far.rickandmortyexplorer.presentation.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.far.rickandmortyexplorer.R

@Composable
fun FavoriteButton(
    characterName: String,
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = stringResource(
        if (isFavorite) R.string.favorite_state_on else R.string.favorite_state_off
    )
    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { onToggle() },
        // sem isso o TalkBack diria apenas "marcado" ou "não marcado"
        modifier = modifier.semantics { stateDescription = state },
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = stringResource(R.string.favorite_character, characterName),
        )
    }
}

private class FavoriteProvider : PreviewParameterProvider<Boolean> {
    override val values = sequenceOf(false, true)
}

@PreviewLightDark
@Composable
private fun FavoriteButtonPreview(@PreviewParameter(FavoriteProvider::class) isFavorite: Boolean) {
    PreviewSurface {
        FavoriteButton(characterName = "Rick Sanchez", isFavorite = isFavorite, onToggle = {})
    }
}
