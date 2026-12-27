package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.CharacterLayout

interface SaveCharacterLayoutUseCase {
    operator fun invoke(layout: CharacterLayout)
}
