package com.far.rickandmortyexplorer.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
data object CharacterListDestination

@Serializable
data class CharacterDetailDestination(val characterId: Int)

@Serializable
data object FavoritesDestination