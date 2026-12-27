package com.far.rickandmortyexplorer.domain.repository

import com.far.rickandmortyexplorer.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface ThemePreferenceRepository {
    fun getThemeMode(): ThemeMode
    fun observeThemeMode(): Flow<ThemeMode>
    fun saveThemeMode(mode: ThemeMode)
}
