package dev.sayed.uns.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import dev.sayed.uns.designsystem.components.Snackbar
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioPlayerStatus
import dev.sayed.uns.presentation.components.LocalTrackOptionsViewModel
import dev.sayed.uns.presentation.components.PlaylistSelectionBottomSheet
import dev.sayed.uns.presentation.components.TrackOptionsBottomSheet
import dev.sayed.uns.presentation.components.TrackOptionsUiEffect
import dev.sayed.uns.presentation.components.TrackOptionsViewModel
import dev.sayed.uns.presentation.screens.home.HomeScreen
import dev.sayed.uns.presentation.screens.library.LibraryScreen
import dev.sayed.uns.presentation.screens.more.MoreScreen
import dev.sayed.uns.presentation.screens.more.MoreViewModel
import dev.sayed.uns.presentation.screens.more.components.LanguageSelectionBottomSheet
import dev.sayed.uns.presentation.screens.more.components.ThemeSelectionBottomSheet
import dev.sayed.uns.presentation.screens.player.PlayerUiEffect
import dev.sayed.uns.presentation.screens.player.PlayerViewModel
import dev.sayed.uns.presentation.screens.player.components.MiniPlayer
import dev.sayed.uns.presentation.screens.search.SearchScreen
import dev.sayed.uns.presentation.donation.DonationBottomSheet
import dev.sayed.uns.presentation.donation.DonationViewModel
import dev.sayed.uns.presentation.screens.subscription.SubscriptionBottomSheet
import dev.sayed.uns.presentation.screens.subscription.SubscriptionPaywallReason
import dev.sayed.uns.presentation.screens.subscription.SubscriptionViewModel
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.repository.SettingsRepository
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.ic_home_not_selected
import uns.designsystem.generated.resources.ic_home_selected
import uns.designsystem.generated.resources.ic_library_not_selected
import uns.designsystem.generated.resources.ic_library_selected
import uns.designsystem.generated.resources.ic_more_not_selected
import uns.designsystem.generated.resources.ic_more_selected
import uns.designsystem.generated.resources.ic_search_not_selected
import uns.designsystem.generated.resources.ic_search_selected
import uns.presentation.generated.resources.nav_home
import uns.presentation.generated.resources.nav_library
import uns.presentation.generated.resources.nav_more
import uns.presentation.generated.resources.nav_search

