package dev.sayed.uns.presentation.screens.library.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.toRoute
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.components.BlurredCircle
import dev.sayed.uns.presentation.components.LocalTrackOptionsViewModel
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.album_detail.components.AlbumDetailShimmer
import dev.sayed.uns.presentation.screens.home.components.QuranAlbumCardShimmer
import dev.sayed.uns.presentation.screens.home.components.TrackItem
import dev.sayed.uns.presentation.screens.library.components.CreateListBottomSheet
import dev.sayed.uns.presentation.screens.library.components.ListContainer
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.repository.FavoriteRepository
import dev.sayed.uns.repository.HistoryRepository
import dev.sayed.uns.repository.PlaylistRepository
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_plus_add
import uns.presentation.generated.resources.img_happy_listen_dark
import uns.presentation.generated.resources.img_happy_listen_light

data class LibraryDetailItemUiState(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationOrInfo: String = "",
    val surahNumber: Int = 1,
    val audioUrl: String = "",
    val albumId: String = "",
    val itemCount: Long = 0L
)

data class LibraryListDetailUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val title: String = "Watchlist",
    val showAddBottomSheet: Boolean = false,
    val newItemName: String = "",
    val items: List<LibraryDetailItemUiState> = emptyList(),
    val currentPlayingTrackId: String? = null,
    val isPlaying: Boolean = false
)

sealed interface LibraryListDetailEffect {
    data object OnNavigateBack : LibraryListDetailEffect
    data class OnItemClicked(val itemId: String) : LibraryListDetailEffect
}

interface LibraryListDetailInteractionListener {
    fun onBackClick()
    fun onRefresh()
    fun onItemClick(itemId: String)
    fun onAddFabClick()
    fun onDismissAddBottomSheet()
    fun onItemNameChange(name: String)
    fun onSubmitAddItemClick()
}

class LibraryListDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val favoriteRepository: FavoriteRepository,
    private val historyRepository: HistoryRepository,
    private val playlistRepository: PlaylistRepository,
    private val audioPlayer: dev.sayed.uns.player.AudioPlayer
) : BaseViewModel<LibraryListDetailUiState, LibraryListDetailEffect>(
    LibraryListDetailUiState()
), LibraryListDetailInteractionListener {

    private val routeTitle: String

    init {
        val route = try {
            savedStateHandle.toRoute<Route.LibraryListDetail>()
        } catch (e: Exception) {
            null
        }
        routeTitle = route?.title ?: "Watchlist"
        updateState { it.copy(title = routeTitle, isLoading = true) }

        loadData()
        observePlayerState()
    }

    private fun observePlayerState() {
        audioPlayer.playerState
            .onEach { playerState ->
                val currentId = playerState.currentSource?.metadata?.id
                val isPlaying = playerState.status == dev.sayed.uns.player.AudioPlayerStatus.PLAYING
                updateState {
                    it.copy(
                        currentPlayingTrackId = currentId,
                        isPlaying = isPlaying
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadData() {
        when (routeTitle) {
            "Favorites" -> {
                favoriteRepository.getFavoriteTracks()
                    .onEach { tracks ->
                        val uiItems = tracks.map { track ->
                            LibraryDetailItemUiState(
                                id = track.id,
                                title = track.title,
                                subtitle = track.album?.reciter?.name ?: "",
                                durationOrInfo = formatDuration(track.durationMs),
                                surahNumber = track.surahNumber,
                                audioUrl = track.audioUrl,
                                albumId = track.albumId
                            )
                        }
                        updateState { it.copy(items = uiItems, isLoading = false) }
                    }
                    .launchIn(viewModelScope)
            }

            "History" -> {
                historyRepository.getHistoryTracks()
                    .onEach { tracks ->
                        val uiItems = tracks.map { track ->
                            LibraryDetailItemUiState(
                                id = track.id,
                                title = track.title,
                                subtitle = track.album?.reciter?.name ?: "",
                                durationOrInfo = formatDuration(track.durationMs),
                                surahNumber = track.surahNumber,
                                audioUrl = track.audioUrl,
                                albumId = track.albumId
                            )
                        }
                        updateState { it.copy(items = uiItems, isLoading = false) }
                    }
                    .launchIn(viewModelScope)
            }

            else -> { // Watchlist / Custom Lists
                playlistRepository.getCustomPlaylists()
                    .onEach { playlists ->
                        val uiItems = playlists.map { playlist ->
                            LibraryDetailItemUiState(
                                id = playlist.id,
                                title = playlist.title,
                                subtitle = "${playlist.items.size} items",
                                itemCount = playlist.items.size.toLong()
                            )
                        }
                        updateState { it.copy(items = uiItems, isLoading = false) }
                    }
                    .launchIn(viewModelScope)
            }
        }
    }

    private fun formatDuration(durationMs: Long): String {
        val totalSeconds = durationMs / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "${minutes}:${seconds.toString().padStart(2, '0')}"
    }

    override fun onBackClick() {
        sendEffect(LibraryListDetailEffect.OnNavigateBack)
    }

    override fun onRefresh() {
        updateState { it.copy(isRefreshing = true) }
        updateState { it.copy(isRefreshing = false) }
    }

    override fun onItemClick(itemId: String) {
        if (routeTitle == "Favorites" || routeTitle == "History") {
            val item = screenState.value.items.find { it.id == itemId }
            if (item != null && item.audioUrl.isNotEmpty()) {
                audioPlayer.play(
                    dev.sayed.uns.player.AudioSource.RemoteUrl(
                        url = item.audioUrl,
                        metadata = dev.sayed.uns.player.AudioMetadata(
                            id = item.id,
                            title = item.title,
                            artist = item.subtitle,
                            albumId = item.albumId,
                            albumName = item.subtitle,
                            surahId = item.surahNumber
                        )
                    )
                )
            }
        } else {
            sendEffect(LibraryListDetailEffect.OnItemClicked(itemId))
        }
    }

    override fun onAddFabClick() {
        if (routeTitle != "Favorites" && routeTitle != "History") {
            updateState { it.copy(showAddBottomSheet = true, newItemName = "") }
        }
    }

    override fun onDismissAddBottomSheet() {
        updateState { it.copy(showAddBottomSheet = false) }
    }

    override fun onItemNameChange(name: String) {
        updateState { it.copy(newItemName = name) }
    }

    override fun onSubmitAddItemClick() {
        val name = screenState.value.newItemName.trim()
        if (name.isNotEmpty()) {
            viewModelScope.launch {
                playlistRepository.createCustomPlaylist(name)
                updateState { it.copy(showAddBottomSheet = false, newItemName = "") }
            }
        }
    }
}

@Composable
fun LibraryListDetailScreen(
    navController: NavController,
    viewModel: LibraryListDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            LibraryListDetailEffect.OnNavigateBack -> {
                navController.popBackStack()
            }

            is LibraryListDetailEffect.OnItemClicked -> {
                // Handle item click
            }
        }
    }

    LibraryListDetailContent(
        uiState = uiState,
        listener = viewModel
    )
}

@Composable
private fun LibraryListDetailContent(
    uiState: LibraryListDetailUiState,
    listener: LibraryListDetailInteractionListener
) {
    val isTrackType = uiState.title == "Favorites" || uiState.title == "History"
    val emptyMessage = when (uiState.title) {
        "Favorites" -> "Your favorites list is empty!"
        "History" -> "No watch history yet"
        else -> "Your Watch Later list is empty"
    }

    Scaffold(
        topBar = {
            AppBar(
                title = uiState.title,
                onBackClick = listener::onBackClick
            )
        },
        backgroundColor = Theme.color.surfaces.surface
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                if (isTrackType) {
                    AlbumDetailShimmer()
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(6) {
                            QuranAlbumCardShimmer()
                        }
                    }
                }
            } else {
                RefreshBox(
                    modifier = Modifier.fillMaxSize(),
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = listener::onRefresh,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Theme.color.surfaces.surface)
                    ) {
                        BlurredCircle()

                        if (uiState.items.isNotEmpty()) {
                            if (isTrackType) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = 12.dp),
                                    contentPadding = PaddingValues(
                                        vertical = 16.dp,
                                        horizontal = 16.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(uiState.items, key = { it.id }) { item ->
                                        val isPlaying =
                                            uiState.isPlaying && uiState.currentPlayingTrackId == item.id
                                        val trackOptionsViewModel =
                                            LocalTrackOptionsViewModel.current
                                        TrackItem(
                                            title = item.title,
                                            subtitle = item.subtitle,
                                            duration = item.durationOrInfo,
                                            trackNumber = item.surahNumber.toString()
                                                .padStart(2, '0'),
                                            albumName = item.subtitle,
                                            isPlaying = isPlaying,
                                            onClick = { listener.onItemClick(item.id) },
                                            onMoreClick = {
                                                trackOptionsViewModel?.openOptions(
                                                    SurahTrack(
                                                        id = item.id,
                                                        albumId = item.albumId,
                                                        surahNumber = item.surahNumber,
                                                        title = item.title,
                                                        audioUrl = item.audioUrl,
                                                        durationMs = 0L,
                                                        hasVerseTiming = false,
                                                        verseTimings = null,
                                                        album = null
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(
                                        horizontal = 16.dp,
                                        vertical = 16.dp
                                    )
                                ) {
                                    items(uiState.items, key = { it.id }) { item ->
                                        ListContainer(
                                            numberOfItems = item.itemCount,
                                            listName = item.title,
                                            onListClicked = { listener.onItemClick(item.id) }
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                StateMessage(
                                    imageDrawable = if (Theme.isDark) Res.drawable.img_happy_listen_dark else Res.drawable.img_happy_listen_light,
                                    title = emptyMessage,
                                    description = "Start adding and enjoying your favorite content here."
                                )
                            }
                        }

                        if (!isTrackType) {
                            FloatingActionButton(
                                onClick = listener::onAddFabClick,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(24.dp)
                                    .size(56.dp),
                                shape = CircleShape,
                                containerColor = Theme.color.brand.primary,
                                contentColor = Theme.color.brand.onPrimary
                            ) {
                                Icon(
                                    painter = org.jetbrains.compose.resources.painterResource(Res.drawable.ic_plus_add),
                                    contentDescription = "Add",
                                    modifier = Modifier.size(32.dp),
                                    tint = Theme.color.brand.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            if (!isTrackType) {
                CreateListBottomSheet(
                    isVisible = uiState.showAddBottomSheet,
                    onDismiss = listener::onDismissAddBottomSheet,
                    listName = uiState.newItemName,
                    onValueChange = listener::onItemNameChange,
                    onSubmitClick = listener::onSubmitAddItemClick,
                    title = "Add item to ${uiState.title}",
                    description = "Enter the title of the list you want to add."
                )
            }
        }
    }
}
