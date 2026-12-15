package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.user.UserDto
import dev.sayed.uns.entity.User

fun UserDto.toUser(email: String = ""): User {
    return User(
        id = id,
        name = name,
        email = email,
        profilePictureUrl = profilePictureUrl,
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
        profilePictureUrl = profilePictureUrl,
        createdAt = createdAt,
        isSubscribed = isSubscribed,
        subscriptionExpiry = subscriptionExpiry,
        isBanned = isBanned
    )
}
