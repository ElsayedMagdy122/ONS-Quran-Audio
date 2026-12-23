package dev.sayed.uns.data.datasources.remote

import dev.sayed.uns.data.BuildKonfig
import dev.sayed.uns.data.datasources.remote.dto.stats.PlayEventDto
import dev.sayed.uns.data.datasources.remote.dto.stats.UserLeaderboardDto
import dev.sayed.uns.data.datasources.remote.dto.user.UserDto
import dev.sayed.uns.data.mapper.AVATARS_BUCKET
import dev.sayed.uns.data.mapper.toUser
import dev.sayed.uns.data.utils.extractBucketObjectKey
import dev.sayed.uns.data.utils.extractStorageFileName
import dev.sayed.uns.data.utils.formatStorageUrl
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.data.utils.safeCall
import dev.sayed.uns.entity.User
import dev.sayed.uns.exception.AppException
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.OtpVerifyResult
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

@Serializable
data class SubscriptionVerificationResponse(
    val isSubscribed: Boolean,
    val subscriptionExpiry: Long? = null,
    val status: String? = null,
    val productId: String? = null
)

class UserRemoteDataSource(
    private val supabaseClient: SupabaseClient,
    private val httpClient: HttpClient
) {
    suspend fun signUp(
        name: String,
        email: String,
        password: String,
        profilePictureUrl: String?,
        profileImageBytes: ByteArray? = null
    ): User {
        return safeCall {
            val initialAvatarPath = extractStorageFileName(profilePictureUrl, AVATARS_BUCKET)
            val registeredUser = supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.data = buildJsonObject {
                    put("name", JsonPrimitive(name))
                    if (initialAvatarPath != null) {
                        put("profile_picture_url", JsonPrimitive(initialAvatarPath))
                    }
                }
            }

            val authUserId = supabaseClient.auth.currentUserOrNull()?.id ?: registeredUser?.id
            if (authUserId == null) {
                // If no user ID returned, return dummy user for OTP verification step
                return@safeCall User(
                    id = "",
                    name = name,
                    email = email,
                    profilePictureUrl = profilePictureUrl,
                    createdAt = 0L,
                    isSubscribed = false
                )
            }

            var finalAvatarPath = initialAvatarPath

            if (profileImageBytes != null && profileImageBytes.isNotEmpty()) {
                try {
                    val fileName = "${authUserId}_${getCurrentTimeMillis()}.webp"
                    supabaseClient.storage.from(AVATARS_BUCKET).upload(fileName, profileImageBytes) {
                        upsert = true
                    }
                    // Store only the relative filename (last part), like wallpapers
                    finalAvatarPath = fileName
                } catch (e: Exception) {
                    println("UNS_DEBUG: Upload avatar failed: ${e.message}")
                }
            }

            val fallbackAvatarPath = extractStorageFileName(
                registeredUser?.userMetadata?.get("avatar_url")?.toString()?.removeSurrounding("\""),
                AVATARS_BUCKET
            )

            val userDto = UserDto(
                id = authUserId,
                name = name,
                profilePictureUrl = finalAvatarPath ?: fallbackAvatarPath,
                createdAt = 0L
            )

            try {
                supabaseClient.postgrest.from("users").upsert(userDto)
            } catch (_: Exception) {
                // Ignore if database trigger already inserted the user
            }

            if (finalAvatarPath != null) {
                try {
                    supabaseClient.auth.updateUser {
                        data = buildJsonObject {
                            put("name", JsonPrimitive(name))
                            put("profile_picture_url", JsonPrimitive(finalAvatarPath))
                            put("avatar_url", JsonPrimitive(finalAvatarPath))
                        }
                    }
                } catch (_: Exception) {
                    // Best-effort metadata sync
                }
            }

            userDto.toUser(email = registeredUser?.email ?: email)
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
            // Do NOT swallow Postgrest/network errors here, otherwise callers mistake
            // a transient outage for isSubscribed = false and downgrade local entitlements.
            val userDto = supabaseClient.postgrest.from("users")
                .select { filter { eq("id", authUser.id) } }
                .decodeSingleOrNull<UserDto>()

            val name = userDto?.name ?: authUser.userMetadata?.get("name")?.toString()?.removeSurrounding("\"") ?: authUser.email.orEmpty()
            val rawAvatar = userDto?.profilePictureUrl
                ?: authUser.userMetadata?.get("profile_picture_url")?.toString()?.removeSurrounding("\"")
                ?: authUser.userMetadata?.get("avatar_url")?.toString()?.removeSurrounding("\"")
            val formattedAvatar = formatStorageUrl(rawAvatar, AVATARS_BUCKET).ifBlank { null }

            User(
                id = authUser.id,
                name = name,
                email = authUser.email.orEmpty(),
                profilePictureUrl = formattedAvatar,
                createdAt = userDto?.createdAt ?: 0L,
                isSubscribed = userDto?.isSubscribed ?: false,
                subscriptionExpiry = userDto?.subscriptionExpiry,
                isBanned = userDto?.isBanned ?: false
            )
        }
    }

    suspend fun verifySubscription(
        purchaseToken: String,
        productId: String,
        platform: String = "android"
    ): SubscriptionVerificationResponse {
        return safeCall {
            val accessToken = supabaseClient.auth.currentAccessTokenOrNull()
                ?: throw AppException.AuthException.UserNotFoundException()
            val endpoint = "${BuildKonfig.SUPABASE_URL.trimEnd('/')}/functions/v1/verify-subscription"
            val payload = buildJsonObject {
                put("purchaseToken", JsonPrimitive(purchaseToken))
                put("productId", JsonPrimitive(productId))
                put("platform", JsonPrimitive(platform))
            }

            val response = httpClient.post(endpoint) {
                header(HttpHeaders.Authorization, "Bearer $accessToken")
                header("apikey", BuildKonfig.SUPABASE_KEY)
                contentType(ContentType.Application.Json)
                setBody(payload)
            }

            val rawBody = response.bodyAsText()
            if (!response.status.isSuccess()) {
                throw IllegalStateException("Subscription verification failed (${response.status.value}): $rawBody")
            }

            Json { ignoreUnknownKeys = true }
                .decodeFromString(SubscriptionVerificationResponse.serializer(), rawBody)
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

    suspend fun updateProfile(
        name: String,
        profileImageBytes: ByteArray? = null,
        removeProfileImage: Boolean = false
    ): User {
        return safeCall {
            val authUser = supabaseClient.auth.currentUserOrNull()
                ?: throw AppException.AuthException.UserNotFoundException()

            val existingUserDto = try {
                supabaseClient.postgrest.from("users")
                    .select { filter { eq("id", authUser.id) } }
                    .decodeSingleOrNull<UserDto>()
            } catch (_: Exception) {
                null
            }
            val oldObjectKey = extractBucketObjectKey(existingUserDto?.profilePictureUrl, AVATARS_BUCKET)

            var newAvatarPath: String? = null
            var shouldUpdateAvatarColumn = false

            if (profileImageBytes != null && profileImageBytes.isNotEmpty()) {
                val fileName = "${authUser.id}_${getCurrentTimeMillis()}.webp"
                supabaseClient.storage.from(AVATARS_BUCKET).upload(fileName, profileImageBytes) {
                    upsert = true
                }
                newAvatarPath = fileName
                shouldUpdateAvatarColumn = true

                // Best-effort cleanup of previous avatar file
                if (oldObjectKey != null && oldObjectKey != fileName) {
                    try {
                        supabaseClient.storage.from(AVATARS_BUCKET).delete(oldObjectKey)
                    } catch (_: Exception) {
                    }
                }
            } else if (removeProfileImage) {
                newAvatarPath = null
                shouldUpdateAvatarColumn = true

                if (oldObjectKey != null) {
                    try {
                        supabaseClient.storage.from(AVATARS_BUCKET).delete(oldObjectKey)
                    } catch (_: Exception) {
                    }
                }
            }

            val payload = buildJsonObject {
                put("name", JsonPrimitive(name))
                if (shouldUpdateAvatarColumn) {
                    if (newAvatarPath != null) {
                        put("profile_picture_url", JsonPrimitive(newAvatarPath))
                    } else {
                        put("profile_picture_url", JsonNull)
                    }
                }
            }

            supabaseClient.postgrest.from("users").update(payload) {
                filter { eq("id", authUser.id) }
            }

            try {
                supabaseClient.auth.updateUser {
                    data = buildJsonObject {
                        put("name", JsonPrimitive(name))
                        if (shouldUpdateAvatarColumn) {
                            if (newAvatarPath != null) {
                                put("profile_picture_url", JsonPrimitive(newAvatarPath))
                                put("avatar_url", JsonPrimitive(newAvatarPath))
                            } else {
                                put("profile_picture_url", JsonNull)
                                put("avatar_url", JsonNull)
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Best-effort auth metadata sync
            }

            getCurrentUser() ?: throw AppException.AuthException.UserNotFoundException()
        }
    }

    suspend fun sendPasswordResetOtp(email: String) {
        safeCall {
            supabaseClient.auth.resetPasswordForEmail(email.trim())
        }
    }

    suspend fun verifySignUpOtp(email: String, otp: String): User {
        return safeCall {
            val result = supabaseClient.auth.verifyEmailOtp(
                type = OtpType.Email.SIGNUP,
                email = email.trim(),
                token = otp.trim()
            )
            if (result !is OtpVerifyResult.Authenticated) {
                throw AppException.AuthException.InvalidOtpException()
            }
            getCurrentUser() ?: throw AppException.AuthException.UserNotFoundException()
        }
    }

    suspend fun resendSignUpOtp(email: String) {
        safeCall<Unit> {
            supabaseClient.auth.resendEmail(
                type = OtpType.Email.SIGNUP,
                email = email.trim()
            )
        }
    }

    suspend fun verifyPasswordResetOtp(email: String, otp: String) {
        safeCall {
            val result = supabaseClient.auth.verifyEmailOtp(
                type = OtpType.Email.RECOVERY,
                email = email.trim(),
                token = otp.trim()
            )
            if (result !is OtpVerifyResult.Authenticated) {
                throw AppException.AuthException.InvalidOtpException()
            }
        }
    }

    suspend fun updatePassword(newPassword: String) {
        safeCall {
            supabaseClient.auth.updateUser {
                password = newPassword
            }
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String) {
        safeCall {
            val email = supabaseClient.auth.currentUserOrNull()?.email
                ?: throw AppException.AuthException.UserNotFoundException()

            try {
                supabaseClient.auth.signInWith(Email) {
                    this.email = email
                    this.password = currentPassword
                }
            } catch (e: Exception) {
                val msg = e.message?.lowercase().orEmpty()
                if (msg.contains("invalid login credentials") || msg.contains("invalid_grant") || msg.contains("invalid password")) {
                    throw AppException.AuthException.WrongCurrentPasswordException()
                }
                throw e
            }

            supabaseClient.auth.updateUser {
                password = newPassword
            }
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

    suspend fun fetchUserLeaderboard(limit: Int = 20): List<UserLeaderboardDto> {
        return safeCall {
            try {
                supabaseClient.postgrest.from("user_leaderboard")
                    .select(columns = Columns.ALL) {
                        order("total_listen_seconds", Order.DESCENDING)
                        limit(limit.toLong())
                    }
                    .decodeList<UserLeaderboardDto>()
            } catch (e: Exception) {
                println("UNS_DEBUG: fetchUserLeaderboard view error: ${e.message}, falling back to users table...")
                try {
                    val users = supabaseClient.postgrest.from("users")
                        .select(columns = Columns.ALL) {
                            limit(limit.toLong())
                        }
                        .decodeList<UserDto>()
                    users.map { u ->
                        UserLeaderboardDto(
                            userId = u.id,
                            userName = u.name.ifBlank { "مستمع" },
                            profilePictureUrl = u.profilePictureUrl,
                            totalListenSeconds = 0,
                            totalPlayCount = 0
                        )
                    }
                } catch (_: Exception) {
                    emptyList()
                }
            }
        }
    }

    suspend fun deleteAccount() {
        safeCall {
            val authUser = supabaseClient.auth.currentUserOrNull()
                ?: throw AppException.AuthException.UserNotFoundException()

            var isDeletedOnBackend = false

            // 1. Try deleting via SECURITY DEFINER RPC function (deletes from auth.users and public.users)
            try {
                supabaseClient.postgrest.rpc("delete_user_account")
                isDeletedOnBackend = true
            } catch (e: Exception) {
                println("UNS_DEBUG: RPC delete_user_account error: ${e.message}")
            }

            // 2. Fallback: Direct delete from public.users table if RPC is not installed yet
            if (!isDeletedOnBackend) {
                try {
                    supabaseClient.postgrest.from("users").delete {
                        filter { eq("id", authUser.id) }
                    }
                    isDeletedOnBackend = true
                } catch (e: Exception) {
                    println("UNS_DEBUG: Direct delete from users table error: ${e.message}")
                }
            }

            // 3. Always terminate Supabase session
            try {
                supabaseClient.auth.signOut()
            } catch (e: Exception) {
                println("UNS_DEBUG: Auth signOut error: ${e.message}")
            }

            // If backend deletion was blocked by missing RPC/RLS, log warning but complete logout flow
            if (!isDeletedOnBackend) {
                println("UNS_WARNING: Backend delete failed because delete_user_account RPC is not installed in Supabase SQL Editor yet.")
            }
        }
    }
}

