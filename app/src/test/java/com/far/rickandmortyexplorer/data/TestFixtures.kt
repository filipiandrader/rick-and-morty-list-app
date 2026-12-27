package com.far.rickandmortyexplorer.data

import com.far.rickandmortyexplorer.data.local.entity.CharacterEntity
import com.far.rickandmortyexplorer.data.remote.dto.CharacterDto
import com.far.rickandmortyexplorer.data.remote.dto.PlaceDto
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterGender
import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

internal fun characterDto(id: Int = 1) = CharacterDto(
    id = id,
    name = "Rick Sanchez",
    status = "Alive",
    species = "Human",
    type = "",
    gender = "Male",
    origin = PlaceDto("Earth (C-137)"),
    location = PlaceDto("Citadel of Ricks"),
    image = "https://example.test/1.png",
    episodes = listOf("e1", "e2"),
)

internal fun character(id: Int = 1) = Character(
    id = id,
    name = "Rick Sanchez",
    status = CharacterStatus.ALIVE,
    species = "Human",
    type = null,
    gender = CharacterGender.MALE,
    origin = "Earth (C-137)",
    location = "Citadel of Ricks",
    imageUrl = "https://example.test/1.png",
    episodeCount = 2,
)

internal fun characterEntity(id: Int = 1) = CharacterEntity(
    id = id,
    name = "Rick Sanchez",
    status = "ALIVE",
    species = "Human",
    type = null,
    gender = "MALE",
    origin = "Earth (C-137)",
    location = "Citadel of Ricks",
    imageUrl = "https://example.test/1.png",
    episodeCount = 2,
)

internal fun httpException(code: Int) =
    HttpException(Response.error<Any>(code, "".toResponseBody()))
