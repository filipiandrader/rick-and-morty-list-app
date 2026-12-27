package com.far.rickandmortyexplorer.domain.repository

import com.far.rickandmortyexplorer.domain.model.CharacterLayout

interface LayoutPreferenceRepository {
    fun getLayout(): CharacterLayout
    fun saveLayout(layout: CharacterLayout)
}
