package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.datasources.remote.dto.playlist.PlaylistDto
import dev.sayed.uns.data.datasources.remote.dto.playlist.PlaylistItemDto
import dev.sayed.uns.data.datasources.remote.dto.track.SurahTrackDto
import dev.sayed.uns.data.utils.safeCall
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class PlaylistRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun fetchRandomSystemPlaylists(limit: Int): List<PlaylistDto> {
        return safeCall {
            try {
                val result = supabaseClient.postgrest.rpc("get_system_playlists", buildJsonObject {
                    put("p_limit", limit)
                }).decodeList<PlaylistDto>()
                println("UNS_DEBUG: fetchRandomSystemPlaylists via RPC count: ${result.size}")
                result
            } catch (e: Exception) {
                println("UNS_DEBUG: fetchRandomSystemPlaylists RPC failed, trying direct select: ${e.message}")
                val result = supabaseClient.postgrest.from("playlists")
                    .select(columns = Columns.raw("*, playlist_items(*, tracks(*, albums(*, reciters(*), riwayas(*))))")) {
                        filter {
                            eq("is_system_curated", true)
                        }
                        limit(limit.toLong())
                    }
                    .decodeList<PlaylistDto>()
                println("UNS_DEBUG: fetchRandomSystemPlaylists direct count: ${result.size}")
                result
            }
        }
    }

    suspend fun fetchPlaylistById(playlistId: String): PlaylistDto? {
        return safeCall {
            supabaseClient.postgrest.from("playlists")
                .select(columns = Columns.raw("*, playlist_items(*, tracks(*, albums(*, reciters(*), riwayas(*))))")) {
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
                    columns = Columns.raw("*, tracks:track_id(*, albums(*, reciters(*), riwayas(*)))")
                ) {
                    filter {
                        eq("playlist_id", playlistId)
                    }
                    range(from.toLong(), to.toLong())
                }
                .decodeList<PlaylistItemDto>()
            val result = items.mapNotNull { it.track }
            println("UNS_DEBUG: fetchTracksByPlaylist count: ${result.size}")
            result
        }
    }
}
