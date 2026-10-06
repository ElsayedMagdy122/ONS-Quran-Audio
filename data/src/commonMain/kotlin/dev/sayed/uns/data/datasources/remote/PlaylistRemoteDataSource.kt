package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.datasources.remote.dto.playlist.PlaylistDto
import dev.sayed.uns.data.datasources.remote.dto.playlist.PlaylistItemDto
import dev.sayed.uns.data.datasources.remote.dto.track.SurahTrackDto
import dev.sayed.uns.data.utils.safeCall
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns

class PlaylistRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun fetchRandomSystemPlaylists(limit: Int): List<PlaylistDto> {
        return safeCall {
            supabaseClient.postgrest.from("playlists")
                .select {
                    filter {
                        eq("isSystemCurated", true)
                    }
                    limit(limit.toLong())
                }
                .decodeList<PlaylistDto>()
        }
    }

    suspend fun fetchPlaylistById(playlistId: String): PlaylistDto? {
        return safeCall {
            supabaseClient.postgrest.from("playlists")
                .select {
                    filter {
                        eq("id", playlistId)
                    }
                }
                .decodeSingleOrNull<PlaylistDto>()
        }
    }

    suspend fun fetchTracksByPlaylist(playlistId: String, page: Int, pageSize: Int): List<SurahTrackDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            val items = supabaseClient.postgrest.from("playlist_items")
                .select(
                    columns = Columns.raw("*, tracks:trackId(*, albums(*, reciters(*), riwayas(*)))")
                ) {
                    filter {
                        eq("playlistId", playlistId)
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<PlaylistItemDto>()
            items.mapNotNull { it.track }
        }
    }
}
