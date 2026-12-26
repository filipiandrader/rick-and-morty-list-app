package com.far.rickandmortyexplorer.domain.model

data class CharacterFilter(
    val name: String = "",
    val status: CharacterStatus? = null,
)
