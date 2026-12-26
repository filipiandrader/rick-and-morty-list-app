package com.far.rickandmortyexplorer.data.mapper

import com.far.rickandmortyexplorer.data.remote.dto.CharacterDto
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterGender
import com.far.rickandmortyexplorer.domain.model.CharacterStatus

private const val API_UNKNOWN = "unknown"

fun CharacterDto.toDomain() = Character(
    id = id ?: -1,
    name = name.orEmpty(),
    status = status.orEmpty().toEnumOr(CharacterStatus.UNKNOWN),
    species = species.orEmpty(),
    type = type.orEmpty().ifBlank { null },
    gender = gender.orEmpty().toEnumOr(CharacterGender.UNKNOWN),
    origin = origin?.name.orEmpty().nullIfUnknown(),
    location = location?.name.orEmpty().nullIfUnknown(),
    imageUrl = image.orEmpty(),
    episodeCount = episodes.size,
)

fun CharacterStatus.toApiValue(): String = name.lowercase()

private inline fun <reified T : Enum<T>> String.toEnumOr(default: T): T =
    enumValues<T>().firstOrNull { it.name.equals(this, ignoreCase = true) } ?: default

private fun String.nullIfUnknown(): String? =
    takeUnless { it.isBlank() || it.equals(API_UNKNOWN, ignoreCase = true) }
