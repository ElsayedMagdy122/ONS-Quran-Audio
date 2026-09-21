package dev.sayed.uns.presentation.utils

/**
 * Formats a duration in milliseconds into a human-readable string.
 * Always returns HH:mm:ss format.
 *
 * @param ms Duration in milliseconds.
 * @return Formatted time string in HH:mm:ss format.
 */
fun formatTime(ms: Long): String {
    val nonNegativeMs = if (ms < 0) 0 else ms
    val totalSeconds = nonNegativeMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    
    return "${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}
