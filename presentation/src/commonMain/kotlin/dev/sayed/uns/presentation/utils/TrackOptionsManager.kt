package dev.sayed.uns.presentation.utils

import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.presentation.screens.album_detail.model.AlbumDetailTrackUiState
import dev.sayed.uns.presentation.screens.library.detail.LibraryDetailItemUiState
import dev.sayed.uns.presentation.screens.library.model.LibraryItemUiState
import dev.sayed.uns.presentation.screens.player.model.PlayerTrackUiState
import dev.sayed.uns.presentation.screens.search.model.SearchTrackUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TrackOptionsManager {
    private val _isOptionsBottomSheetOpen = MutableStateFlow(false)
    val isOptionsBottomSheetOpen: StateFlow<Boolean> = _isOptionsBottomSheetOpen.asStateFlow()

    private val _isPlaylistSelectionOpen = MutableStateFlow(false)
    val isPlaylistSelectionOpen: StateFlow<Boolean> = _isPlaylistSelectionOpen.asStateFlow()

    private val _selectedTrack = MutableStateFlow<SurahTrack?>(null)
    val selectedTrack: StateFlow<SurahTrack?> = _selectedTrack.asStateFlow()

    fun openOptions(
        id: String,
        albumId: String,
        surahNumber: Int,
        title: String,
        artist: String,
        imageUrl: String,
        audioUrl: String,
        durationMs: Long,
        albumName: String? = null
    ) {
        val surahTrack = SurahTrack(
            id = id,
            albumId = albumId,
            surahNumber = surahNumber,
            titleArabic = title,
            titleEnglish = title,
            audioUrl = audioUrl,
            durationMs = durationMs,
            hasVerseTiming = false,
            verseTimings = null,
            album = RecitationAlbum(
                id = albumId,
                reciterId = "",
                riwaya = Riwaya("", "", "", null),
                titleArabic = albumName ?: title,
                titleEnglish = albumName ?: title,
                coverImageUrl = imageUrl,
                surahsCount = 114,
                type = "",
                serverApiId = null,
                reciter = Reciter(
                    id = "",
                    nameArabic = artist,
                    nameEnglish = artist,
                    photoUrl = imageUrl,
                    bio = null,
                    country = null
                )
            )
        )
        _selectedTrack.value = surahTrack
        _isOptionsBottomSheetOpen.value = true
    }

    fun openOptions(track: SurahTrack) {
        _selectedTrack.value = track
        _isOptionsBottomSheetOpen.value = true
    }

    fun openOptions(track: PlayerTrackUiState) {
        openOptions(
            id = track.id,
            albumId = track.albumId,
            surahNumber = track.surahNumber,
            title = track.title,
            artist = track.artist,
            imageUrl = track.imageUrl,
            audioUrl = track.audioUrl,
            durationMs = track.durationMs,
            albumName = track.albumName
        )
    }

    fun openOptions(track: AlbumDetailTrackUiState) {
        openOptions(
            id = track.id,
            albumId = track.albumId,
            surahNumber = track.surahNumber,
            title = track.title,
            artist = track.artist,
            imageUrl = track.imageUrl,
            audioUrl = track.audioUrl,
            durationMs = track.durationMs,
            albumName = track.albumName
        )
    }

    fun openOptions(track: SearchTrackUiState) {
        openOptions(
            id = track.id,
            albumId = track.albumId,
            surahNumber = track.surahNumber,
            title = track.title,
            artist = track.artist,
            imageUrl = track.imageUrl,
            audioUrl = track.audioUrl,
            durationMs = track.durationMs,
            albumName = track.albumName
        )
    }

    fun openOptions(track: LibraryDetailItemUiState) {
        openOptions(
            id = track.id,
            albumId = track.albumId,
            surahNumber = track.surahNumber,
            title = track.title,
            artist = track.subtitle,
            imageUrl = "",
            audioUrl = track.audioUrl,
            durationMs = 0L,
            albumName = null
        )
    }

    fun openOptions(track: LibraryItemUiState) {
        openOptions(
            id = track.id,
            albumId = track.albumId,
            surahNumber = track.surahNumber,
            title = track.title,
            artist = track.subtitle,
            imageUrl = track.imageUrl ?: "",
            audioUrl = track.audioUrl,
            durationMs = 0L,
            albumName = null
        )
    }

    fun closeOptions() {
        _isOptionsBottomSheetOpen.value = false
    }

    fun openPlaylistSelection() {
        _isOptionsBottomSheetOpen.value = false
        _isPlaylistSelectionOpen.value = true
    }

    fun closePlaylistSelection() {
        _isPlaylistSelectionOpen.value = false
    }
}
