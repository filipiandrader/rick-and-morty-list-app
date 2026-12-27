package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.domain.repository.LayoutPreferenceRepository

class GetCharacterLayoutUseCaseImpl(
    private val repository: LayoutPreferenceRepository,
) : GetCharacterLayoutUseCase {

    override fun invoke(): CharacterLayout = repository.getLayout()
}
