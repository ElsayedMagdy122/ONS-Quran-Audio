package dev.sayed.uns

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform