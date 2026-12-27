package com.far.rickandmortyexplorer.presentation.theme.viewmodel

import com.far.rickandmortyexplorer.domain.model.ThemeMode
import com.far.rickandmortyexplorer.presentation.base.ViewIntent

sealed interface ThemeViewIntent : ViewIntent {
    data object ObserveTheme : ThemeViewIntent
    data object OpenPicker : ThemeViewIntent
    data object DismissPicker : ThemeViewIntent
    data class ConfirmTheme(val mode: ThemeMode) : ThemeViewIntent
}
