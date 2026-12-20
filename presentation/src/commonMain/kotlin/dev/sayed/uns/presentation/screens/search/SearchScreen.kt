package dev.sayed.uns.presentation.screens.search

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.presentation.components.LoadingContainer
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.screens.home.components.QuranAlbumCard
import dev.sayed.uns.presentation.screens.home.components.ReciterCard
import dev.sayed.uns.presentation.components.LocalTrackOptionsViewModel
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.presentation.screens.home.components.TrackItem
import dev.sayed.uns.presentation.screens.search.model.SearchAlbumUiState
import dev.sayed.uns.presentation.screens.search.model.SearchReciterUiState
import dev.sayed.uns.presentation.screens.search.model.SearchTrackUiState
import dev.sayed.uns.presentation.screens.search.model.SearchUiEffect
import dev.sayed.uns.presentation.screens.search.model.SearchUiState
import dev.sayed.uns.presentation.screens.search.model.SearchUiState.ScreenStatus
import dev.sayed.uns.presentation.screens.search.model.SearchUiState.SearchCategory
import dev.sayed.uns.presentation.screens.search.components.SearchCategoryShimmer
import dev.sayed.uns.presentation.utils.CollectEffect
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.designsystem.generated.resources.Res as DesignRes
import uns.presentation.generated.resources.Res as PresentationRes
import uns.designsystem.generated.resources.ic_search_not_selected
import uns.presentation.generated.resources.search_placeholder
import uns.presentation.generated.resources.img_search_no_result_dark
import uns.presentation.generated.resources.img_search_no_result_light
import uns.presentation.generated.resources.img_start_search_dark
import uns.presentation.generated.resources.img_start_search_light
import uns.presentation.generated.resources.search_result_count
import uns.presentation.generated.resources.recent_search
import uns.presentation.generated.resources.clear_all
import uns.presentation.generated.resources.search_what_looking_for
import uns.presentation.generated.resources.search_start_typing

@Composable
fun SearchScreen(
    navController: NavController, viewModel: SearchViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            SearchUiEffect.HideKeyboard -> keyboardController?.hide()
            is SearchUiEffect.NavigateToAlbum -> {
                navController.navigate(dev.sayed.uns.presentation.navigation.Route.AlbumDetail(effect.albumId))
            }

            is SearchUiEffect.NavigateToReciter -> {
                navController.navigate(dev.sayed.uns.presentation.navigation.Route.ReciterDetail(effect.reciterId))
            }

            is SearchUiEffect.NavigateToTrack -> { /* TODO */
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(Theme.color.surfaces.surface)
            .padding(top = 16.dp), fullScreen = false
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SearchBarSection(
                query = state.query,
                focusRequester = focusRequester,
                onQueryChange = viewModel::onQueryChanged,
                onClearClick = {
                    viewModel.onCancelSearch()
                    focusManager.clearFocus()
                },
                onFocusChange = viewModel::onFocusChange,
                onSearchAction = viewModel::onSearch
            )

            SearchScreenContent(
                state = state, listener = viewModel
            )
        }
    }
}

