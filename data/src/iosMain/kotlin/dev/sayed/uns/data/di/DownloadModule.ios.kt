package dev.sayed.uns.data.di

import dev.sayed.uns.entity.DownloadedTrack
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.koin.core.module.Module
import org.koin.dsl.module

private class IosDownloadRepositoryStub : DownloadRepository {
    override fun getDownloadedTracks(): Flow<List<DownloadedTrack>> = flowOf(emptyList())
    override fun getDownloadStatus(trackId: String): Flow<DownloadStatus?> = flowOf(null)
    override fun getDownloadProgress(trackId: String): Flow<Int?> = flowOf(null)
    override suspend fun downloadTrack(track: SurahTrack): Result<Unit> = Result.success(Unit)
    override suspend fun downloadPlaylist(tracks: List<SurahTrack>): Result<Unit> = Result.success(Unit)
    override suspend fun pauseDownload(trackId: String) {}
    override suspend fun resumeDownload(trackId: String) {}
    override suspend fun cancelDownload(trackId: String) {}
    override suspend fun deleteDownload(trackId: String) {}
    override fun canDownloadPlaylist(): Boolean = true
    override suspend fun checkStorageAvailability(requiredBytes: Long): Boolean = true
    override suspend fun getDownloadedTrack(trackId: String): DownloadedTrack? = null
    override suspend fun getValidLocalAudioPath(trackId: String): String? = null
}

actual val downloadModule: Module = module {
    single<DownloadRepository> { IosDownloadRepositoryStub() }
}
