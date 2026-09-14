package dev.sayed.uns.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.sayed.uns.designsystem.theme.Theme

import androidx.navigation.NavController

@Composable
fun SearchScreen(navController: NavController) {
    PlaceholderScreen("Search")
}

@Composable
fun LibraryScreen(navController: NavController) {
    PlaceholderScreen("Library")
}

@Composable
fun MoreScreen(navController: NavController) {
    PlaceholderScreen("More")
}

@Composable
fun PlaceholderScreen(name: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = name, color = Theme.color.surfaces.onSurface)
    }
}
