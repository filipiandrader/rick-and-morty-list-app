package com.far.rickandmortyexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.far.rickandmortyexplorer.presentation.navigation.AppNavHost
import com.far.rickandmortyexplorer.presentation.theme.RickAndMortyExplorerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RickAndMortyExplorerTheme {
                AppNavHost()
            }
        }
    }
}
