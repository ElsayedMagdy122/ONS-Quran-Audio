package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.featured_reciters
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.recommended_albums
import uns.presentation.generated.resources.murattal_albums
import uns.presentation.generated.resources.mujawwad_albums
import uns.presentation.generated.resources.see_all

fun LazyStaggeredGridScope.recitersSection(
    reciters: List<HomeReciterUiState>,
    isLoading: Boolean,
    onReciterClick: (HomeReciterUiState) -> Unit = {}
) {
    if (!isLoading && reciters.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            SectionTitle(
                modifier = Modifier.padding(top = 8.dp).padding(horizontal = 16.dp),
                title = stringResource(Res.string.featured_reciters),
                trailingText = stringResource(Res.string.see_all),
                trailingIcon = Res.drawable.ic_arrow,
            )

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(reciters) { reciter ->
                        ReciterCard(
                            reciterName = reciter.name,
                            reciterImageUrl = reciter.imageUrl,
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
    onAlbumClick: (HomeAlbumUiState) -> Unit
) {
    if (!isLoading && albums.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            SectionTitle(
                modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                title = stringResource(Res.string.recommended_albums),
                trailingText = stringResource(Res.string.see_all),
                trailingIcon = Res.drawable.ic_arrow,
            )

            if (isLoading) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                ) {
                    items(5) {
                        Box(
                            modifier = Modifier.size(140.dp, 200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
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
                            recitationType = album.recitationType,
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
    onAlbumClick: (HomeAlbumUiState) -> Unit
) {
    if (!isLoading && albums.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            SectionTitle(
                modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                title = stringResource(Res.string.murattal_albums),
                trailingText = stringResource(Res.string.see_all),
                trailingIcon = Res.drawable.ic_arrow,
            )

            if (isLoading) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                ) {
                    items(5) {
                        Box(
                            modifier = Modifier.size(140.dp, 200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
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
                            recitationType = album.recitationType,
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
    onAlbumClick: (HomeAlbumUiState) -> Unit
) {
    if (!isLoading && albums.isEmpty()) return

    item(span = StaggeredGridItemSpan.FullLine) {
        Column {
            SectionTitle(
                modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                title = stringResource(Res.string.mujawwad_albums),
                trailingText = stringResource(Res.string.see_all),
                trailingIcon = Res.drawable.ic_arrow,
            )

            if (isLoading) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                ) {
                    items(5) {
                        Box(
                            modifier = Modifier.size(140.dp, 200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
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
                            recitationType = album.recitationType,
                            onClick = { onAlbumClick(album) }
                        )
                    }
                }
            }
        }
    }
}
