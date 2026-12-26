package com.far.rickandmortyexplorer.presentation.component

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterGender
import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import com.far.rickandmortyexplorer.presentation.theme.RickAndMortyExplorerTheme

/** Tema, fundo e imagem falsa (o preview não acessa a rede). */
@OptIn(ExperimentalCoilApi::class)
@Composable
internal fun PreviewSurface(content: @Composable () -> Unit) {
    val imageHandler = AsyncImagePreviewHandler { ColorImage(Color(0xFF9AA5B1).toArgb()) }
    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides imageHandler) {
        RickAndMortyExplorerTheme {
            Surface(content = content)
        }
    }
}

internal fun previewCharacter(
    id: Int = 1,
    name: String = "Rick Sanchez",
    status: CharacterStatus = CharacterStatus.ALIVE,
) = Character(
    id = id,
    name = name,
    status = status,
    species = "Human",
    type = null,
    gender = CharacterGender.MALE,
    origin = "Earth (C-137)",
    location = "Citadel of Ricks",
    imageUrl = "",
    episodeCount = 51,
)

internal val previewCharacters = listOf(
    previewCharacter(),
    previewCharacter(id = 2, name = "Birdperson", status = CharacterStatus.DEAD),
    previewCharacter(id = 3, name = "Mr. Meeseeks", status = CharacterStatus.UNKNOWN),
    previewCharacter(id = 4, name = "Morty Smith"),
)
