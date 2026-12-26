package com.far.rickandmortyexplorer.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.far.rickandmortyexplorer.presentation.list.ui.CharacterListRoute

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val openCharacter: (Int) -> Unit = { id ->
        navController.navigate(CharacterDetailDestination(id)) { launchSingleTop = true }
    }

    NavHost(navController = navController, startDestination = CharacterListDestination) {
        composable<CharacterListDestination> {
            CharacterListRoute(
                onOpenCharacter = openCharacter,
                onOpenFavorites = {
                    navController.navigate(FavoritesDestination) { launchSingleTop = true }
                },
            )
        }
        composable<CharacterDetailDestination> { entry ->
            // TODO
        }
        composable<FavoritesDestination> {
            // TODO
        }
    }
}