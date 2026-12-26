package com.far.rickandmortyexplorer.domain.usecase

import kotlinx.coroutines.flow.Flow

interface ObserveFavoriteIdsUseCase {
    operator fun invoke(): Flow<Set<Int>>
}