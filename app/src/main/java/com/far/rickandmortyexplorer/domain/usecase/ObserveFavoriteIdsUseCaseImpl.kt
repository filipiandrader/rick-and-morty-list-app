package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class ObserveFavoriteIdsUseCaseImpl(
    private val repository: FavoriteRepository,
) : ObserveFavoriteIdsUseCase {

    override fun invoke(): Flow<Set<Int>> = repository.observeFavoriteIds().distinctUntilChanged()
}