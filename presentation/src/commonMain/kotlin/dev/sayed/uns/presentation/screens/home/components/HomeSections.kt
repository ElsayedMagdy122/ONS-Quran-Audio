package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.modifiers.shimmer
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.best_for_tajwid
import uns.presentation.generated.resources.collections
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.mujawwad_albums
import uns.presentation.generated.resources.new_reciters
import uns.presentation.generated.resources.recommended_albums
import uns.presentation.generated.resources.see_all

fun LazyStaggeredGridScope.recitersSection(
    reciters: List<HomeReciterUiState>,
    isLoading: Boolean,
    onReciterClick: (HomeReciterUiState) -> Unit = {},
    onViewAllClick: (Route.SectionType, String) -> Unit = { _, _ -> }
) {
    if (!isLoading && reciters.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            val titleText = stringResource(Res.string.new_reciters)
            SectionTitle(
                modifier = Modifier.padding(top = 8.dp).padding(horizontal = 16.dp),
                title = titleText,
                trailingText = stringResource(Res.string.see_all),
                trailingIcon = Res.drawable.ic_arrow,
                onTrailingClick = { onViewAllClick(Route.SectionType.TRENDING_RECITERS, titleText) }
            )

            if (isLoading) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(4) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(CircleShape)
                                    .shimmer(visible = true, shape = CircleShape)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(70.dp, 14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .shimmer(visible = true, shape = RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            } else {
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
                            isNew = index < 3, // Mark first 3 as New matching reference
                            onClick = { onReciterClick(reciter) }
                        )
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
            val titleText = stringResource(Res.string.collections)
            SectionTitle(
                modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                title = titleText,
                trailingText = stringResource(Res.string.see_all),
                trailingIcon = Res.drawable.ic_arrow,
                onTrailingClick = { onViewAllClick(Route.SectionType.RECOMMENDED_ALBUMS, titleText) }
            )

            if (isLoading) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                ) {
                    items(4) {
                        Box(
                            modifier = Modifier
                                .size(160.dp, 160.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .shimmer(visible = true, shape = RoundedCornerShape(20.dp))
                        )
                    }
                }
            } else {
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
                            onClick = { onAlbumClick(album) }
                        )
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
            val titleText = stringResource(Res.string.best_for_tajwid)
            SectionTitle(
                modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                title = titleText,
                trailingText = stringResource(Res.string.see_all),
                trailingIcon = Res.drawable.ic_arrow,
                onTrailingClick = { onViewAllClick(Route.SectionType.MURATTAL_ALBUMS, titleText) }
            )

            if (isLoading) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                ) {
                    items(4) {
                        Box(
                            modifier = Modifier
                                .size(140.dp, 200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .shimmer(visible = true, shape = RoundedCornerShape(16.dp))
                        )
                    }
                }
            } else {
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
                            onClick = { onAlbumClick(album) }
                        )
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
            SectionTitle(
                modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                title = titleText,
                trailingText = stringResource(Res.string.see_all),
                trailingIcon = Res.drawable.ic_arrow,
                onTrailingClick = { onViewAllClick(Route.SectionType.MUJAWWAD_ALBUMS, titleText) }
            )

            if (isLoading) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                ) {
                    items(4) {
                        Box(
                            modifier = Modifier
                                .size(140.dp, 200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .shimmer(visible = true, shape = RoundedCornerShape(16.dp))
                        )
                    }
                }
            } else {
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
                            onClick = { onAlbumClick(album) }
                        )
                    }
                }
            }
        }
    }
}
