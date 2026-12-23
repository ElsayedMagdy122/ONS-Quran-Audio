package dev.sayed.uns.presentation.screens.section_detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.components.QuranAlbumCard
import dev.sayed.uns.presentation.screens.home.components.QuranAlbumCardShimmer
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.uns_app_icon

@Composable
fun SectionDetailScreen(
    navController: NavController,
    viewModel: SectionDetailViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            SectionDetailUiEffect.NavigateBack -> navController.popBackStack()
            is SectionDetailUiEffect.NavigateToAlbum -> {
                navController.navigate(Route.AlbumDetail(effect.albumId))
            }

            is SectionDetailUiEffect.NavigateToReciter -> {
                navController.navigate(Route.ReciterDetail(effect.reciterId))
            }

            is SectionDetailUiEffect.NavigateToPlaylist -> {
                navController.navigate(Route.PlaylistDetail(effect.playlistId))
            }
        }
    }

    SectionDetailContent(
        state = state,
        onBackClick = viewModel::onBackClick,
        onAlbumClick = { viewModel.onAlbumClick(it.id) },
        onReciterClick = { viewModel.onReciterClick(it.id) },
        onPlaylistClick = { viewModel.onPlaylistClick(it.id) }
    )
}

@Composable
fun SectionDetailContent(
    state: SectionDetailUiState,
    onBackClick: () -> Unit,
    onAlbumClick: (dev.sayed.uns.presentation.screens.home.model.HomeAlbumUiState) -> Unit,
    onReciterClick: (dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState) -> Unit,
    onPlaylistClick: (dev.sayed.uns.presentation.screens.home.model.HomePlaylistUiState) -> Unit
) {
    Scaffold(
        topBar = {
            AppBar(
                title = state.title,
                onBackClick = onBackClick
            )
        },
        backgroundColor = Theme.color.surfaces.surface
    ) {
        RefreshBox(
            isRefreshing = state.isLoading && (state.albums.isNotEmpty() || state.reciters.isNotEmpty() || state.playlists.isNotEmpty()),
            onRefresh = { /* Refresh handled on pull */ },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val isShowShimmer = state.isLoading && state.albums.isEmpty() && state.reciters.isEmpty() && state.playlists.isEmpty()

                AnimatedContent(
                    targetState = isShowShimmer,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(350)) togetherWith fadeOut(animationSpec = tween(350))
                    },
                    label = "SectionDetailTransition"
                ) { isLoading ->
                    if (isLoading) {
                        val isRecitersSection = state.sectionType == Route.SectionType.TRENDING_RECITERS || state.sectionType == Route.SectionType.MUJAWWAD_RECITERS
                        if (isRecitersSection) {
                            LazyVerticalStaggeredGrid(
                                columns = StaggeredGridCells.Adaptive(minSize = 280.dp),
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalItemSpacing = 12.dp
                            ) {
                                items(10) {
                                    dev.sayed.uns.presentation.screens.home.components.ReciterListItemShimmer()
                                }
                            }
                        } else {
                            LazyVerticalStaggeredGrid(
                                columns = StaggeredGridCells.Adaptive(102.dp),
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalItemSpacing = 8.dp
                            ) {
                                items(12) {
                                    QuranAlbumCardShimmer(
                                        cardWidth = 102.dp,
                                        imageHeight = 136.dp
                                    )
                                }
                            }
                        }
                    } else {
                        if (state.sectionType == Route.SectionType.TRENDING_RECITERS || state.sectionType == Route.SectionType.MUJAWWAD_RECITERS) {
                            TrendingRecitersContent(
                                reciters = state.reciters,
                                onReciterClick = onReciterClick
                            )
                        } else {
                            val adaptiveSize = 102.dp

                            LazyVerticalStaggeredGrid(
                                columns = StaggeredGridCells.Adaptive(adaptiveSize),
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalItemSpacing = 8.dp
                            ) {
                                when (state.sectionType) {
                                    Route.SectionType.PLAYLISTS -> {
                                        items(state.playlists, key = { it.id }) { playlist ->
                                            QuranAlbumCard(
                                                albumTitle = playlist.title,
                                                reciterName = playlist.title,
                                                imageUrl = playlist.imageUrl,
                                                riwayaName = playlist.description,
                                                cardWidth = 102.dp,
                                                imageHeight = 136.dp,
                                                onClick = { onPlaylistClick(playlist) }
                                            )
                                        }
                                    }

                                    else -> {
                                        items(state.albums, key = { it.id }) { album ->
                                            QuranAlbumCard(
                                                albumTitle = album.title,
                                                reciterName = album.reciterName,
                                                imageUrl = album.imageUrl,
                                                riwayaName = album.riwayaName,
                                                recitationType = album.recitationType,
                                                cardWidth = 102.dp,
                                                imageHeight = 136.dp,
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
        }
    }
}

@Composable
fun TrendingRecitersContent(
    reciters: List<dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState>,
    onReciterClick: (dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState) -> Unit
) {
    if (reciters.isEmpty()) return

    val first = reciters.getOrNull(0)
    val second = reciters.getOrNull(1)
    val third = reciters.getOrNull(2)
    val rest = if (reciters.size > 3) reciters.drop(3) else emptyList()

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 280.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp
    ) {
        // Podium Section at the top (#2 on left, #1 in center raised, #3 on right)
        item(span = StaggeredGridItemSpan.FullLine) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // #2 Reciter (Left)
                    Box(
                        modifier = Modifier.width(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (second != null) {
                            Box(modifier = Modifier.padding(bottom = 6.dp)) {
                                FeaturedReciterPodiumCard(
                                    reciter = second,
                                    rank = 2,
                                    size = 72.dp,
                                    onClick = { onReciterClick(second) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // #1 Reciter (Center - Raised)
                    Box(
                        modifier = Modifier.width(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (first != null) {
                            Box(
                                modifier = Modifier
                                    .offset(y = (-18).dp)
                            ) {
                                FeaturedReciterPodiumCard(
                                    reciter = first,
                                    rank = 1,
                                    size = 92.dp,
                                    onClick = { onReciterClick(first) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // #3 Reciter (Right)
                    Box(
                        modifier = Modifier.width(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (third != null) {
                            Box(modifier = Modifier.padding(bottom = 6.dp)) {
                                FeaturedReciterPodiumCard(
                                    reciter = third,
                                    rank = 3,
                                    size = 72.dp,
                                    onClick = { onReciterClick(third) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Remaining Reciters Header & Grid (supports adaptive columns in landscape)
        if (rest.isNotEmpty()) {
            item(span = StaggeredGridItemSpan.FullLine) {
                Text(
                    text = "باقي القراء",
                    style = Theme.textStyle.title.largeBold16,
                    color = Theme.color.surfaces.onSurface,
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                )
            }

            items(rest, key = { it.id }) { reciter ->
                val index = reciters.indexOf(reciter) + 1
                ReciterListItem(
                    rank = index,
                    reciter = reciter,
                    onClick = { onReciterClick(reciter) }
                )
            }
        }
    }
}

@Composable
fun FeaturedReciterPodiumCard(
    reciter: dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState,
    rank: Int,
    size: Dp,
    onClick: () -> Unit
) {
    val badgeColor = when (rank) {
        1 -> Theme.color.brand.primary // Vibrant Purple
        2 -> Color(0xFF38BDF8) // Vibrant Sky Blue
        else -> Color(0xFFF43F5E) // Vibrant Rose / Pink
    }

    Column(
        modifier = Modifier
            .noRippleClickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.TopEnd
        ) {
            Image(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .border(
                        width = if (rank == 1) 3.dp else 2.dp,
                        color = badgeColor,
                        shape = CircleShape
                    ),
                model = reciter.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.uns_app_icon),
                fallback = painterResource(Res.drawable.uns_app_icon),
                error = painterResource(Res.drawable.uns_app_icon)
            )

            // Rank Badge
            Box(
                modifier = Modifier
                    .size(if (rank == 1) 22.dp else 18.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    style = Theme.textStyle.label.mediumMedium12,
                    color = Theme.color.brand.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = reciter.name,
            style = if (rank == 1) Theme.textStyle.headline.largeBold16 else Theme.textStyle.body.mediumMedium14,
            color = Theme.color.surfaces.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 100.dp)
        )
    }
}

@Composable
fun ReciterListItem(
    rank: Int,
    reciter: dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.surfaceContainer.copy(alpha = 0.5f))
            .noRippleClickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#$rank",
            style = Theme.textStyle.title.largeBold16,
            color = Theme.color.surfaces.onSurfaceVariant,
            modifier = Modifier.width(36.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Image(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape),
            model = reciter.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(Res.drawable.uns_app_icon),
            fallback = painterResource(Res.drawable.uns_app_icon),
            error = painterResource(Res.drawable.uns_app_icon)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = reciter.name,
                style = Theme.textStyle.title.largeBold16,
                color = Theme.color.surfaces.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "قسيمة استماع وقراءات متعددة",
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
