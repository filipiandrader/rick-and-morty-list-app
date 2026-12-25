package com.far.rickandmortyexplorer.data.remote.api

import com.far.rickandmortyexplorer.data.remote.dto.CharacterDto
import com.far.rickandmortyexplorer.data.remote.dto.CharacterPageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {
    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("name") name: String?,
        @Query("status") status: String?,
    ): CharacterPageDto

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto
}