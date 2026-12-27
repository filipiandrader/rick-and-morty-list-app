package com.far.rickandmortyexplorer.presentation.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.far.rickandmortyexplorer.R
import com.far.rickandmortyexplorer.domain.model.CharacterLayout

// o ícone mostra o modo para o qual o toque vai mudar
@Composable
fun LayoutToggle(layout: CharacterLayout, onToggle: () -> Unit) {
    IconButton(onClick = onToggle) {
        when (layout) {
            CharacterLayout.GRID -> Icon(
                Icons.AutoMirrored.Filled.List,
                contentDescription = stringResource(R.string.list_show_as_list),
            )

            CharacterLayout.LIST -> Icon(
                painterResource(R.drawable.ic_grid_view),
                contentDescription = stringResource(R.string.list_show_as_grid),
            )
        }
    }
}

private class LayoutToggleProvider : PreviewParameterProvider<CharacterLayout> {
    override val values = CharacterLayout.entries.asSequence()
}

@PreviewLightDark
@Composable
private fun LayoutTogglePreview(
    @PreviewParameter(LayoutToggleProvider::class) layout: CharacterLayout,
) {
    PreviewSurface {
        LayoutToggle(layout = layout, onToggle = {})
    }
}
