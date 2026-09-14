package dev.sayed.uns.presentation.home.model

data class PlaylistUiState(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
)

val previewPlaylists = listOf(
    PlaylistUiState(
        id = "1",
        title = "المصحف المرتل الكامل",
        description = "الشيخ مشاري راشد العفاسي • حفص عن عاصم",
        imageUrl = "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
    ),
    PlaylistUiState(
        id = "2",
        title = "المصحف المجود الخاشع",
        description = "الشيخ عبد الباسط عبد الصمد • تلاوات نادرة من العصر الذهبي",
        imageUrl = "https://i.pinimg.com/736x/8e/44/c8/8e44c8be78948cb92d83e2cc9fbef6ea.jpg",
    ),
    PlaylistUiState(
        id = "3",
        title = "المصحف المعلم والمجود",
        description = "الشيخ محمد صديق المنشاوي • نبرة خشوع تأسر القلوب",
        imageUrl = "https://i.pinimg.com/736x/00/ee/61/00ee61039099595e831297f0661cdbe2.jpg",
    )
)
