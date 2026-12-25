package com.far.rickandmortyexplorer.data.local.datasource

import com.far.rickandmortyexplorer.data.local.entity.CharacterEntity

interface CharacterLocalDataSource {
    suspend fun saveCharacters(characters: List<CharacterEntity>)
    suspend fun searchCharacters(name: String, status: String?): List<CharacterEntity>
    suspend fun getCharacter(id: Int): CharacterEntity?
}