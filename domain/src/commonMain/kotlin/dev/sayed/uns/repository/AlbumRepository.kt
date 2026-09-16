package dev.sayed.uns.repository

import dev.sayed.uns.entity.RecitationAlbum
import kotlinx.coroutines.flow.Flow

interface AlbumRepository {
    fun getAlbumsByReciter(reciterId: String, page: Int = 1, pageSize: Int = 20): Flow<List<RecitationAlbum>>
    fun getAllAlbums(page: Int = 1, pageSize: Int = 20): Flow<List<RecitationAlbum>>
    fun getAlbumById(id: String): Flow<RecitationAlbum?>
}
