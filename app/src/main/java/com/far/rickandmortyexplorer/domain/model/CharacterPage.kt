package com.far.rickandmortyexplorer.domain.model

data class CharacterPage(
    val characters: List<Character>,
    val nextPage: Int?,
    val isFromCache: Boolean = false,
)
