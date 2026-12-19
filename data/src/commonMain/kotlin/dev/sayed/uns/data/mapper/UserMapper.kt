package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.user.UserDto
import dev.sayed.uns.data.utils.extractStorageFileName
import dev.sayed.uns.data.utils.formatStorageUrl
import dev.sayed.uns.entity.User

const val AVATARS_BUCKET = "avatars"

fun UserDto.toUser(email: String = ""): User {
    return User(
        id = id,
        name = name,
        email = email,
        profilePictureUrl = formatStorageUrl(profilePictureUrl, AVATARS_BUCKET).ifBlank { null },
        createdAt = createdAt,
        isSubscribed = isSubscribed,
        subscriptionExpiry = subscriptionExpiry,
        isBanned = isBanned
    )
}

fun User.toUserDto(): UserDto {
    return UserDto(
        id = id,
        name = name,
        profilePictureUrl = extractStorageFileName(profilePictureUrl, AVATARS_BUCKET),
        createdAt = createdAt,
        isSubscribed = isSubscribed,
        subscriptionExpiry = subscriptionExpiry,
        isBanned = isBanned
    )
}
