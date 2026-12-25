package com.far.rickandmortyexplorer.data.remote.datasource

import com.far.rickandmortyexplorer.data.remote.dto.CharacterDto
import com.far.rickandmortyexplorer.data.remote.dto.CharacterPageDto

interface CharacterRemoteDataSource {
    suspend fun getCharacters(page: Int, name: String?, status: String?): CharacterPageDto
    suspend fun getCharacter(id: Int): CharacterDto
}