@Composable
private fun SearchScreenContent(
    state: SearchUiState, listener: SearchInteractionListener
) {
    val lazyTracks = state.tracksPagingFlow.collectAsLazyPagingItems()
    val lazyAlbums = state.albumsPagingFlow.collectAsLazyPagingItems()
    val lazyReciters = state.recitersPagingFlow.collectAsLazyPagingItems()

    Crossfade(targetState = state.status) { status ->
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (status) {
                ScreenStatus.INITIAL -> SearchInitialState()
                ScreenStatus.HISTORY -> SearchHistorySection(
                    history = state.searchHistory,
                    onItemClick = listener::onHistoryItemClick,
                    onClearAll = listener::onClearHistory
                )

                ScreenStatus.LOADING -> LoadingContainer()
                ScreenStatus.FAILED -> {
                    if (state.isNetworkError) {
                        dev.sayed.uns.presentation.components.NoInternetContainer(
                            onRetry = { listener.onRefresh() }
                        )
                    } else SearchEmptyState()
                }

                ScreenStatus.RESULT -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SearchCategoriesTabs(
                            categories = SearchCategory.entries,
                            selectedCategory = state.selectedCategory,
                            onCategorySelect = listener::onCategoryChanged
                        )

                        val isLoading = when (state.selectedCategory) {
                            SearchCategory.SURAHS -> lazyTracks.loadState.refresh is LoadState.Loading
                            SearchCategory.ALBUMS -> lazyAlbums.loadState.refresh is LoadState.Loading
                            SearchCategory.RECITERS -> lazyReciters.loadState.refresh is LoadState.Loading
                        }

                        val currentCount = when (state.selectedCategory) {
                            SearchCategory.SURAHS -> lazyTracks.itemCount
                            SearchCategory.ALBUMS -> lazyAlbums.itemCount
                            SearchCategory.RECITERS -> lazyReciters.itemCount
                        }

                        SearchResultsSummaryHeader(itemCount = if (isLoading) 0 else currentCount)

                        if (isLoading) {
                            SearchCategoryShimmer(category = state.selectedCategory)
                        } else if (currentCount == 0 && (lazyTracks.loadState.refresh is LoadState.NotLoading)) {
                            Box(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                SearchEmptyState()
                            }
                        } else {
                            SearchResultsPagingList(
                                category = state.selectedCategory,
                                lazyTracks = lazyTracks,
                                lazyAlbums = lazyAlbums,
                                lazyReciters = lazyReciters,
                                downloadedTracksMap = state.downloadedTracksMap,
                                onTrackClick = listener::onTrackClick,
                                onAlbumClick = listener::onAlbumClick,
                                onReciterClick = listener::onReciterClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchBarSection(
    query: String,
    focusRequester: FocusRequester,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onSearchAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        InputField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(PresentationRes.string.search_placeholder),
            leadingIcon = DesignRes.drawable.ic_search_not_selected,
            mirrorIconInRtl = true,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                .onFocusChanged { onFocusChange(it.isFocused) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchAction() })
        )

        if (query.isNotEmpty() || query.isNotBlank()) {
            Icon(
                painter = rememberVectorPainter(Icons.Default.Clear),
                contentDescription = null,
                tint = Theme.color.surfaces.onSurfaceContainer,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClearClick
                    )
            )
        }
    }
}

@Composable
private fun SearchCategoriesTabs(
    categories: List<SearchCategory>,
    selectedCategory: SearchCategory,
    onCategorySelect: (SearchCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = Theme.isDark
    val activeUnderlineBrush = remember(isDark) {
        if (isDark) {
            Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFEBE6FE).copy(alpha = 0.20f),
                    Color(0xFFF5F3FF),
                    Color(0xFFFFFFFF).copy(alpha = 0.20f)
                )
            )
        } else {
            Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF49378A).copy(alpha = 0.20f),
                    Color(0xFF49378A),
                    Color(0xFF49378A).copy(alpha = 0.20f)
                )
            )
        }
    }

    val selectedIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)

    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        edgePadding = 16.dp,
        containerColor = Color.Transparent,
        divider = {},
        indicator = { tabPositions ->
            if (selectedIndex < tabPositions.size) {
                Box(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]).height(2.dp)
                        .background(brush = activeUnderlineBrush)
                )
            }
        },
        modifier = modifier.fillMaxWidth()
    ) {
        categories.forEachIndexed { index, category ->
            val isSelected = index == selectedIndex
            Tab(
                selected = isSelected,
                onClick = { onCategorySelect(category) },
                interactionSource = remember { MutableInteractionSource() },
                text = {
                    Text(
                        text = stringResource(category.titleRes),
                        color = if (isSelected) Theme.color.surfaces.onSurface else Theme.color.surfaces.onSurfaceVariant.copy(
                            alpha = 0.6f
                        ),
                        style = Theme.textStyle.title.mediumMedium16,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                })
        }
    }
}

@Composable
private fun SearchResultsSummaryHeader(
    itemCount: Int, modifier: Modifier = Modifier
) {
    Text(
        text = stringResource(PresentationRes.string.search_result_count, itemCount),
        style = Theme.textStyle.label.mediumMedium14,
        color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.7f),
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun SearchHistorySection(
    history: List<String>, onItemClick: (String) -> Unit, onClearAll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (history.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(PresentationRes.string.recent_search),
                    style = Theme.textStyle.title.mediumMedium16,
                    color = Theme.color.surfaces.onSurface
                )
                Text(
                    text = stringResource(PresentationRes.string.clear_all),
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.brand.primary,
                    modifier = Modifier.clickable(onClick = onClearAll)
                )
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(history) { item ->
                SearchHistoryItem(text = item, onClick = { onItemClick(item) })
            }
        }
    }
}

