package dev.sayed.uns.presentation.screens.player

import dev.sayed.uns.player.SleepTimerOption

interface PlayerInteractionListener {
    fun onBackClick()
    fun onPlayPauseClick()
    fun onSeek(positionMs: Long)
    fun onSeekForward10()
    fun onSeekBackward10()
    fun onNextClick()
    fun onPreviousClick()
    fun onRepeatClick()
    fun onShuffleClick()
    fun onPlaybackSpeedChange(speed: Float)
    fun onSleepTimerSelect(option: SleepTimerOption)
    fun onFavoriteClick(trackId: String)
    fun onVerseClick(verseNumber: Int)
    fun onExpandLyrics()
    fun onVolumeClick()
    fun onBackgroundThemeClick()
    fun onWallpaperClick()
    fun onWallpaperSelect(wallpaperUrl: String?)
    fun onDismissWallpaperSheet()
    fun onRetryWallpapers()
    fun onQueueClick()
    fun onShareClick()
    fun onOpenVerseSelection()
    fun onDismissVerseSelection()
    fun onSelectStartVerse(verseNumber: Int)
    fun onSelectEndVerse(verseNumber: Int)
    fun onPlayVerseRange(startVerse: Int, endVerse: Int?)
}
