package com.far.rickandmortyexplorer.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B6B45),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA6F4C2),
    onPrimaryContainer = Color(0xFF002111),
    secondary = Color(0xFF256569),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFBCEBEE),
    onSecondaryContainer = Color(0xFF002022),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AD7A7),
    onPrimary = Color(0xFF003921),
    primaryContainer = Color(0xFF005231),
    onPrimaryContainer = Color(0xFFA6F4C2),
    secondary = Color(0xFFA0CFD2),
    onSecondary = Color(0xFF00373A),
    secondaryContainer = Color(0xFF064D51),
    onSecondaryContainer = Color(0xFFBCEBEE),
)

@Composable
fun RickAndMortyExplorerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}