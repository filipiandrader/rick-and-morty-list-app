package com.far.rickandmortyexplorer.domain.repository

import com.far.rickandmortyexplorer.domain.model.CharacterFilter
import com.far.rickandmortyexplorer.domain.model.CharacterPage
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.Outcome

interface CharacterRepository {
    suspend fun getCharacters(page: Int, filter: CharacterFilter): Outcome<CharacterPage>
    suspend fun getCharacter(id: Int): Outcome<Character>
}