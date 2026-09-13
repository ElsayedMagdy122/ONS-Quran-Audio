package dev.sayed.uns.repository

import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.entity.SurahTrack
import kotlinx.coroutines.flow.Flow

/**
 * Manages Quran recitations, including reciters, narration styles (Riwayas), albums, and tracks.
 */
interface RecitationRepository {
    fun getReciters(): Flow<List<Reciter>>
    fun getReciterById(id: String): Flow<Reciter?>
    fun getRiwayas(): Flow<List<Riwaya>>
    fun getAlbumsByReciter(reciterId: String): Flow<List<RecitationAlbum>>
    fun getAlbumById(id: String): Flow<RecitationAlbum?>
    fun getTracksByAlbum(albumId: String): Flow<List<SurahTrack>>
    fun getTrackById(id: String): Flow<SurahTrack?>
}
