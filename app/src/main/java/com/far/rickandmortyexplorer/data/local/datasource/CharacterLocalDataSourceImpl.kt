package com.far.rickandmortyexplorer.data.local.datasource

import com.far.rickandmortyexplorer.data.local.database.CharacterDao
import com.far.rickandmortyexplorer.data.local.entity.CharacterEntity

class CharacterLocalDataSourceImpl(
    private val characterDao: CharacterDao,
) : CharacterLocalDataSource {

    override suspend fun saveCharacters(characters: List<CharacterEntity>) =
        characterDao.upsertAll(characters)

    override suspend fun searchCharacters(name: String, status: String?): List<CharacterEntity> =
        characterDao.search(name = name, status = status)

    override suspend fun getCharacter(id: Int): CharacterEntity? = characterDao.findById(id)
}