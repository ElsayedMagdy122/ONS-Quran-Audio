package dev.sayed.uns.presentation.screens.home

import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.mapper.toUiState
import dev.sayed.uns.presentation.screens.home.model.HomeUiEffect
import dev.sayed.uns.presentation.screens.home.model.HomeUiState
import dev.sayed.uns.repository.AlbumRepository
import dev.sayed.uns.repository.PlaylistRepository
import dev.sayed.uns.repository.ReciterRepository
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.*

class HomeViewModel(
    private val albumRepository: AlbumRepository,
    private val trackRepository: TrackRepository,
    private val reciterRepository: ReciterRepository,
    private val playlistRepository: PlaylistRepository,
) : BaseViewModel<HomeUiState, HomeUiEffect>(HomeUiState()) {

    private var domainReciters: List<Reciter> = emptyList()
    private var domainAlbums: List<RecitationAlbum> = emptyList()
    private var domainTracks: List<SurahTrack> = emptyList()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        fetchReciters()
        fetchPlaylists()
        fetchAlbums()
        fetchTracks()
    }

    private fun fetchReciters() {
        tryToCall(
            block = { reciterRepository.getReciters(page = 1, pageSize = 20).first() },
            onSuccess = { list ->
                println("DEBUG FETCH RECITERS SUCCESS: ${list.size} items")
                domainReciters = list
                updateState { it.copy(isRecitersLoading = false) }
                syncHomeState()
            },
            onError = { e ->
                println("DEBUG FETCH RECITERS ERROR: ${e.message}")
                e.printStackTrace()
                updateState { it.copy(isRecitersLoading = false) }
                sendEffect(HomeUiEffect.ShowError(e.message ?: "Unknown error"))
            },
            onStart = { updateState { it.copy(isRecitersLoading = true) } }
        )
    }

    private fun fetchPlaylists() {
        tryToCall(
            block = { playlistRepository.getPlaylists(page = 1, pageSize = 20).first() },
            onSuccess = { list ->
                println("DEBUG FETCH PLAYLISTS SUCCESS: ${list.size} items")
                updateState { it.copy(playlists = list.map { p -> p.toUiState() }, isPlaylistsLoading = false) }
            },
            onError = { e ->
                println("DEBUG FETCH PLAYLISTS ERROR: ${e.message}")
                e.printStackTrace()
                updateState { it.copy(isPlaylistsLoading = false) }
            },
            onStart = { updateState { it.copy(isPlaylistsLoading = true) } }
        )
    }

    private fun fetchAlbums() {
        tryToCall(
            block = { albumRepository.getAllAlbums(page = 1, pageSize = 20).first() },
            onSuccess = { list ->
                println("DEBUG FETCH ALBUMS SUCCESS: ${list.size} items")
                domainAlbums = list
                updateState { it.copy(isAlbumsLoading = false) }
                syncHomeState()
            },
            onError = { e ->
                println("DEBUG FETCH ALBUMS ERROR: ${e.message}")
                e.printStackTrace()
                updateState { it.copy(isAlbumsLoading = false) }
            },
            onStart = { updateState { it.copy(isAlbumsLoading = true) } }
        )
    }

    private fun fetchTracks() {
        tryToCall(
            block = { trackRepository.getAllTracks(page = 1, pageSize = 20).first() },
            onSuccess = { list ->
                println("DEBUG FETCH TRACKS SUCCESS: ${list.size} items")
                domainTracks = list
                updateState { it.copy(isTracksLoading = false) }
                syncHomeState()
            },
            onError = { e ->
                println("DEBUG FETCH TRACKS ERROR: ${e.message}")
                e.printStackTrace()
                updateState { it.copy(isTracksLoading = false) }
            },
            onStart = { updateState { it.copy(isTracksLoading = true) } }
        )
    }

    private fun syncHomeState() {
        updateState { currentState ->
            val uiReciters = domainReciters.map { it.toUiState() }

            val uiAlbums = domainAlbums.map { album ->
                val reciter = domainReciters.find { it.id == album.reciterId }
                album.toUiState(reciter)
            }

            val uiTracks = domainTracks.map { track ->
                val album = domainAlbums.find { it.id == track.albumId }
                val reciter = domainReciters.find { it.id == album?.reciterId }
                track.toUiState(
                    reciterName = reciter?.nameArabic ?: "قارئ غير معروف",
                    reciterImage = reciter?.photoUrl ?: "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg"
                )
            }

            currentState.copy(
                reciters = uiReciters,
                albums = uiAlbums,
                tracks = uiTracks
            )
        }
    }
}
