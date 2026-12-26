package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.Outcome

interface ToggleFavoriteUseCase {
    suspend operator fun invoke(characterId: Int): Outcome<Unit>
}