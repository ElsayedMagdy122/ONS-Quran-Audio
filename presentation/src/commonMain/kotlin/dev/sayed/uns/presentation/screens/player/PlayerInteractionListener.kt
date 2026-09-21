package dev.sayed.uns.presentation.screens.player

interface PlayerInteractionListener {
    fun onBackClick()
    fun onPlayPauseClick()
    fun onSeek(positionMs: Long)
    fun onNextClick()
    fun onPreviousClick()
    fun onRepeatClick()
    fun onShuffleClick()
    fun onFavoriteClick(trackId: String)
    fun onVerseClick(verseNumber: Int)
    fun onExpandLyrics()
}
