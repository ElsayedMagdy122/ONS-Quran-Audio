package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.FavoriteTrackDao
import dev.sayed.uns.data.mapper.toSurahTrack
import dev.sayed.uns.data.mapper.toFavoriteTrackEntity
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class FavoriteRepositoryImpl(
    private val favoriteTrackDao: FavoriteTrackDao,
    private val preferencesManager: PreferencesManager
) : FavoriteRepository {

    override fun getFavoriteTracks(): Flow<List<SurahTrack>> {
        return combine(
            favoriteTrackDao.getFavoriteTracks(),
            preferencesManager.isArabicFlow
        ) { list, isArabic ->
            list.map { it.toSurahTrack(isArabic) }
        }
    }

    override fun isFavorite(trackId: String, albumId: String): Flow<Boolean> {
        return favoriteTrackDao.isFavorite(trackId)
    }

    override suspend fun addToFavorites(track: SurahTrack) {
        favoriteTrackDao.upsertFavoriteTrack(
            track.toFavoriteTrackEntity(getCurrentTimeMillis())
        )
    }

    override suspend fun removeFromFavorites(trackId: String, albumId: String) {
        favoriteTrackDao.deleteFavoriteTrack(trackId)
    }

    override suspend fun getFavoriteTracksPage(page: Int, pageSize: Int): List<SurahTrack> {
        val limit = pageSize
        val offset = (page - 1) * pageSize
        val isArabic = preferencesManager.isArabic()
        return favoriteTrackDao.getFavoriteTracksPage(limit, offset).map {
            it.toSurahTrack(isArabic)
        }
    }
}
