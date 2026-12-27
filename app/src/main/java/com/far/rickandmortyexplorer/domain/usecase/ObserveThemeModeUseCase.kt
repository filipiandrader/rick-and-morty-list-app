package com.far.rickandmortyexplorer.domain.usecase

import com.far.rickandmortyexplorer.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface ObserveThemeModeUseCase {
    operator fun invoke(): Flow<ThemeMode>
}
