package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.ThemeMode

interface SaveThemeModeUseCase {
    operator fun invoke(mode: ThemeMode)
}
