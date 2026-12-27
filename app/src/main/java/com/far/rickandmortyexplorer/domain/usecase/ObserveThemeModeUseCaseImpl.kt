package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.ThemeMode
import com.far.rickandmortyexplorer.domain.repository.ThemePreferenceRepository
import kotlinx.coroutines.flow.Flow

class ObserveThemeModeUseCaseImpl(
    private val repository: ThemePreferenceRepository,
) : ObserveThemeModeUseCase {

    override fun invoke(): Flow<ThemeMode> = repository.observeThemeMode()
}
