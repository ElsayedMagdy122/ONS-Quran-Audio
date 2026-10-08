package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.datasources.remote.dto.user.UserDto
import dev.sayed.uns.data.utils.safeCall
import dev.sayed.uns.exception.AppException
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class UserRemoteDataSource(
    private val supabaseClient: SupabaseClient
) {
    suspend fun signUp(
        name: String,
        email: String,
        password: String,
        profilePictureUrl: String?
    ): UserDto {
        return safeCall<UserDto> {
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

            val userDto = UserDto(
                id = authUser.id,
                name = name,
                email = email,
                profilePictureUrl = profilePictureUrl ?: authUser.userMetadata?.get("avatar_url")?.toString()?.removeSurrounding("\""),
                createdAt = 0L
            )

            try {
                supabaseClient.postgrest.from("users").upsert(userDto)
            } catch (_: Exception) {
                // Ignore if database trigger already inserted the user
            }

            userDto
        }
    }

    suspend fun signIn(email: String, password: String): UserDto {
        return safeCall<UserDto> {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }

            getCurrentUser() ?: throw AppException.AuthException.UserNotFoundException()
        }
    }

    suspend fun getCurrentUser(): UserDto? {
        return safeCall<UserDto?> {
            val authUser = supabaseClient.auth.currentUserOrNull() ?: return@safeCall null
            val userDto = try {
                supabaseClient.postgrest.from("users")
                    .select { filter { eq("id", authUser.id) } }
                    .decodeSingleOrNull<UserDto>()
            } catch (_: Exception) {
                null
            }

            userDto ?: UserDto(
                id = authUser.id,
                name = authUser.userMetadata?.get("name")?.toString()?.removeSurrounding("\"") ?: authUser.email.orEmpty(),
                email = authUser.email.orEmpty(),
                profilePictureUrl = authUser.userMetadata?.get("avatar_url")?.toString()?.removeSurrounding("\""),
                createdAt = 0L
            )
        }
    }

    suspend fun signOut() {
        safeCall {
            supabaseClient.auth.signOut()
        }
    }

    suspend fun updateProfile(name: String, profilePictureUrl: String?): UserDto {
        return safeCall<UserDto> {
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
}
