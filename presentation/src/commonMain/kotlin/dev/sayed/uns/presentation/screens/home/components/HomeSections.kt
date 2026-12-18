package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.best_for_tajwid
import uns.presentation.generated.resources.collections
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.most_played_albums
import uns.presentation.generated.resources.mujawwad_albums
import uns.presentation.generated.resources.mujawwad_reciters
import uns.presentation.generated.resources.murattal_albums
import uns.presentation.generated.resources.new_reciters
import uns.presentation.generated.resources.recommended_albums
import uns.presentation.generated.resources.see_all

fun LazyStaggeredGridScope.recitersSection(
    reciters: List<HomeReciterUiState>,
    isLoading: Boolean,
    onReciterClick: (HomeReciterUiState) -> Unit = {},
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> },
    onRandomReciterClick: () -> Unit = {}
) {
    if (!isLoading && reciters.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            val titleText = stringResource(Res.string.new_reciters)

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
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            items(4) {
                                ReciterCardShimmer()
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        RecitersHeaderBar(
                            modifier = Modifier.padding(top = 8.dp),
                            onBrowseAllClick = { onViewAllClick(Route.SectionType.TRENDING_RECITERS, titleText) },
                            onRandomReciterClick = onRandomReciterClick
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            items(reciters.indices.toList()) { index ->
                                val reciter = reciters[index]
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

fun LazyStaggeredGridScope.mujawwadRecitersSection(
    reciters: List<HomeReciterUiState>,
    isLoading: Boolean,
    onReciterClick: (HomeReciterUiState) -> Unit = {},
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    if (!isLoading && reciters.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            val titleText = stringResource(Res.string.mujawwad_reciters)

            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "MujawwadRecitersSectionTransition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitleShimmer()
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            items(4) {
                                ReciterCardShimmer()
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                            title = titleText,
                            trailingText = stringResource(Res.string.see_all),
                            trailingIcon = Res.drawable.ic_arrow,
                            onTrailingClick = { onViewAllClick(Route.SectionType.MUJAWWAD_RECITERS, titleText) }
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            items(reciters) { reciter ->
                                ReciterCard(
                                    reciterName = reciter.name,
                                    reciterImageUrl = reciter.imageUrl,
                                    isNew = false,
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

fun LazyStaggeredGridScope.recommendedAlbumsSection(
    albums: List<HomeAlbumUiState>,
    isLoading: Boolean,
    onAlbumClick: (HomeAlbumUiState) -> Unit,
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    if (!isLoading && albums.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            val titleText = stringResource(Res.string.recommended_albums)

            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "RecommendedAlbumsTransition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitleShimmer()
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                        ) {
                            items(4) {
                                QuranAlbumCardShimmer()
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                            title = titleText,
                            trailingText = stringResource(Res.string.see_all),
                            trailingIcon = Res.drawable.ic_arrow,
                            onTrailingClick = { onViewAllClick(Route.SectionType.RECOMMENDED_ALBUMS, titleText) }
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                        ) {
                            items(albums) { album ->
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

fun LazyStaggeredGridScope.murattalAlbumsSection(
    albums: List<HomeAlbumUiState>,
    isLoading: Boolean,
    onAlbumClick: (HomeAlbumUiState) -> Unit,
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    if (!isLoading && albums.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            val titleText = stringResource(Res.string.murattal_albums)

            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "MurattalAlbumsTransition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitleShimmer()
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                        ) {
                            items(4) {
                                QuranAlbumCardShimmer()
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                            title = titleText,
                            trailingText = stringResource(Res.string.see_all),
                            trailingIcon = Res.drawable.ic_arrow,
                            onTrailingClick = { onViewAllClick(Route.SectionType.MURATTAL_ALBUMS, titleText) }
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                        ) {
                            items(albums) { album ->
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

fun LazyStaggeredGridScope.mujawwadAlbumsSection(
    albums: List<HomeAlbumUiState>,
    isLoading: Boolean,
    onAlbumClick: (HomeAlbumUiState) -> Unit,
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    if (!isLoading && albums.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            val titleText = stringResource(Res.string.mujawwad_albums)

            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "MujawwadAlbumsTransition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitleShimmer()
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                        ) {
                            items(4) {
                                QuranAlbumCardShimmer()
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                            title = titleText,
                            trailingText = stringResource(Res.string.see_all),
                            trailingIcon = Res.drawable.ic_arrow,
                            onTrailingClick = { onViewAllClick(Route.SectionType.MUJAWWAD_ALBUMS, titleText) }
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                        ) {
                            items(albums) { album ->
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

fun LazyStaggeredGridScope.mostPlayedAlbumsSection(
    albums: List<HomeAlbumUiState>,
    isLoading: Boolean,
    onAlbumClick: (HomeAlbumUiState) -> Unit,
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    if (!isLoading && albums.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            val titleText = stringResource(Res.string.most_played_albums)

            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                },
                label = "MostPlayedAlbumsTransition"
            ) { loading ->
                if (loading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitleShimmer()
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                        ) {
                            items(4) {
                                QuranAlbumCardShimmer()
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                            title = titleText,
                            trailingText = stringResource(Res.string.see_all),
                            trailingIcon = Res.drawable.ic_arrow,
                            onTrailingClick = { onViewAllClick(Route.SectionType.RECOMMENDED_ALBUMS, titleText) }
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                        ) {
                            items(albums) { album ->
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
