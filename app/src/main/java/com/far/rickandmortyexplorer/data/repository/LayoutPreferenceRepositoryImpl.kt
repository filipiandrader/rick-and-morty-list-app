package com.far.rickandmortyexplorer.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.domain.repository.LayoutPreferenceRepository

class LayoutPreferenceRepositoryImpl(
    private val preferences: SharedPreferences,
) : LayoutPreferenceRepository {

    override fun getLayout(): CharacterLayout {
        val saved = preferences.getString(KEY_LAYOUT, null)
        return CharacterLayout.entries.firstOrNull { it.name == saved } ?: CharacterLayout.GRID
    }

    override fun saveLayout(layout: CharacterLayout) {
        preferences.edit { putString(KEY_LAYOUT, layout.name) }
    }

    private companion object {
        const val KEY_LAYOUT = "character_layout"
    }
}
