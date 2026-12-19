package dev.sayed.uns.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {

    @Serializable
    data object SplashRoute : Route

    @Serializable
    data object AppRoute : Route

    @Serializable
    data object LoginRoute : Route

    @Serializable
    data object SignUpRoute : Route

    @Serializable
    data class ForgotPasswordRoute(
        val initialEmail: String = "",
        val fromProfile: Boolean = false
    ) : Route

    @Serializable
    data object EditProfile : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object Search : Route

    @Serializable
    data object Library : Route

    @Serializable
    data object More : Route

    @Serializable
    data object Player : Route

    @Serializable
    data class ReciterDetail(val reciterId: String) : Route

    @Serializable
    data class AlbumDetail(val albumId: String) : Route

    @Serializable
    data class PlaylistDetail(val playlistId: String) : Route

    @Serializable
    enum class SectionType(val queryValue: String? = null) {
        PLAYLISTS,
        TRENDING_RECITERS,
        MUJAWWAD_RECITERS,
        RECOMMENDED_ALBUMS,
        MURATTAL_ALBUMS("مرتل"),
        MUJAWWAD_ALBUMS("مجود")
    }

    @Serializable
    data class SectionDetail(val sectionTypeName: String, val title: String) : Route

    @Serializable
    data class LibraryListDetail(val title: String = "Watchlist") : Route

    @Serializable
    data object Notifications : Route

    @Serializable
    data object ReminderSettings : Route

    @Serializable
    data object RandomReciter : Route

    @Serializable
    data object Insights : Route

    @Serializable
    data object Leaderboard : Route
}
