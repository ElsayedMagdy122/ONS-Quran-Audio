package dev.sayed.uns.data.remote

import dev.sayed.uns.data.dto.playlist.PlaylistDto
import dev.sayed.uns.data.dto.playlist.PlaylistItemDto
import dev.sayed.uns.data.utils.safeCall
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns

class PlaylistRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun fetchPlaylists(page: Int, pageSize: Int): List<PlaylistDto> {
        val from = (page - 1) * pageSize
        val to = from + pageSize - 1
        return safeCall {
            supabaseClient.postgrest.from("playlists")
                .select(columns = Columns.ALL) {
                    range(from.toLong(), to.toLong())
                }
                .decodeList<PlaylistDto>()
        }
    }

    suspend fun createPlaylist(title: String, description: String?): PlaylistDto {
        val newPlaylist = PlaylistDto(
            id = "", 
            title = title,
            description = description,
            creatorId = "user_123",
            isSystemCurated = false,
            createdAt = 0L,
            updatedAt = 0L,
            items = emptyList()
        )
        return safeCall {
            supabaseClient.postgrest.from("playlists")
                .insert(newPlaylist) {
                    select()
                }
                .decodeSingle<PlaylistDto>()
        }
    }

    suspend fun deletePlaylist(id: String) {
        safeCall {
            supabaseClient.postgrest.from("playlists")
                .delete {
                    filter {
                        eq("id", id)
                    }
                }
        }
    }

    suspend fun addTrack(playlistId: String, trackId: String): PlaylistItemDto {
        throw Exception("Not implemented")
    }
}
