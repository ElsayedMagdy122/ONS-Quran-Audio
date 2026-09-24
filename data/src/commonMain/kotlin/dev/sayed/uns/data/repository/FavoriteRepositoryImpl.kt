package dev.sayed.uns.data.repository

import dev.sayed.uns.data.local.PreferencesManager
import dev.sayed.uns.data.local.UnsDatabase
import dev.sayed.uns.data.local.entity.toDomain
import dev.sayed.uns.data.local.entity.toFavoriteEntity
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class FavoriteRepositoryImpl(
    private val database: UnsDatabase,
    private val preferencesManager: PreferencesManager
) : FavoriteRepository {

    override fun getFavoriteTracks(): Flow<List<SurahTrack>> {
        return combine(
            database.favoriteTrackDao().getFavoriteTracks(),
            preferencesManager.isArabicFlow
        ) { list, isArabic ->
            list.map { it.toDomain(isArabic) }
        }
    }

    override fun isFavorite(trackId: String, albumId: String): Flow<Boolean> {
        return database.favoriteTrackDao().isFavorite(trackId, albumId)
    }

    override suspend fun addToFavorites(track: SurahTrack) {
        database.favoriteTrackDao().upsertFavoriteTrack(
            track.toFavoriteEntity(getCurrentTimeMillis())
        )
    }

    override suspend fun removeFromFavorites(trackId: String, albumId: String) {
        database.favoriteTrackDao().deleteFavoriteTrack(trackId, albumId)
    }

    override suspend fun getFavoriteTracksPage(page: Int, pageSize: Int): List<SurahTrack> {
        val limit = pageSize
        val offset = (page - 1) * pageSize
        val isArabic = preferencesManager.isArabic()
        return database.favoriteTrackDao().getFavoriteTracksPage(limit, offset).map {
            it.toDomain(isArabic)
        }
    }
}
