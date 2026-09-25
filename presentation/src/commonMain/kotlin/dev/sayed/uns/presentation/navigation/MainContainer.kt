package dev.sayed.uns.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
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
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.screens.home.HomeScreen
import dev.sayed.uns.presentation.screens.library.LibraryScreen
import dev.sayed.uns.presentation.screens.more.MoreScreen
import dev.sayed.uns.presentation.screens.more.MoreViewModel
import dev.sayed.uns.presentation.screens.more.components.LanguageSelectionBottomSheet
import dev.sayed.uns.presentation.screens.more.components.ThemeSelectionBottomSheet
import dev.sayed.uns.presentation.screens.player.PlayerViewModel
import dev.sayed.uns.presentation.screens.player.components.MiniPlayer
import dev.sayed.uns.presentation.screens.search.SearchScreen
import dev.sayed.uns.repository.SettingsRepository
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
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
import uns.presentation.generated.resources.*

@Composable
fun MainContainer(
    rootNavController: NavHostController,
    audioPlayer: AudioPlayer,
    playerViewModel: PlayerViewModel = koinViewModel(),
    moreViewModel: MoreViewModel = koinViewModel()
) {
    val bottomNavController = rememberNavController()
    val playerState by playerViewModel.playerState.collectAsState()
    val moreState by moreViewModel.screenState.collectAsState()
    val settingsRepository: SettingsRepository = koinInject()
    val langCode by settingsRepository.languageFlow.collectAsState(initial = "ar")

    val navItems = listOf(
        Route.Home,
        Route.Search,
        Route.Library,
        Route.More
    )

    val bottomItems = listOf(
        NavItem(
            title = stringResource(uns.presentation.generated.resources.Res.string.nav_home),
            selectedIcon = Res.drawable.ic_home_selected,
            unselectedIcon = Res.drawable.ic_home_not_selected
        ),
        NavItem(
            title = stringResource(uns.presentation.generated.resources.Res.string.nav_search),
            selectedIcon = Res.drawable.ic_search_selected,
            unselectedIcon = Res.drawable.ic_search_not_selected
        ),
        NavItem(
            title = stringResource(uns.presentation.generated.resources.Res.string.nav_library),
            selectedIcon = Res.drawable.ic_library_selected,
            unselectedIcon = Res.drawable.ic_library_not_selected
        ),
        NavItem(
            title = stringResource(uns.presentation.generated.resources.Res.string.nav_more),
            selectedIcon = Res.drawable.ic_more_selected,
            unselectedIcon = Res.drawable.ic_more_not_selected
        )
    )

    val currentBackStack by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = currentBackStack?.destination

    val isBottomBarVisible = navItems.any { route ->
        currentDestination?.hasRoute(route::class) == true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            fullScreen = true,
            isBottomBarVisible = isBottomBarVisible,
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
            key(langCode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Theme.color.surfaces.surface)
                        .padding(paddingValues)
                ) {
                    val isPlayerVisible = playerState.currentTrack != null

                    NavHost(
                        navController = bottomNavController,
                        startDestination = Route.Home,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = if (isPlayerVisible) 80.dp else 0.dp)
                    ) {
                        composable<Route.Home> { HomeScreen(bottomNavController) }
                        composable<Route.Search> { SearchScreen(bottomNavController) }
                        composable<Route.Library> { LibraryScreen(bottomNavController) }
                        composable<Route.More> { 
                            MoreScreen(
                                navController = bottomNavController,
                                viewModel = moreViewModel
                            ) 
                        }
                        composable<Route.ReciterDetail> {
                            dev.sayed.uns.presentation.screens.reciter_detail.ReciterDetailScreen(bottomNavController)
                        }
                        composable<Route.AlbumDetail> {
                            dev.sayed.uns.presentation.screens.album_detail.AlbumDetailScreen(bottomNavController)
                        }
                        composable<Route.PlaylistDetail> {
                            dev.sayed.uns.presentation.screens.playlist_detail.PlaylistDetailScreen(bottomNavController)
                        }
                    }

                    if (isPlayerVisible) {
                        MiniPlayer(
                            state = playerState,
                            isFavorite = false,
                            onFavoriteClick = {},
                            onPlayPause = {
                                if (playerState.status == AudioPlayerStatus.PLAYING) {
                                    audioPlayer.pause()
                                } else {
                                    audioPlayer.resume()
                                }
                            },
                            onClick = {
                                rootNavController.navigate(Route.Player)
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }

        // Root-level Modal Bottom Sheet Overlays
        ThemeSelectionBottomSheet(
            theme = moreState.currentTheme,
            isThemeBottomSheetOpen = moreState.isThemeBottomSheetOpen,
            onConfirmClicked = { moreViewModel.onThemeBottomSheetConfirm(it) },
            onDismiss = { moreViewModel.onThemeBottomSheetDismiss() }
        )
        LanguageSelectionBottomSheet(
            currentLanguage = moreState.currentLanguage,
            isBottomSheetOpen = moreState.isLanguageBottomSheetOpen,
            onConfirmClicked = { moreViewModel.onLanguageBottomSheetConfirm(it) },
            onDismiss = { moreViewModel.onLanguageBottomSheetDismiss() }
        )
    }
}

data class NavItem(
    val title: String,
    val selectedIcon: DrawableResource,
    val unselectedIcon: DrawableResource,
)
