package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.CharacterFilter
import com.far.rickandmortyexplorer.domain.model.map
import com.far.rickandmortyexplorer.domain.repository.CharacterRepository

class GetCharactersUseCaseImpl(
    private val repository: CharacterRepository,
) : GetCharactersUseCase {

    override suspend fun invoke(page: Int, filter: CharacterFilter) = repository.getCharacters(
        page = page,
        filter = filter.copy(name = filter.name.normalizeSpaces())
    ).map { result -> result.copy(characters = result.characters.distinctBy { it.id }) }

    private fun String.normalizeSpaces(): String = trim().replace(MULTIPLE_SPACES, " ")

    private companion object {
        val MULTIPLE_SPACES = Regex("\\s+")
    }
}