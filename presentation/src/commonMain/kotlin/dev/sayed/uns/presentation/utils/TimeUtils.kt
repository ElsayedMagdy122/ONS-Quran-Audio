package dev.sayed.uns.presentation.utils

expect fun getCurrentTimeMillis(): Long
expect fun calculateTargetTriggerTime(hour: Int, minute: Int): Long

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return buildString {
        append(minutes.toString().padStart(2, '0'))
        append(":")
        append(seconds.toString().padStart(2, '0'))
    }
}
