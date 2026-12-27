package com.far.rickandmortyexplorer.presentation.theme.viewmodel

import com.far.rickandmortyexplorer.domain.model.ThemeMode
import com.far.rickandmortyexplorer.presentation.base.ViewState

data class ThemeViewState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isPickerOpen: Boolean = false,
) : ViewState
