package com.far.rickandmortyexplorer.data.repository

import com.far.rickandmortyexplorer.data.local.datasource.CharacterLocalDataSource
import com.far.rickandmortyexplorer.data.mapper.toApiValue
import com.far.rickandmortyexplorer.data.mapper.toDomain
import com.far.rickandmortyexplorer.data.mapper.toEntity
import com.far.rickandmortyexplorer.data.remote.datasource.CharacterRemoteDataSource
import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterFilter
import com.far.rickandmortyexplorer.domain.model.CharacterPage
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.repository.CharacterRepository

class CharacterRepositoryImpl(
    private val remoteDataSource: CharacterRemoteDataSource,
    private val localDataSource: CharacterLocalDataSource,
) : CharacterRepository {

    override suspend fun getCharacters(page: Int, filter: CharacterFilter): Outcome<CharacterPage> {
        val remote = safeCall { fetchPage(page, filter) }
        if (page != FIRST_PAGE) return remote
        return remote.orCacheWhenOffline { cachedPage(filter) }
    }

    override suspend fun getCharacter(id: Int): Outcome<Character> =
        safeCall { fetchCharacter(id) }
            .orCacheWhenOffline { localDataSource.getCharacter(id)?.toDomain() }

    private suspend fun fetchPage(page: Int, filter: CharacterFilter): CharacterPage {
        val response = remoteDataSource.getCharacters(
            page = page,
            name = filter.name.ifEmpty { null },
            status = filter.status?.toApiValue(),
        )
        val characters = response.results?.map { it.toDomain() }.orEmpty()
        localDataSource.saveCharacters(characters.map { it.toEntity() })
        return CharacterPage(
            characters = characters,
            nextPage = if (response.info?.next != null) page + 1 else null,
        )
    }

    private suspend fun fetchCharacter(id: Int): Character {
        val character = remoteDataSource.getCharacter(id).toDomain()
        localDataSource.saveCharacters(listOf(character.toEntity()))
        return character
    }

    private suspend fun cachedPage(filter: CharacterFilter): CharacterPage? =
        localDataSource.searchCharacters(name = filter.name, status = filter.status?.name)
            .takeIf { it.isNotEmpty() }
            ?.let { cached ->
                CharacterPage(
                    characters = cached.map { it.toDomain() },
                    nextPage = null,
                    isFromCache = true,
                )
            }

    private suspend fun <T : Any> Outcome<T>.orCacheWhenOffline(readCache: suspend () -> T?): Outcome<T> {
        if (this != Outcome.Failure(AppError.NO_CONNECTION)) return this
        val cached = safeCall { readCache() }
        return if (cached is Outcome.Success) cached.data?.let { Outcome.Success(it) }
            ?: this else this
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}