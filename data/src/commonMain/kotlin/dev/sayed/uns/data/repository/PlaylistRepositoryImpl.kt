package dev.sayed.uns.data.repository

import dev.sayed.uns.data.local.PreferencesManager
import dev.sayed.uns.data.mapper.toEntity
import dev.sayed.uns.data.remote.PlaylistRemoteDataSource
import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class PlaylistRepositoryImpl(
    private val remoteDataSource: PlaylistRemoteDataSource,
    private val preferencesManager: PreferencesManager
) : PlaylistRepository {

    override fun getRandomSystemPlaylists(limit: Int): Flow<List<Playlist>> = flow {
        val dtos = remoteDataSource.fetchRandomSystemPlaylists(limit)
        emit(dtos.mapNotNull { it.toEntity(preferencesManager.isArabic()) })
    }

    override fun getPlaylistDetails(playlistId: String): Flow<Playlist?> = flow {
        val dto = remoteDataSource.fetchPlaylistById(playlistId)
        emit(dto?.toEntity(preferencesManager.isArabic()))
    }

    override fun getTracksByPlaylist(playlistId: String, page: Int, pageSize: Int): Flow<List<SurahTrack>> = flow {
        val dtos = remoteDataSource.fetchTracksByPlaylist(playlistId, page, pageSize)
        emit(dtos.mapNotNull { it.toEntity(preferencesManager.isArabic()) })
    }
}
