package dev.sayed.uns.presentation.screens.library.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.toRoute
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.player.AudioMetadata
import dev.sayed.uns.player.AudioSource
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.components.LocalTrackOptionsViewModel
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.components.TrackItem
import dev.sayed.uns.presentation.screens.library.components.CreateListBottomSheet
import dev.sayed.uns.presentation.screens.library.components.DownloadedTrackItem
import dev.sayed.uns.presentation.screens.library.components.ListContainer
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.*
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.ic_trash
import uns.presentation.generated.resources.delete_download
import uns.presentation.generated.resources.confirm_delete_download
import dev.sayed.uns.entity.DownloadedTrack
import dev.sayed.uns.repository.DownloadRepository
import dev.sayed.uns.repository.FavoriteRepository
import dev.sayed.uns.repository.HistoryRepository
import dev.sayed.uns.repository.PlaylistRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

data class LibraryDetailItemUiState(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationOrInfo: String = "",
    val surahNumber: Int = 1,
    val audioUrl: String = "",
    val albumId: String = "",
    val itemCount: Long = 0L,
    val imageUrl: String = ""
)

data class LibraryListDetailUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val title: String = "Watchlist",
    val showAddBottomSheet: Boolean = false,
    val newItemName: String = "",
    val items: List<LibraryDetailItemUiState> = emptyList(),
    val currentPlayingTrackId: String? = null,
    val isPlaying: Boolean = false,
    val showDeleteConfirmDialog: Boolean = false,
    val trackIdPendingDelete: String? = null,
    val downloadedTracksMap: Map<String, DownloadedTrack> = emptyMap()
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
    fun onDeleteClick(itemId: String)
    fun onDeleteConfirm()
    fun onDeleteDismiss()
}

class LibraryListDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val favoriteRepository: FavoriteRepository,
    private val historyRepository: HistoryRepository,
    private val playlistRepository: PlaylistRepository,
    private val downloadRepository: DownloadRepository,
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
        val displayInitTitle = if (routeTitle.startsWith("Custom:")) routeTitle.substringAfterLast(":") else routeTitle
        updateState { it.copy(title = displayInitTitle, isLoading = true) }

        loadData()
        observePlayerState()
        observeDownloadedTracks()
    }

    private fun observeDownloadedTracks() {
        downloadRepository.getDownloadedTracks()
            .onEach { list ->
                val map = list.associateBy { it.trackId }
                updateState { it.copy(downloadedTracksMap = map) }
            }
            .launchIn(viewModelScope)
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
        val isCustom = routeTitle.startsWith("Custom:")
        val customPlaylistId = if (isCustom) routeTitle.substringAfter("Custom:").substringBefore(":") else ""
        val customPlaylistTitle = if (isCustom) routeTitle.substringAfterLast(":") else routeTitle

        when {
            routeTitle == "Favorites" -> {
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
                                albumId = track.albumId,
                                imageUrl = track.album?.coverImageUrl ?: track.album?.reciter?.photoUrl ?: ""
                            )
                        }
                        updateState { it.copy(items = uiItems, isLoading = false) }
                    }
                    .launchIn(viewModelScope)
            }

            routeTitle == "History" -> {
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
                                albumId = track.albumId,
                                imageUrl = track.album?.coverImageUrl ?: track.album?.reciter?.photoUrl ?: ""
                            )
                        }
                        updateState { it.copy(items = uiItems, isLoading = false) }
                    }
                    .launchIn(viewModelScope)
            }

            routeTitle == "Downloads" -> {
                downloadRepository.getDownloadedTracks()
                    .onEach { tracks ->
                        val uiItems = tracks.map { track ->
                            LibraryDetailItemUiState(
                                id = track.trackId,
                                title = track.title,
                                subtitle = track.reciterName,
                                durationOrInfo = track.albumName ?: "مرتل",
                                surahNumber = track.surahNumber,
                                audioUrl = track.audioUrl,
                                albumId = track.albumId,
                                imageUrl = track.imageUrl
                            )
                        }
                        updateState { it.copy(items = uiItems, isLoading = false) }
                    }
                    .launchIn(viewModelScope)
            }

            routeTitle == "Watchlist" -> {
                playlistRepository.getCustomPlaylists()
                    .onEach { playlists ->
                        val uiItems = playlists.map { playlist ->
                            LibraryDetailItemUiState(
                                id = playlist.id,
                                title = playlist.title,
                                subtitle = "${playlist.items.size} عناصر",
                                itemCount = playlist.items.size.toLong(),
                                imageUrl = playlist.coverImageUrl ?: ""
                            )
                        }
                        updateState { it.copy(items = uiItems, isLoading = false) }
                    }
                    .launchIn(viewModelScope)
            }

            else -> { // Specific Custom Playlist
                playlistRepository.getCustomPlaylists()
                    .onEach { playlists ->
                        val playlist = playlists.find { it.id == customPlaylistId || it.title == customPlaylistTitle }
                        val tracks = playlist?.items?.map { it.track } ?: emptyList()
                        val uiItems = tracks.map { track ->
                            LibraryDetailItemUiState(
                                id = track.id,
                                title = track.title,
                                subtitle = track.album?.reciter?.name ?: "",
                                durationOrInfo = formatDuration(track.durationMs),
                                surahNumber = track.surahNumber,
                                audioUrl = track.audioUrl,
                                albumId = track.albumId,
                                imageUrl = track.album?.coverImageUrl ?: track.album?.reciter?.photoUrl ?: ""
                            )
                        }
                        updateState { it.copy(title = playlist?.title ?: customPlaylistTitle, items = uiItems, isLoading = false) }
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
        loadData()
    }

    override fun onItemClick(itemId: String) {
        if (routeTitle == "Watchlist") {
            val item = screenState.value.items.find { it.id == itemId }
            if (item != null) {
                sendEffect(LibraryListDetailEffect.OnItemClicked("Custom:${itemId}:${item.title}"))
            }
            return
        }

        val items = screenState.value.items.filter { it.audioUrl.isNotEmpty() }
        val clickedIndex = items.indexOfFirst { it.id == itemId }
        if (clickedIndex != -1) {
            viewModelScope.launch {
                val sources = items.map { item ->
                    val localPath = downloadRepository.getValidLocalAudioPath(item.id)
                    val metadata = AudioMetadata(
                        id = item.id,
                        title = item.title,
                        artist = item.subtitle,
                        albumId = item.albumId,
                        albumName = item.subtitle,
                        imageUrl = item.imageUrl,
                        surahId = item.surahNumber
                    )
                    if (localPath != null) {
                        AudioSource.LocalFile(path = localPath, metadata = metadata)
                    } else {
                        AudioSource.RemoteUrl(url = item.audioUrl, metadata = metadata)
                    }
                }
                audioPlayer.play(sources, clickedIndex)
            }
        }
    }

    override fun onAddFabClick() {
        updateState { it.copy(showAddBottomSheet = true) }
    }

    override fun onDismissAddBottomSheet() {
        updateState { it.copy(showAddBottomSheet = false) }
    }

    override fun onItemNameChange(name: String) {
        updateState { it.copy(newItemName = name) }
    }

    override fun onSubmitAddItemClick() {
        // Not needed for system lists
    }

    override fun onDeleteClick(itemId: String) {
        updateState { it.copy(showDeleteConfirmDialog = true, trackIdPendingDelete = itemId) }
    }

    override fun onDeleteConfirm() {
        val itemId = screenState.value.trackIdPendingDelete ?: return
        updateState { it.copy(showDeleteConfirmDialog = false, trackIdPendingDelete = null) }
        when {
            routeTitle == "Downloads" -> {
                viewModelScope.launch {
                    try {
                        downloadRepository.deleteDownload(itemId)
                    } catch (_: Exception) {}
                }
            }
            routeTitle == "Watchlist" -> {
                viewModelScope.launch {
                    try {
                        playlistRepository.deleteCustomPlaylist(itemId)
                    } catch (_: Exception) {}
                }
            }
            routeTitle == "History" -> {
                viewModelScope.launch {
                    try {
                        historyRepository.deleteHistoryTrack(itemId)
                    } catch (_: Exception) {}
                }
            }
            routeTitle == "Favorites" -> {
                viewModelScope.launch {
                    try {
                        favoriteRepository.removeFromFavorites(itemId)
                    } catch (_: Exception) {}
                }
            }
            else -> {
                val isCustom = routeTitle.startsWith("Custom:")
                val playlistId = if (isCustom) routeTitle.substringAfter("Custom:").substringBefore(":") else ""
                val customTitle = if (isCustom) routeTitle.substringAfterLast(":") else routeTitle
                viewModelScope.launch {
                    try {
                        val playlists = playlistRepository.getCustomPlaylists().first()
                        val playlist = playlists.find { it.id == playlistId || it.title == customTitle }
                        if (playlist != null) {
                            playlistRepository.removeTrackFromPlaylist(playlist.id, itemId)
                        }
                    } catch (_: Exception) {}
                }
            }
        }
    }

    override fun onDeleteDismiss() {
        updateState { it.copy(showDeleteConfirmDialog = false, trackIdPendingDelete = null) }
    }
}

