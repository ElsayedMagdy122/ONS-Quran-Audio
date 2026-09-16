package dev.sayed.uns.data.repository

import dev.sayed.uns.data.remote.PlaylistRemoteDataSource
import dev.sayed.uns.data.mapper.toEntity
import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.entity.PlaylistItem
import dev.sayed.uns.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class PlaylistRepositoryImpl(
    private val remoteDataSource: PlaylistRemoteDataSource
) : PlaylistRepository {

    override fun getPlaylists(page: Int, pageSize: Int): Flow<List<Playlist>> = flow {
        val dtos = remoteDataSource.fetchPlaylists(page, pageSize)
        emit(dtos.mapNotNull { it.toEntity() })
    }

    override fun getPlaylistById(id: String): Flow<Playlist?> = flow {
        val dtos = remoteDataSource.fetchPlaylists(1, 50)
        emit(dtos.find { it.id == id }.toEntity())
    }

    override suspend fun createPlaylist(title: String, description: String?): Result<Playlist> {
        return try {
            val dto = remoteDataSource.createPlaylist(title, description)
            val entity = dto.toEntity()
            if (entity != null) Result.success(entity) else Result.failure(Exception("Mapping failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePlaylist(playlist: Playlist): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun deletePlaylist(id: String): Result<Unit> {
        return try {
            remoteDataSource.deletePlaylist(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addTrackToPlaylist(playlistId: String, trackId: String): Result<PlaylistItem> {
        return try {
            val dto = remoteDataSource.addTrack(playlistId, trackId)
            val entity = dto.toEntity()
            if (entity != null) Result.success(entity) else Result.failure(Exception("Mapping failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeTrackFromPlaylist(itemId: String): Result<Unit> {
        return Result.success(Unit)
    }
}
