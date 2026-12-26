package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.repository.FavoriteRepository

class ObserveFavoritesUseCaseImpl(
    private val repository: FavoriteRepository,
) : ObserveFavoritesUseCase {

    override fun invoke() = repository.observeFavorites()
}