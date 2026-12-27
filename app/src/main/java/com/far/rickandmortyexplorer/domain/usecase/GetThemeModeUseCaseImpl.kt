package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.ThemeMode
import com.far.rickandmortyexplorer.domain.repository.ThemePreferenceRepository

class GetThemeModeUseCaseImpl(
    private val repository: ThemePreferenceRepository,
) : GetThemeModeUseCase {

    override fun invoke(): ThemeMode = repository.getThemeMode()
}
