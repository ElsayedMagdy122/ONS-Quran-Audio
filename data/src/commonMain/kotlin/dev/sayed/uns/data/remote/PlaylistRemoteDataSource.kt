package dev.sayed.uns.data.remote

import dev.sayed.uns.data.dto.playlist.PlaylistDto
import dev.sayed.uns.data.utils.safeCall
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest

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
}
