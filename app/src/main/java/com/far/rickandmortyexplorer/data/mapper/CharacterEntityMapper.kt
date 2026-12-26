package com.far.rickandmortyexplorer.data.mapper

import com.far.rickandmortyexplorer.data.local.entity.CharacterEntity
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterGender
import com.far.rickandmortyexplorer.domain.model.CharacterStatus

fun CharacterEntity.toDomain() = Character(
    id = id,
    name = name,
    status = CharacterStatus.valueOf(status),
    species = species,
    type = type,
    gender = CharacterGender.valueOf(gender),
    origin = origin,
    location = location,
    imageUrl = imageUrl,
    episodeCount = episodeCount,
)

fun Character.toEntity() = CharacterEntity(
    id = id,
    name = name,
    status = status.name,
    species = species,
    type = type,
    gender = gender.name,
    origin = origin,
    location = location,
    imageUrl = imageUrl,
    episodeCount = episodeCount,
)
