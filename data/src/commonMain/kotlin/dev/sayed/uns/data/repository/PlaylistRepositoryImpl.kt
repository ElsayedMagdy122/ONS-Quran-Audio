package dev.sayed.uns.data.repository

import dev.sayed.uns.data.local.PreferencesManager
import dev.sayed.uns.data.local.dao.CustomPlaylistDao
import dev.sayed.uns.data.local.dao.CustomPlaylistTrackDao
import dev.sayed.uns.data.local.entity.CustomPlaylistEntity
import dev.sayed.uns.data.local.entity.CustomPlaylistTrackEntity
import dev.sayed.uns.data.mapper.toEntity
import dev.sayed.uns.data.remote.PlaylistRemoteDataSource
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class PlaylistRepositoryImpl(
    private val remoteDataSource: PlaylistRemoteDataSource,
    private val preferencesManager: PreferencesManager,
    private val customPlaylistDao: CustomPlaylistDao,
    private val customPlaylistTrackDao: CustomPlaylistTrackDao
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

    override fun getCustomPlaylists(): Flow<List<Playlist>> {
        return combine(
            customPlaylistDao.getCustomPlaylists(),
            preferencesManager.isArabicFlow
        ) { list, _ ->
            list.map { entity ->
                Playlist(
                    id = entity.id,
                    title = entity.title,
                    description = null,
                    coverImageUrl = null,
                    creatorId = "USER",
                    isSystemCurated = false,
                    createdAt = entity.timestamp,
                    updatedAt = entity.timestamp,
                    items = emptyList()
                )
            }
        }
    }

    override suspend fun createCustomPlaylist(title: String) {
        customPlaylistDao.upsertPlaylist(
            CustomPlaylistEntity(
                id = kotlin.random.Random.nextLong().toString(),
                title = title,
                itemCount = 0,
                timestamp = getCurrentTimeMillis()
            )
        )
    }

    override suspend fun deleteCustomPlaylist(playlistId: String) {
        customPlaylistTrackDao.deleteTracksForPlaylist(playlistId)
        customPlaylistDao.deletePlaylist(playlistId)
    }

    override suspend fun addTrackToPlaylist(playlistId: String, track: SurahTrack) {
        customPlaylistTrackDao.insertTrack(
            CustomPlaylistTrackEntity(
                id = "${playlistId}_${track.id}",
                playlistId = playlistId,
                trackId = track.id,
                title = track.titleArabic,
                subtitle = track.titleEnglish,
                albumId = track.albumId,
                surahNumber = track.surahNumber,
                audioUrl = track.audioUrl,
                durationMs = track.durationMs,
                coverImageUrl = track.album?.coverImageUrl,
                addedAt = getCurrentTimeMillis()
            )
        )
    }

    override suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        customPlaylistTrackDao.removeTrack(playlistId, trackId)
    }

    override fun getPlaylistsContainingTrack(trackId: String): Flow<List<String>> {
        return customPlaylistTrackDao.getPlaylistsContainingTrack(trackId)
    }

    override fun getTracksByCustomPlaylist(playlistId: String): Flow<List<SurahTrack>> {
        return customPlaylistTrackDao.getTracksByPlaylist(playlistId).map { entities ->
            entities.map { entity ->
                SurahTrack(
                    id = entity.trackId,
                    albumId = entity.albumId,
                    surahNumber = entity.surahNumber,
                    titleArabic = entity.title,
                    titleEnglish = entity.subtitle,
                    audioUrl = entity.audioUrl,
                    durationMs = entity.durationMs,
                    hasVerseTiming = false,
                    verseTimings = null,
                    album = null
                )
            }
        }
    }
}