@Composable
private fun SearchHistoryItem(
    text: String, onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = rememberVectorPainter(Icons.Default.History),
            contentDescription = null,
            tint = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            style = Theme.textStyle.body.mediumMedium14,
            color = Theme.color.surfaces.onSurface
        )
        Icon(
            painter = rememberVectorPainter(Icons.AutoMirrored.Filled.ArrowForward),
            contentDescription = null,
            tint = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(16.dp).rotate(-45f)
        )
    }
    HorizontalDivider(color = Theme.color.surfaces.outlineVariant.copy(alpha = 0.2f))
}

@Composable
private fun SearchResultsPagingList(
    category: SearchCategory,
    lazyTracks: LazyPagingItems<SearchTrackUiState>,
    lazyAlbums: LazyPagingItems<SearchAlbumUiState>,
    lazyReciters: LazyPagingItems<SearchReciterUiState>,
    downloadedTracksMap: Map<String, dev.sayed.uns.entity.DownloadedTrack> = emptyMap(),
    onTrackClick: (String) -> Unit,
    onAlbumClick: (String) -> Unit,
    onReciterClick: (String) -> Unit
) {
    when (category) {
        SearchCategory.SURAHS -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(lazyTracks.itemCount) { index ->
                    lazyTracks[index]?.let { track ->
                        val trackOptionsViewModel = LocalTrackOptionsViewModel.current
                        val downloadedTrack = downloadedTracksMap[track.id]
                        TrackItem(
                            title = track.title,
                            subtitle = track.artist,
                            duration = track.durationText,
                            trackNumber = track.surahNumber.toString(),
                            albumName = track.albumName,
                            showReciterName = true,
                            downloadStatus = downloadedTrack?.status,
                            downloadProgress = downloadedTrack?.progressPercent,
                            onClick = { onTrackClick(track.id) },
                            onMoreClick = {
                                trackOptionsViewModel?.openOptions(
                                    SurahTrack(
                                        id = track.id,
                                        albumId = track.albumId,
                                        surahNumber = track.surahNumber,
                                        title = track.title,
                                        audioUrl = track.audioUrl,
                                        durationMs = track.durationMs,
                                        hasVerseTiming = track.verseTimings.isNotEmpty(),
                                        verseTimings = null,
                                        album = null
                                    )
                                )
                            }
                        )
                    }
                }

                if (lazyTracks.loadState.append is LoadState.Loading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LoadingContainer()
                        }
                    }
                }
            }
        }

        SearchCategory.ALBUMS -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lazyAlbums.itemCount) { index ->
                    lazyAlbums[index]?.let { album ->
                        QuranAlbumCard(
                            albumTitle = album.title,
                            reciterName = album.reciterName,
                            imageUrl = album.imageUrl,
                            riwayaName = album.riwayaName,
                            recitationType = album.recitationType,
                            onClick = { onAlbumClick(album.id) })
                    }
                }

                if (lazyAlbums.loadState.append is LoadState.Loading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LoadingContainer()
                        }
                    }
                }
            }
        }

        SearchCategory.RECITERS -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(lazyReciters.itemCount) { index ->
                    lazyReciters[index]?.let { reciter ->
                        ReciterCard(
                            reciterImageUrl = reciter.imageUrl,
                            reciterName = reciter.name,
                            onClick = { onReciterClick(reciter.id) })
                    }
                }

                if (lazyReciters.loadState.append is LoadState.Loading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LoadingContainer()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchInitialState() {
    val isDark = Theme.isDark
    val illustration = if (isDark) {
        PresentationRes.drawable.img_start_search_dark
    } else {
        PresentationRes.drawable.img_start_search_light
    }

    StateMessage(
        imageDrawable = illustration,
        title = stringResource(PresentationRes.string.search_what_looking_for),
        description = stringResource(PresentationRes.string.search_start_typing),
        width = 220.dp,
        height = 180.dp
    )
}

@Composable
private fun SearchEmptyState() {
    val isDark = Theme.isDark
    val illustration = if (isDark) {
        PresentationRes.drawable.img_search_no_result_dark
    } else {
        PresentationRes.drawable.img_search_no_result_light
    }

    StateMessage(
        imageDrawable = illustration,
        title = "لم نجد أي نتائج",
        description = "لم نتمكن من العثور على أي شيء يطابق بحثك. يرجى التحقق من الإملاء أو استكشاف تصنيفات أخرى!",
        width = 220.dp,
        height = 180.dp
    )
}



@Preview
@Composable
private fun SearchScreenPreview() {
    UNSTheme(isDarkTheme = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            SearchBarSection(
                query = "",
                focusRequester = FocusRequester(),
                onQueryChange = {},
                onClearClick = {},
                onFocusChange = {},
                onSearchAction = {})
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                SearchInitialState()
            }
        }
    }
}
