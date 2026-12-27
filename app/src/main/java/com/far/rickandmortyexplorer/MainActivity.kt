package com.far.rickandmortyexplorer

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.far.rickandmortyexplorer.domain.model.ThemeMode
import com.far.rickandmortyexplorer.presentation.navigation.AppNavHost
import com.far.rickandmortyexplorer.presentation.theme.RickAndMortyExplorerTheme
import com.far.rickandmortyexplorer.presentation.theme.viewmodel.ThemeViewIntent
import com.far.rickandmortyexplorer.presentation.theme.viewmodel.ThemeViewModel
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: ThemeViewModel = koinViewModel()
            val themeState by themeViewModel.state.collectAsStateWithLifecycle()

            LifecycleEventEffect(Lifecycle.Event.ON_START) {
                themeViewModel.onIntent(ThemeViewIntent.ObserveTheme)
            }

            val darkTheme = when (themeState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // os ícones das barras do sistema seguem o tema do app, não o do aparelho
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme },
                )
                onDispose {}
            }

            RickAndMortyExplorerTheme(darkTheme = darkTheme) {
                // fundo do tema também durante as transições de tela
                Surface(Modifier.fillMaxSize()) {
                    AppNavHost()
                }
            }
        }
    }

    private companion object {
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
