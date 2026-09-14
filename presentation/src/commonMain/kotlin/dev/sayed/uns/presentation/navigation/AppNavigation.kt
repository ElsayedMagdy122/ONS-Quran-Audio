package dev.sayed.uns.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.sayed.uns.designsystem.components.BottomNavigation
import dev.sayed.uns.designsystem.components.BottomNavigationItem
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.components.MiniPlayer
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.home.HomeScreen
import org.jetbrains.compose.resources.DrawableResource
import org.koin.compose.koinInject
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.ic_home_not_selected
import uns.designsystem.generated.resources.ic_home_selected
import uns.designsystem.generated.resources.ic_library_not_selected
import uns.designsystem.generated.resources.ic_library_selected
import uns.designsystem.generated.resources.ic_more_not_selected
import uns.designsystem.generated.resources.ic_more_selected
import uns.designsystem.generated.resources.ic_search_not_selected
import uns.designsystem.generated.resources.ic_search_selected

data class NavItem(
    val title: String,
    val selectedIcon: DrawableResource,
    val unselectedIcon: DrawableResource,
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val audioPlayer: AudioPlayer = koinInject()

    val startDestination = Route.AppRoute

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<Route.AppRoute> {
            MainContainer(
                rootNavController = navController,
                audioPlayer = audioPlayer
            )
        }
    }
}

@Composable
fun MainContainer(
    rootNavController: NavHostController,
    audioPlayer: AudioPlayer,
    modifier: Modifier = Modifier
) {
    val bottomNavController = rememberNavController()
    val playerState by audioPlayer.playerState.collectAsState()

    val navItems = listOf(
        Route.Home,
        Route.Search,
        Route.Library,
        Route.More
    )

    val bottomItems = listOf(
        NavItem(
            title = "Home",
            selectedIcon = Res.drawable.ic_home_selected,
            unselectedIcon = Res.drawable.ic_home_not_selected
        ),
        NavItem(
            title = "Search",
            selectedIcon = Res.drawable.ic_search_selected,
            unselectedIcon = Res.drawable.ic_search_not_selected
        ),
        NavItem(
            title = "Library",
            selectedIcon = Res.drawable.ic_library_selected,
            unselectedIcon = Res.drawable.ic_library_not_selected
        ),
        NavItem(
            title = "More",
            selectedIcon = Res.drawable.ic_more_selected,
            unselectedIcon = Res.drawable.ic_more_not_selected
        )
    )

    val currentBackStack by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = currentBackStack?.destination

    UNSTheme(isDarkTheme = true) {
        Scaffold(
            bottomBar = {
                BottomNavigation {
                    bottomItems.forEachIndexed { index, item ->
                        val route = navItems[index]
                        val isSelected = currentDestination?.hasRoute(route::class) == true

                        BottomNavigationItem(
                            selected = isSelected,
                            onClick = {
                                bottomNavController.navigate(route) {
                                    popUpTo(bottomNavController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            unColoredIcon = item.unselectedIcon,
                            coloredIcon = item.selectedIcon,
                            label = item.title
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Theme.color.surfaces.surface)
                    .padding(paddingValues)
            ) {
                val isPlayerVisible = playerState.currentSource != null
                
                NavHost(
                    navController = bottomNavController,
                    startDestination = Route.Home,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = if (isPlayerVisible) 80.dp else 0.dp)
                ) {
                    composable<Route.Home> { HomeScreen(rootNavController) }
                    composable<Route.Search> { SearchScreen(rootNavController) }
                    composable<Route.Library> { LibraryScreen(rootNavController) }
                    composable<Route.More> { MoreScreen(rootNavController) }
                }

                if (isPlayerVisible) {
                    MiniPlayer(
                        state = playerState,
                        onPlayPause = {
                            if (playerState.status == AudioPlayerStatus.PLAYING) {
                                audioPlayer.pause()
                            } else {
                                audioPlayer.resume()
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
