package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.datasources.remote.dto.stats.PlayEventDto
import dev.sayed.uns.data.datasources.remote.dto.user.UserDto
import dev.sayed.uns.data.mapper.toUser
import dev.sayed.uns.data.utils.safeCall
import dev.sayed.uns.entity.User
import dev.sayed.uns.exception.AppException
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class UserRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun signUp(
        name: String,
        email: String,
        password: String,
        profilePictureUrl: String?,
        profileImageBytes: ByteArray? = null
    ): User {
        return safeCall {
            supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.data = buildJsonObject {
                    put("name", JsonPrimitive(name))
                    if (profilePictureUrl != null) {
                        put("profile_picture_url", JsonPrimitive(profilePictureUrl))
                    }
                }
            }

            val authUser = supabaseClient.auth.currentUserOrNull()
                ?: throw AppException.AuthException("Sign up failed or requires email confirmation")

            var finalAvatarUrl = profilePictureUrl

            if (profileImageBytes != null && profileImageBytes.isNotEmpty()) {
                try {
                    val fileName = "${authUser.id}.webp"
                    supabaseClient.storage.from("avatars").upload(fileName, profileImageBytes) {
                        upsert = true
                    }
                    finalAvatarUrl = supabaseClient.storage.from("avatars").publicUrl(fileName)
                } catch (e: Exception) {
                    println("UNS_DEBUG: Upload avatar failed: ${e.message}")
                }
            }

            val userDto = UserDto(
                id = authUser.id,
                name = name,
                profilePictureUrl = finalAvatarUrl ?: authUser.userMetadata?.get("avatar_url")?.toString()?.removeSurrounding("\""),
                createdAt = 0L
            )

            try {
                supabaseClient.postgrest.from("users").upsert(userDto)
            } catch (_: Exception) {
                // Ignore if database trigger already inserted the user
            }

            userDto.toUser(email = authUser.email ?: email)
        }
    }

    suspend fun signIn(email: String, password: String): User {
        return safeCall {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }

            getCurrentUser() ?: throw AppException.AuthException.UserNotFoundException()
        }
    }

    suspend fun getCurrentUser(): User? {
        return safeCall {
            val authUser = supabaseClient.auth.currentUserOrNull() ?: return@safeCall null
            val userDto = try {
                supabaseClient.postgrest.from("users")
                    .select { filter { eq("id", authUser.id) } }
                    .decodeSingleOrNull<UserDto>()
            } catch (_: Exception) {
                null
            }

            val name = userDto?.name ?: authUser.userMetadata?.get("name")?.toString()?.removeSurrounding("\"") ?: authUser.email.orEmpty()
            val avatar = userDto?.profilePictureUrl ?: authUser.userMetadata?.get("avatar_url")?.toString()?.removeSurrounding("\"")

            User(
                id = authUser.id,
                name = name,
                email = authUser.email.orEmpty(),
                profilePictureUrl = avatar,
                createdAt = userDto?.createdAt ?: 0L,
                isSubscribed = userDto?.isSubscribed ?: false,
                subscriptionExpiry = userDto?.subscriptionExpiry,
                isBanned = userDto?.isBanned ?: false
            )
        }
    }

    suspend fun updateSubscriptionStatus(
        userId: String,
        isSubscribed: Boolean,
        expiryMs: Long? = null
    ) {
        safeCall {
            val payload = buildJsonObject {
                put("is_subscribed", JsonPrimitive(isSubscribed))
                if (expiryMs != null) {
                    put("subscription_expiry", JsonPrimitive(expiryMs))
                }
            }
            supabaseClient.postgrest.from("users").update(payload) {
                filter { eq("id", userId) }
            }
        }
    }

    suspend fun setUserBanned(userId: String, isBanned: Boolean) {
        safeCall {
            val payload = buildJsonObject {
                put("is_banned", JsonPrimitive(isBanned))
            }
            supabaseClient.postgrest.from("users").update(payload) {
                filter { eq("id", userId) }
            }
        }
    }

    suspend fun signOut() {
        safeCall {
            supabaseClient.auth.signOut()
        }
    }

    suspend fun updateProfile(name: String, profilePictureUrl: String?): User {
        return safeCall {
            val authUser = supabaseClient.auth.currentUserOrNull()
                ?: throw AppException.AuthException.UserNotFoundException()

            val updated = mapOf(
                "name" to name,
                "profile_picture_url" to (profilePictureUrl ?: "")
            )
            supabaseClient.postgrest.from("users").update(updated) {
                filter { eq("id", authUser.id) }
            }

            getCurrentUser() ?: throw AppException.AuthException.UserNotFoundException()
        }
    }

    suspend fun logPlayEvent(trackId: String, listenedSeconds: Int) {
        safeCall {
            val authUser = supabaseClient.auth.currentUserOrNull()
            println("UNS_DEBUG: logPlayEvent -> trackId=$trackId, userId=${authUser?.id}, listenedSeconds=$listenedSeconds")
            val playEvent = PlayEventDto(
                trackId = trackId,
                userId = authUser?.id,
                listenedSeconds = listenedSeconds
            )
            supabaseClient.postgrest.from("play_events").insert(playEvent)
            println("UNS_DEBUG: logPlayEvent -> SUCCESS inserted into Supabase!")
        }
    }

    suspend fun fetchUserLeaderboard(limit: Int = 20): List<dev.sayed.uns.data.datasources.remote.dto.stats.UserLeaderboardDto> {
        return safeCall {
            try {
                supabaseClient.postgrest.from("user_leaderboard")
                    .select(columns = io.github.jan.supabase.postgrest.query.Columns.ALL) {
                        order("total_listen_seconds", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                        limit(limit.toLong())
                    }
                    .decodeList<dev.sayed.uns.data.datasources.remote.dto.stats.UserLeaderboardDto>()
            } catch (_: Exception) {
                emptyMap<String, String>()
                emptyList()
            }
        }
    }
}
