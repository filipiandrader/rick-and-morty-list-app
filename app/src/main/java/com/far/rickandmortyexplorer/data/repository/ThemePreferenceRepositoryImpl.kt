package com.far.rickandmortyexplorer.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.far.rickandmortyexplorer.domain.model.ThemeMode
import com.far.rickandmortyexplorer.domain.repository.ThemePreferenceRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class ThemePreferenceRepositoryImpl(
    private val preferences: SharedPreferences,
) : ThemePreferenceRepository {

    override fun getThemeMode(): ThemeMode {
        val saved = preferences.getString(KEY_THEME, null)
        return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
    }

    override fun observeThemeMode(): Flow<ThemeMode> = callbackFlow {
        // o SharedPreferences guarda o listener por referência fraca; o awaitClose o mantém vivo
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(getThemeMode())
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(getThemeMode())
        awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }.distinctUntilChanged()

    override fun saveThemeMode(mode: ThemeMode) {
        preferences.edit { putString(KEY_THEME, mode.name) }
    }

    private companion object {
        const val KEY_THEME = "theme_mode"
    }
}
