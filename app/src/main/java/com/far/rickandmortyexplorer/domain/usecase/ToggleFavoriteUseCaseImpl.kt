package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.repository.FavoriteRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ToggleFavoriteUseCaseImpl(
    private val repository: FavoriteRepository,
) : ToggleFavoriteUseCase {

    // evita que dois toques rápidos leiam o mesmo valor
    private val mutex = Mutex()

    override suspend fun invoke(characterId: Int) = mutex.withLock {
        when (val isFavorite = repository.isFavorite(characterId)) {
            is Outcome.Failure -> isFavorite
            is Outcome.Success ->
                if (isFavorite.data) {
                    repository.removeFavorite(characterId)
                } else {
                    repository.addFavorite(characterId)
                }
        }
    }
}