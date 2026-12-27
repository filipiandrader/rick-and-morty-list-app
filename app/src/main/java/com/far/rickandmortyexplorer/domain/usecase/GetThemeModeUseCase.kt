package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.ThemeMode

interface GetThemeModeUseCase {
    operator fun invoke(): ThemeMode
}
