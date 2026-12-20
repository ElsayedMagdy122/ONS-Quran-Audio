package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.CatalogCacheDao
import dev.sayed.uns.data.datasources.local.dao.CustomPlaylistDao
import dev.sayed.uns.data.datasources.local.dao.CustomPlaylistTrackDao
import dev.sayed.uns.data.datasources.local.entity.CustomPlaylistEntity
import dev.sayed.uns.data.datasources.local.entity.CustomPlaylistTrackEntity
import dev.sayed.uns.data.mapper.toPlaylistCacheEntity
import dev.sayed.uns.data.mapper.toPlaylist
import dev.sayed.uns.data.mapper.toSurahTrack
import dev.sayed.uns.data.datasources.remote.PlaylistRemoteDataSource
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.data.utils.offlineFirstCall
import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.entity.PlaylistItem
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

class PlaylistRepositoryImpl(
    private val remoteDataSource: PlaylistRemoteDataSource,
    private val catalogCacheDao: CatalogCacheDao,
    private val preferencesManager: PreferencesManager,
    private val customPlaylistDao: CustomPlaylistDao,
    private val customPlaylistTrackDao: CustomPlaylistTrackDao
) : PlaylistRepository {

    override fun getRandomSystemPlaylists(limit: Int): Flow<List<Playlist>> = flow {
        println("UNS_DEBUG: PlaylistRepositoryImpl - getRandomSystemPlaylists called")
        val isArabic = preferencesManager.isArabic()
        val isSubscribed = preferencesManager.isSubscribedFlow.value
        val playlists = offlineFirstCall(
            fetchRemote = { 
                println("UNS_DEBUG: PlaylistRepositoryImpl - fetching remote system playlists...")
                remoteDataSource.fetchRandomSystemPlaylists(limit).also {
                    println("UNS_DEBUG: PlaylistRepositoryImpl - remote system playlists fetched: ${it.size}")
                }
            },
            saveCache = { dtos ->
                println("UNS_DEBUG: PlaylistRepositoryImpl - saving system playlists to cache: ${dtos.size}")
                catalogCacheDao.upsertPlaylists(dtos.map { dto -> dto.toPlaylistCacheEntity() })
            },
            fetchCache = { 
                println("UNS_DEBUG: PlaylistRepositoryImpl - fetching system playlists from cache...")
                catalogCacheDao.getCachedSystemPlaylists().map { it.toPlaylist() }.also {
                    println("UNS_DEBUG: PlaylistRepositoryImpl - cached system playlists count: ${it.size}")
                }
            },
            mapRemote = { dtos -> dtos.mapNotNull { it.toPlaylist(isArabic) } },
            isCacheEnabled = isSubscribed
        )
        println("UNS_DEBUG: PlaylistRepositoryImpl - emitting playlists count: ${playlists.size}")
        emit(playlists)
    }

    override fun getPlaylistDetails(playlistId: String): Flow<Playlist?> = flow {
        val isArabic = preferencesManager.isArabic()
        val isSubscribed = preferencesManager.isSubscribedFlow.value
        val playlist = offlineFirstCall(
            fetchRemote = { remoteDataSource.fetchPlaylistById(playlistId) },
            saveCache = { dto -> dto?.let { catalogCacheDao.upsertPlaylists(listOf(it.toPlaylistCacheEntity())) } },
            fetchCache = { 
                catalogCacheDao.getCachedSystemPlaylists().find { it.id == playlistId }?.toPlaylist()
            },
            mapRemote = { dto -> dto?.toPlaylist(isArabic) },
            isCacheEnabled = isSubscribed
        )
        emit(playlist)
    }

    override fun getTracksByPlaylist(playlistId: String, page: Int, pageSize: Int): Flow<List<SurahTrack>> = flow {
        val dtos = remoteDataSource.fetchTracksByPlaylist(playlistId, page, pageSize)
        emit(dtos.mapNotNull { it.toSurahTrack(preferencesManager.isArabic()) })
    }

    override fun getCustomPlaylists(): Flow<List<Playlist>> {
        return combine(
            customPlaylistDao.getCustomPlaylists(),
            customPlaylistTrackDao.getAllTracks(),
            preferencesManager.isArabicFlow
        ) { playlists, allTracks, _ ->
            playlists.map { entity ->
                val playlistTracks = allTracks.filter { it.playlistId == entity.id }
                Playlist(
                    id = entity.id,
                    title = entity.title,
                    description = null,
                    coverImageUrl = playlistTracks.firstOrNull()?.coverImageUrl,
                    ownerId = null,
                    isSystemCurated = false,
                    createdAt = entity.timestamp,
                    updatedAt = entity.timestamp,
                    items = playlistTracks.map { trackEntity ->
                        PlaylistItem(
                            id = trackEntity.id,
                            playlistId = trackEntity.playlistId,
                            track = SurahTrack(
                                id = trackEntity.trackId,
                                albumId = trackEntity.albumId,
                                surahNumber = trackEntity.surahNumber,
                                title = trackEntity.title,
                                audioUrl = trackEntity.audioUrl,
                                durationMs = trackEntity.durationMs,
                                hasVerseTiming = false,
                                verseTimings = null,
                                album = RecitationAlbum(
                                    id = trackEntity.albumId,
                                    reciterId = "",
                                    riwaya = Riwaya("", ""),
                                    title = trackEntity.subtitle,
                                    coverImageUrl = trackEntity.coverImageUrl ?: "",
                                    surahsCount = 114,
                                    type = "",
                                    externalId = null,
                                    reciter = Reciter(
                                        id = "",
                                        name = trackEntity.subtitle,
                                        photoUrl = trackEntity.coverImageUrl ?: "",
                                        bio = null,
                                        country = null
                                    )
                                )
                            ),
                            addedAt = trackEntity.addedAt
                        )
                    }
                )
            }
        }
    }

    override suspend fun createCustomPlaylist(title: String) {
        customPlaylistDao.upsertPlaylist(
            CustomPlaylistEntity(
                id = Random.nextLong().toString(),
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
                title = track.title,
                subtitle = track.album?.reciter?.name ?: "",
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
                    title = entity.title,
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
