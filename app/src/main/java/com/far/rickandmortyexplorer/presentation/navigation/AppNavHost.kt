package com.far.rickandmortyexplorer.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.far.rickandmortyexplorer.presentation.detail.ui.CharacterDetailRoute
import com.far.rickandmortyexplorer.presentation.favorites.ui.FavoritesRoute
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
            CharacterDetailRoute(
                characterId = entry.toRoute<CharacterDetailDestination>().characterId,
                onBack = { navController.popBackStack<CharacterDetailDestination>(inclusive = true) },
            )
        }
        composable<FavoritesDestination> {
            FavoritesRoute(
                onBack = { navController.popBackStack<FavoritesDestination>(inclusive = true) },
                onOpenCharacter = openCharacter,
            )
        }
    }
}