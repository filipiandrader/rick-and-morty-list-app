package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.repository.CharacterRepository

class GetCharacterDetailUseCaseImpl(
    private val repository: CharacterRepository,
) : GetCharacterDetailUseCase {

    override suspend fun invoke(characterId: Int) = if (characterId < 1) {
        Outcome.Failure(AppError.NOT_FOUND)
    } else {
        repository.getCharacter(characterId)
    }
}