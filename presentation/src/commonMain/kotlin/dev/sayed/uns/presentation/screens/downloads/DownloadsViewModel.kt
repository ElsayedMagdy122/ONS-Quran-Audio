package dev.sayed.uns.presentation.screens.downloads

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.downloads.model.DownloadTrackUiState
import dev.sayed.uns.presentation.screens.downloads.model.DownloadsUiEffect
import dev.sayed.uns.presentation.screens.downloads.model.DownloadsUiState
import dev.sayed.uns.repository.DownloadRepository
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class DownloadsViewModel(
    private val downloadRepository: DownloadRepository
) : BaseViewModel<DownloadsUiState, DownloadsUiEffect>(DownloadsUiState()) {

    init {
        observeDownloads()
    }

    private fun observeDownloads() {
        downloadRepository.getDownloadedTracks()
            .onEach { list ->
                val uiList = list.map { track ->
                    val sizeMb = if (track.fileSizeBytes > 0) {
                        val mb = track.fileSizeBytes / 1_048_576.0
                        val scaled = (mb * 10).toLong()
                        val intPart = scaled / 10
                        val decPart = kotlin.math.abs(scaled % 10)
                        "$intPart.$decPart MB"
                    } else ""
                    DownloadTrackUiState(
                        trackId = track.trackId,
                        albumId = track.albumId,
                        surahNumber = track.surahNumber,
                        title = track.title,
                        reciterName = track.reciterName,
                        albumName = track.albumName,
                        imageUrl = track.imageUrl,
                        localFilePath = track.localFilePath,
                        status = track.status,
                        progressPercent = track.progressPercent,
                        fileSizeMb = sizeMb
                    )
                }
                updateState { it.copy(isLoading = false, downloads = uiList, errorMessage = null) }
            }
            .launchIn(viewModelScope)
    }

    fun onPauseClick(trackId: String) {
        viewModelScope.launch {
            downloadRepository.pauseDownload(trackId)
        }
    }

    fun onResumeClick(trackId: String) {
        viewModelScope.launch {
            try {
                downloadRepository.resumeDownload(trackId)
            } catch (e: Exception) {
                sendEffect(DownloadsUiEffect.ShowSnackbar(e.message ?: "فشل استكمال التحميل"))
            }
        }
    }

    fun onDeleteClick(trackId: String) {
        updateState { it.copy(showDeleteConfirmDialog = true, trackIdPendingDelete = trackId) }
    }

    fun onDeleteConfirm() {
        val trackId = screenState.value.trackIdPendingDelete ?: return
        updateState { it.copy(showDeleteConfirmDialog = false, trackIdPendingDelete = null) }
        viewModelScope.launch {
            try {
                downloadRepository.deleteDownload(trackId)
            } catch (e: Exception) {
                sendEffect(DownloadsUiEffect.ShowSnackbar(e.message ?: "فشل حذف التحميل"))
            }
        }
    }

    fun onDeleteDismiss() {
        updateState { it.copy(showDeleteConfirmDialog = false, trackIdPendingDelete = null) }
    }

    fun onCancelAllClick() {
        viewModelScope.launch {
            try {
                downloadRepository.cancelAllDownloads()
            } catch (e: Exception) {
                sendEffect(DownloadsUiEffect.ShowSnackbar(e.message ?: "فشل إلغاء التحميلات"))
            }
        }
    }

    fun onBackClick() {
        sendEffect(DownloadsUiEffect.NavigateBack)
    }
}
