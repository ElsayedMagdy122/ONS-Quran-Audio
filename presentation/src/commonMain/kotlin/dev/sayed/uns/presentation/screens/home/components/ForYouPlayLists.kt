package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.featured_playlists
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.see_all

fun LazyStaggeredGridScope.homeHeaderSection(
    isUserLoggedIn: Boolean = false,
    userName: String? = null,
    userProfileImage: String? = null,
    unreadNotificationsCount: Int = 0,
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onInsightsClick: () -> Unit = {}
) {
    item(span = StaggeredGridItemSpan.FullLine) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            HomeHeader(
                isUserLoggedIn = isUserLoggedIn,
                userName = userName,
                userProfileImage = userProfileImage,
                unreadNotificationsCount = unreadNotificationsCount,
                onProfileClick = onProfileClick,
                onNotificationsClick = onNotificationsClick,
                onInsightsClick = onInsightsClick
            )
        }
    }
}

fun LazyStaggeredGridScope.playlistsSection(
    pagerState: PagerState,
    playlists: List<HomePlaylistUiState>,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    onPlaylistSelected: (HomePlaylistUiState) -> Unit = {},
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    if (!isLoading && playlists.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "PlaylistsShimmerTransition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitleShimmer()
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(PlaylistCarouselHeight),
                            contentAlignment = Alignment.Center
                        ) {
                            PlaylistCardShimmer()
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val titleText = stringResource(Res.string.featured_playlists)
                        SectionTitle(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 12.dp),
                            title = titleText,
                            trailingText = stringResource(Res.string.see_all),
                            trailingIcon = Res.drawable.ic_arrow,
                            onTrailingClick = { onViewAllClick(Route.SectionType.PLAYLISTS, titleText) }
                        )

                        PlaylistCarousel(
                            playlists = playlists,
                            pagerState = pagerState,
                            onPlaylistSelected = onPlaylistSelected,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
