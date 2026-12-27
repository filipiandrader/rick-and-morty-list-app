package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.domain.repository.LayoutPreferenceRepository

class SaveCharacterLayoutUseCaseImpl(
    private val repository: LayoutPreferenceRepository,
) : SaveCharacterLayoutUseCase {

    override fun invoke(layout: CharacterLayout) = repository.saveLayout(layout)
}
