package com.far.rickandmortyexplorer.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CharacterPageDto(
    @SerialName("info") val info: PageInfoDto? = null,
    @SerialName("results") val results: List<CharacterDto>? = null,
)

@Serializable
data class PageInfoDto(
    @SerialName("next") val next: String? = null,
)

@Serializable
data class CharacterDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("species") val species: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("gender") val gender: String? = null,
    @SerialName("origin") val origin: PlaceDto? = null,
    @SerialName("location") val location: PlaceDto? = null,
    @SerialName("image") val image: String? = null,
    @SerialName("episode") val episodes: List<String> = emptyList(),
)

@Serializable
data class PlaceDto(
    @SerialName("name") val name: String? = null,
)
