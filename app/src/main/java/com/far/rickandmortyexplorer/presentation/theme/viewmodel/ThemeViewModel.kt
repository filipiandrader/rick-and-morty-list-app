package com.far.rickandmortyexplorer.presentation.theme.viewmodel

import androidx.lifecycle.viewModelScope
import com.far.rickandmortyexplorer.domain.usecase.GetThemeModeUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveThemeModeUseCase
import com.far.rickandmortyexplorer.domain.usecase.SaveThemeModeUseCase
import com.far.rickandmortyexplorer.presentation.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class ThemeViewModel(
    getThemeMode: GetThemeModeUseCase,
    private val observeThemeMode: ObserveThemeModeUseCase,
    private val saveThemeMode: SaveThemeModeUseCase,
) : BaseViewModel<ThemeViewState, ThemeViewIntent, ThemeViewEvent>(
    // já começa com o valor salvo para o app não piscar no tema errado
    initialState = ThemeViewState(themeMode = getThemeMode())
) {

    private var observeJob: Job? = null

    override fun onIntent(intent: ThemeViewIntent) {
        when (intent) {
            ThemeViewIntent.ObserveTheme -> observeTheme()
            ThemeViewIntent.OpenPicker -> setState { copy(isPickerOpen = true) }
            ThemeViewIntent.DismissPicker -> setState { copy(isPickerOpen = false) }
            is ThemeViewIntent.ConfirmTheme -> {
                saveThemeMode(intent.mode)
                setState { copy(themeMode = intent.mode, isPickerOpen = false) }
            }
        }
    }

    private fun observeTheme() {
        if (observeJob?.isActive == true) return
        observeJob = observeThemeMode()
            .onEach { mode -> setState { copy(themeMode = mode) } }
            .launchIn(viewModelScope)
    }
}
