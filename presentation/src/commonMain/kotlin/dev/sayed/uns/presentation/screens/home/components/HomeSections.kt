package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState
import dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.browse_all_reciters
import uns.presentation.generated.resources.featured_playlists
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.mujawwad_albums
import uns.presentation.generated.resources.murattal_albums
import uns.presentation.generated.resources.recommended_albums
import uns.presentation.generated.resources.see_all

private val SectionTopSpacing = 24.dp
private val SectionContentSpacing = 12.dp
private val HorizontalPadding = 16.dp
private val AlbumItemSpacing = 12.dp
private val ReciterItemSpacing = 12.dp

fun LazyStaggeredGridScope.homeTopHeaderItem(
    isUserLoggedIn: Boolean,
    userName: String?,
    userProfileImage: String?,
    unreadNotificationsCount: Int,
    onProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onInsightsClick: () -> Unit
) {
    item(
        key = "home_header",
        span = StaggeredGridItemSpan.FullLine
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

fun LazyStaggeredGridScope.featuredPlaylistsSection(
    pagerState: PagerState,
    playlists: List<HomePlaylistUiState>,
    isLoading: Boolean,
    onPlaylistSelected: (HomePlaylistUiState) -> Unit,
    onViewAllClick: (Route.SectionType, String) -> Unit
) {
    if (!isLoading && playlists.isEmpty()) return

    item(
        key = "featured_playlists_section",
        span = StaggeredGridItemSpan.FullLine
    ) {
        val titleText = stringResource(Res.string.featured_playlists)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "FeaturedPlaylistsTransition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitleShimmer()
                        Spacer(modifier = Modifier.height(SectionContentSpacing))
                        PlaylistCardShimmer()
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            modifier = Modifier.padding(horizontal = HorizontalPadding),
                            title = titleText,
                            trailingText = stringResource(Res.string.see_all),
                            trailingIcon = Res.drawable.ic_arrow,
                            onTrailingClick = {
                                onViewAllClick(Route.SectionType.PLAYLISTS, titleText)
                            }
                        )
                        Spacer(modifier = Modifier.height(SectionContentSpacing))
                        PlaylistCarousel(
                            playlists = playlists,
                            pagerState = pagerState,
                            onPlaylistSelected = onPlaylistSelected
                        )
                    }
                }
            }
        }
    }
}

fun LazyStaggeredGridScope.recitersSection(
    reciters: List<HomeReciterUiState>,
    isLoading: Boolean,
    onReciterClick: (HomeReciterUiState) -> Unit = {},
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> },
    onRandomReciterClick: () -> Unit = {}
) {
    if (!isLoading && reciters.isEmpty()) return

    item(
        key = "reciters_section",
        span = StaggeredGridItemSpan.FullLine
    ) {
        val titleText = stringResource(Res.string.browse_all_reciters)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SectionTopSpacing)
        ) {
            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "RecitersSectionTransition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        RecitersHeaderShimmer()
                        Spacer(modifier = Modifier.height(SectionContentSpacing))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(ReciterItemSpacing)
                        ) {
                            items(4) {
                                ReciterCardShimmer()
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        RecitersHeaderBar(
                            title = titleText,
                            onBrowseAllClick = {
                                onViewAllClick(Route.SectionType.TRENDING_RECITERS, titleText)
                            },
                            onRandomReciterClick = onRandomReciterClick
                        )
                        Spacer(modifier = Modifier.height(SectionContentSpacing))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(ReciterItemSpacing)
                        ) {
                            items(
                                items = reciters,
                                key = { it.id }
                            ) { reciter ->
                                ReciterCard(
                                    reciterName = reciter.name,
                                    reciterImageUrl = reciter.imageUrl,
                                    isNew = reciter.isNew,
                                    newBadgeText = reciter.newBadgeText,
                                    onClick = { onReciterClick(reciter) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun LazyStaggeredGridScope.murattalAlbumsSection(
    albums: List<HomeAlbumUiState>,
    isLoading: Boolean,
    onAlbumClick: (HomeAlbumUiState) -> Unit,
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    albumsRowSection(
        key = "murattal_albums_section",
        titleRes = Res.string.murattal_albums,
        sectionType = Route.SectionType.MURATTAL_ALBUMS,
        albums = albums,
        isLoading = isLoading,
        onAlbumClick = onAlbumClick,
        onViewAllClick = onViewAllClick
    )
}

fun LazyStaggeredGridScope.recommendedAlbumsSection(
    albums: List<HomeAlbumUiState>,
    isLoading: Boolean,
    onAlbumClick: (HomeAlbumUiState) -> Unit,
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    albumsRowSection(
        key = "recommended_albums_section",
        titleRes = Res.string.recommended_albums,
        sectionType = Route.SectionType.RECOMMENDED_ALBUMS,
        albums = albums,
        isLoading = isLoading,
        onAlbumClick = onAlbumClick,
        onViewAllClick = onViewAllClick
    )
}

fun LazyStaggeredGridScope.mujawwadAlbumsSection(
    albums: List<HomeAlbumUiState>,
    isLoading: Boolean,
    onAlbumClick: (HomeAlbumUiState) -> Unit,
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    albumsRowSection(
        key = "mujawwad_albums_section",
        titleRes = Res.string.mujawwad_albums,
        sectionType = Route.SectionType.MUJAWWAD_ALBUMS,
        albums = albums,
        isLoading = isLoading,
        onAlbumClick = onAlbumClick,
        onViewAllClick = onViewAllClick
    )
}

private fun LazyStaggeredGridScope.albumsRowSection(
    key: String,
    titleRes: StringResource,
    sectionType: Route.SectionType,
    albums: List<HomeAlbumUiState>,
    isLoading: Boolean,
    onAlbumClick: (HomeAlbumUiState) -> Unit,
    onViewAllClick: (Route.SectionType, String) -> Unit
) {
    if (!isLoading && albums.isEmpty()) return

    item(
        key = key,
        span = StaggeredGridItemSpan.FullLine
    ) {
        val titleText = stringResource(titleRes)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SectionTopSpacing)
        ) {
            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "${key}_transition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitleShimmer()
                        Spacer(modifier = Modifier.height(SectionContentSpacing))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(AlbumItemSpacing)
                        ) {
                            items(4) {
                                QuranAlbumCardShimmer()
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            modifier = Modifier.padding(horizontal = HorizontalPadding),
                            title = titleText,
                            trailingText = stringResource(Res.string.see_all),
                            trailingIcon = Res.drawable.ic_arrow,
                            onTrailingClick = { onViewAllClick(sectionType, titleText) }
                        )
                        Spacer(modifier = Modifier.height(SectionContentSpacing))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(AlbumItemSpacing)
                        ) {
                            items(
                                items = albums,
                                key = { it.id }
                            ) { album ->
                                QuranAlbumCard(
                                    albumTitle = album.title,
                                    reciterName = album.reciterName,
                                    imageUrl = album.imageUrl,
                                    riwayaName = album.riwayaName,
                                    recitationType = album.recitationType,
                                    onClick = { onAlbumClick(album) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
