package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.CharacterLayout

interface GetCharacterLayoutUseCase {
    operator fun invoke(): CharacterLayout
}
