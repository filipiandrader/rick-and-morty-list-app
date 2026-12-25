package com.far.rickandmortyexplorer.data.remote.datasource

import com.far.rickandmortyexplorer.data.remote.api.RickAndMortyApi
import com.far.rickandmortyexplorer.data.remote.dto.CharacterPageDto
import com.far.rickandmortyexplorer.data.remote.dto.PageInfoDto
import retrofit2.HttpException
import java.net.HttpURLConnection.HTTP_NOT_FOUND

class CharacterRemoteDataSourceImpl(private val api: RickAndMortyApi) : CharacterRemoteDataSource {

    override suspend fun getCharacters(page: Int, name: String?, status: String?) =
        try {
            api.getCharacters(page = page, name = name, status = status)
        } catch (exception: HttpException) {
            // a API responde 404 quando a busca não encontra ninguém
            if (exception.code() == HTTP_NOT_FOUND) EMPTY_PAGE else throw exception
        }

    override suspend fun getCharacter(id: Int) = api.getCharacter(id)

    private companion object {
        val EMPTY_PAGE = CharacterPageDto(info = PageInfoDto(next = null), results = emptyList())
    }
}