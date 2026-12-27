package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.ThemeMode
import com.far.rickandmortyexplorer.domain.repository.ThemePreferenceRepository

class SaveThemeModeUseCaseImpl(
    private val repository: ThemePreferenceRepository,
) : SaveThemeModeUseCase {

    override fun invoke(mode: ThemeMode) = repository.saveThemeMode(mode)
}