@Composable
fun MainContainer(
    rootNavController: NavHostController,
    audioPlayer: AudioPlayer,
    playerViewModel: PlayerViewModel = koinViewModel(),
    moreViewModel: MoreViewModel = koinViewModel(),
    trackOptionsViewModel: TrackOptionsViewModel = koinViewModel()
) {
    val bottomNavController = rememberNavController()
    val playerState by playerViewModel.playerState.collectAsState()
    val moreState by moreViewModel.screenState.collectAsState()
    val trackOptionsState by trackOptionsViewModel.screenState.collectAsState()
    val settingsRepository: SettingsRepository = koinInject()
    val langCode by settingsRepository.languageFlow.collectAsState(initial = "ar")

    val isPlayerVisible = playerState.currentTrack != null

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

    CompositionLocalProvider(LocalTrackOptionsViewModel provides trackOptionsViewModel) {
        var snackbarMessage by remember { mutableStateOf<String?>(null) }
        var isTrackOptionsPaywallOpen by remember { mutableStateOf(false) }
        var trackOptionsPaywallReason by remember { mutableStateOf(SubscriptionPaywallReason.GENERAL) }

        CollectEffect(trackOptionsViewModel.effect) { effect ->
            when (effect) {
                is TrackOptionsUiEffect.ShowSnackbar -> snackbarMessage = effect.message
                is TrackOptionsUiEffect.OpenSubscriptionPaywall -> {
                    trackOptionsPaywallReason = effect.reason
                    isTrackOptionsPaywallOpen = true
                }
            }
        }

        CollectEffect(playerViewModel.effect) { effect ->
            when (effect) {
                is PlayerUiEffect.ShowSnackbar -> snackbarMessage = effect.message
                else -> {}
            }
        }

        LaunchedEffect(snackbarMessage) {
            if (snackbarMessage != null) {
                delay(3000L)
                snackbarMessage = null
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                fullScreen = true,
                isBottomBarVisible = isBottomBarVisible,
                snackbar = {
                    Snackbar(
                        message = snackbarMessage
                    )
                },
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
                key(langCountKey(langCode)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Theme.color.surfaces.surface)
                            .padding(paddingValues)
                    ) {
                        NavHost(
                            navController = bottomNavController,
                            startDestination = Route.Home,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = if (isPlayerVisible) 80.dp else 0.dp)
                        ) {
                            composable<Route.Home> { HomeScreen(bottomNavController) }
                            composable<Route.Search> { SearchScreen(bottomNavController) }
                            composable<Route.Library> {
                                LibraryScreen(
                                    navController = bottomNavController,
                                    rootNavController = rootNavController
                                )
                            }
                            composable<Route.More> {
                                MoreScreen(
                                    navController = bottomNavController,
                                    rootNavController = rootNavController,
                                    viewModel = moreViewModel
                                )
                            }
                            composable<Route.ReciterDetail> {
                                dev.sayed.uns.presentation.screens.reciter_detail.ReciterDetailScreen(
                                    bottomNavController
                                )
                            }
                            composable<Route.AlbumDetail> {
                                dev.sayed.uns.presentation.screens.album_detail.AlbumDetailScreen(
                                    navController = bottomNavController,
                                    rootNavController = rootNavController
                                )
                            }
                            composable<Route.PlaylistDetail> {
                                dev.sayed.uns.presentation.screens.playlist_detail.PlaylistDetailScreen(
                                    bottomNavController
                                )
                            }
                            composable<Route.LibraryListDetail> {
                                dev.sayed.uns.presentation.screens.library.detail.LibraryListDetailScreen(
                                    navController = bottomNavController
                                )
                            }
                            composable<Route.SectionDetail> {
                                dev.sayed.uns.presentation.screens.section_detail.SectionDetailScreen(
                                    navController = bottomNavController
                                )
                            }
                            composable<Route.RandomReciter> {
                                dev.sayed.uns.presentation.screens.random_reciter.RandomReciterScreen(
                                    navController = bottomNavController
                                )
                            }
                            composable<Route.Notifications> {
                                dev.sayed.uns.presentation.screens.notifications.NotificationsScreen(
                                    navController = bottomNavController
                                )
                            }
                            composable<Route.ReminderSettings> {
                                dev.sayed.uns.presentation.screens.reminders.ReminderSettingsScreen(
                                    navController = bottomNavController
                                )
                            }
                            composable<Route.Insights> {
                                dev.sayed.uns.presentation.screens.insights.InsightsScreen(
                                    navController = bottomNavController,
                                    rootNavController = rootNavController
                                )
                            }
                            composable<Route.Leaderboard> {
                                dev.sayed.uns.presentation.screens.leaderboard.LeaderboardScreen(
                                    navController = bottomNavController
                                )
                            }
                            composable<Route.EditProfile> {
                                dev.sayed.uns.presentation.screens.edit_profile.EditProfileScreen(
                                    navController = bottomNavController,
                                    rootNavController = rootNavController
                                )
                            }
                        }

                        if (isPlayerVisible) {
                            val playerScreenState by playerViewModel.screenState.collectAsState()
                            MiniPlayer(
                                state = playerState,
                                isFavorite = playerScreenState.isFavorite,
                                onFavoriteClick = {
                                    playerState.currentTrack?.id?.let { trackId ->
                                        playerViewModel.onFavoriteClick(trackId)
                                    }
                                },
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
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .then(
                                        if (!isBottomBarVisible) Modifier.windowInsetsPadding(
                                            WindowInsets.navigationBars
                                        )
                                        else Modifier
                                    )
                                    .padding(bottom = if (isBottomBarVisible) 0.dp else 16.dp)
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

            // Track Options & Playlist Selection Bottom Sheets
            TrackOptionsBottomSheet(
                isVisible = trackOptionsState.isTrackOptionsVisible,
                onDismiss = { trackOptionsViewModel.dismissOptions() },
                onAddToFavoriteClick = { trackOptionsViewModel.toggleFavorite() },
                onAddToPlaylistClick = { trackOptionsViewModel.openPlaylistSelection() },
                isFavorite = trackOptionsState.isFavorite
            )

            PlaylistSelectionBottomSheet(
                isVisible = trackOptionsState.isPlaylistSelectionVisible,
                onDismiss = { trackOptionsViewModel.dismissPlaylistSelection() },
                playlists = trackOptionsState.playlists,
                onCreateNewListClick = { trackOptionsViewModel.showCreatePlaylistDialog(true) },
                onPlaylistClick = { playlistId -> trackOptionsViewModel.togglePlaylist(playlistId) }
            )

            val donationViewModel: DonationViewModel = koinViewModel()
            val isDonationOpen by donationViewModel.isDonationBottomSheetOpen.collectAsState()
            DonationBottomSheet(
                isOpen = isDonationOpen,
                onDismiss = { donationViewModel.setDonationBottomSheetOpen(false) },
                viewModel = donationViewModel
            )

            val trackOptionsSubscriptionViewModel: SubscriptionViewModel = koinViewModel()
            SubscriptionBottomSheet(
                isOpen = isTrackOptionsPaywallOpen,
                onDismiss = { isTrackOptionsPaywallOpen = false },
                viewModel = trackOptionsSubscriptionViewModel,
                reason = trackOptionsPaywallReason,
                onNavigateToLogin = { rootNavController.navigate(Route.LoginRoute) },
                onNavigateToSignUp = { rootNavController.navigate(Route.SignUpRoute) }
            )

        }
    }
}

@Composable
private fun langCountKey(lang: String): String = lang

data class NavItem(
    val title: String,
    val selectedIcon: DrawableResource,
    val unselectedIcon: DrawableResource,
)
