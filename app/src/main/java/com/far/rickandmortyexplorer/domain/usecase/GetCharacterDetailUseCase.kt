package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.Outcome

interface GetCharacterDetailUseCase {
    suspend operator fun invoke(characterId: Int): Outcome<Character>
}