@Composable
fun LibraryListDetailScreen(
    navController: NavController,
    viewModel: LibraryListDetailViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is LibraryListDetailEffect.OnNavigateBack -> navController.popBackStack()
            is LibraryListDetailEffect.OnItemClicked -> {
                navController.navigate(Route.LibraryListDetail(effect.itemId))
            }
        }
    }

    LibraryListDetailContent(
        state = state,
        listener = viewModel
    )
}

@Composable
fun LibraryListDetailContent(
    state: LibraryListDetailUiState,
    listener: LibraryListDetailInteractionListener
) {
    val trackOptionsViewModel = LocalTrackOptionsViewModel.current

    val displayTitle = when (state.title) {
        "Favorites" -> stringResource(Res.string.favorites_title)
        "History" -> stringResource(Res.string.history_title)
        "Downloads" -> stringResource(Res.string.downloads_title)
        "Watchlist" -> stringResource(Res.string.watchlist_title)
        else -> state.title
    }

    Scaffold(
        topBar = {
            AppBar(
                onBackClick = listener::onBackClick,
                title = displayTitle
            )
        },
        backgroundColor = Theme.color.surfaces.surface
    ) { paddingValues ->
        RefreshBox(
            isRefreshing = state.isLoading && state.items.isNotEmpty(),
            onRefresh = listener::onRefresh,
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Theme.color.surfaces.surface)
            ) {
                if (state.isLoading && state.items.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        dev.sayed.uns.designsystem.components.CircularProgressIndicator()
                    }
                } else if (state.items.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        StateMessage(
                            imageDrawable = Res.drawable.img_happy_listen_dark,
                            title = "لا توجد عناصر",
                            description = "القائمة فارغة حالياً"
                        )
                    }
                } else {
                    if (state.title == "Watchlist") {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.items, key = { it.id }) { item ->
                                ListContainer(
                                    listName = item.title,
                                    numberOfItems = item.itemCount,
                                    onListClicked = { listener.onItemClick(item.id) }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.items, key = { it.id }) { item ->
                                val isPlaying = state.isPlaying && state.currentPlayingTrackId == item.id
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { dismissValue ->
                                        if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                            listener.onDeleteClick(item.id)
                                            false
                                        } else false
                                    }
                                )
                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
                                    enableDismissFromEndToStart = true,
                                    backgroundContent = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(vertical = 2.dp, horizontal = 4.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Theme.color.brand.primary)
                                                .alpha(dismissState.progress.coerceIn(0f, 1f))
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_trash),
                                                contentDescription = "حذف",
                                                tint = Theme.color.brand.onPrimary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                ) {
                                    if (state.title == "Downloads") {
                                        DownloadedTrackItem(
                                            title = item.title,
                                            reciterName = item.subtitle,
                                            riwayaOrType = item.durationOrInfo,
                                            surahNumber = item.surahNumber,
                                            isPlaying = isPlaying,
                                            onClick = { listener.onItemClick(item.id) }
                                        )
                                    } else {
                                        val downloadedTrack = state.downloadedTracksMap[item.id]
                                        TrackItem(
                                            title = item.title,
                                            subtitle = item.subtitle,
                                            duration = item.durationOrInfo,
                                            surahNumber = item.surahNumber,
                                            showReciterName = true,
                                            isPlaying = isPlaying,
                                            downloadStatus = downloadedTrack?.status,
                                            downloadProgress = downloadedTrack?.progressPercent,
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
                            }
                        }
                    }
                }
            }
        }

        if (state.showDeleteConfirmDialog) {
            BottomSheet(
                isVisible = true,
                onDismiss = listener::onDeleteDismiss
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.delete_download),
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface
                    )
                    Text(
                        text = stringResource(Res.string.confirm_delete_download),
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.surfaces.surfaceContainer)
                                .noRippleClickable(listener::onDeleteDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "إلغاء",
                                style = Theme.textStyle.title.mediumMedium14,
                                color = Theme.color.surfaces.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Theme.color.system.error)
                                .noRippleClickable(listener::onDeleteConfirm),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "حذف",
                                style = Theme.textStyle.title.mediumMedium14.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
