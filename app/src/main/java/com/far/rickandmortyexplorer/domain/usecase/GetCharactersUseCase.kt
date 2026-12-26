package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.CharacterFilter
import com.far.rickandmortyexplorer.domain.model.CharacterPage
import com.far.rickandmortyexplorer.domain.model.Outcome

interface GetCharactersUseCase {
    suspend operator fun invoke(page: Int, filter: CharacterFilter): Outcome<CharacterPage>
}