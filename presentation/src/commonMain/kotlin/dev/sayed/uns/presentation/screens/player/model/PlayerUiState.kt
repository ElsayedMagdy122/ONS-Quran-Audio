package dev.sayed.uns.presentation.screens.player.model

import dev.sayed.uns.presentation.screens.player.components.WallpaperItem

data class PlayerUiState(
    val verseTimings: List<PlayerVerseTimingUiState> = emptyList(),
    val activeVerseNumber: Int = -1,
    val activeVerseText: String? = null,
    val isFavorite: Boolean = false,
    val selectedWallpaperUrl: String? = null,
    val isWallpaperSheetOpen: Boolean = false,
    val wallpapers: List<WallpaperItem> = emptyList(),
    val isWallpapersLoading: Boolean = false,
    val error: String? = null,
    val isVerseSelectionSheetOpen: Boolean = false,
    val currentSurah: dev.sayed.uns.entity.Surah? = null,
    val selectedStartVerse: Int? = null,
    val selectedEndVerse: Int? = null
)
