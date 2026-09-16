package dev.sayed.uns.data.remote

import dev.sayed.uns.data.dto.album.RecitationAlbumDto
import dev.sayed.uns.data.dto.track.SurahTrackDto
import dev.sayed.uns.data.utils.safeCall
import dev.sayed.uns.entity.VerseTiming
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns

class RecitationRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun getVerseTimings(surahId: Int, reciterName: String): List<VerseTiming> {
        return safeCall {
            val tracks = supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.ALL) {
                    filter {
                        eq("surahNumber", surahId)
                    }
                }
                .decodeList<SurahTrackDto>()
            val trackDto = tracks.firstOrNull()
            trackDto?.verseTimings?.map {
                VerseTiming(
                    verseNumber = it.verseNumber,
                    startTimeMs = it.startTimeMs,
                    endTimeMs = it.endTimeMs
                )
            } ?: emptyList()
        }
    }

    suspend fun fetchAlbums(reciterId: String, page: Int, pageSize: Int): List<RecitationAlbumDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*)")) {
                    filter {
                        eq("reciterId", reciterId)
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<RecitationAlbumDto>()
        }
    }

    suspend fun fetchAllAlbums(page: Int, pageSize: Int): List<RecitationAlbumDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("albums")
                .select(columns = Columns.raw("*, riwayas(*)")) {
                    range(from.toLong(), to.toLong())
                }
                .decodeList<RecitationAlbumDto>()
        }
    }

    suspend fun fetchTracks(albumId: String, page: Int, pageSize: Int): List<SurahTrackDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.ALL) {
                    filter {
                        eq("albumId", albumId)
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<SurahTrackDto>()
        }
    }

    suspend fun fetchAllTracks(page: Int, pageSize: Int): List<SurahTrackDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("tracks")
                .select(columns = Columns.ALL) {
                    range(from.toLong(), to.toLong())
                }
                .decodeList<SurahTrackDto>()
        }
    }
}
