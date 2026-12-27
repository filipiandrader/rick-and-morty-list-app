package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterGender
import com.far.rickandmortyexplorer.domain.model.CharacterStatus

internal fun character(id: Int = 1, name: String = "Rick Sanchez") = Character(
    id = id,
    name = name,
    status = CharacterStatus.ALIVE,
    species = "Human",
    type = null,
    gender = CharacterGender.MALE,
    origin = null,
    location = null,
    imageUrl = "",
    episodeCount = 1,
)
