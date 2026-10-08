package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.user.UserDto
import dev.sayed.uns.entity.User

fun UserDto.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email,
        profilePictureUrl = profilePictureUrl,
        createdAt = createdAt
    )
}

fun User.toDto(): UserDto {
    return UserDto(
        id = id,
        name = name,
        email = email,
        profilePictureUrl = profilePictureUrl,
        createdAt = createdAt
    )
}
