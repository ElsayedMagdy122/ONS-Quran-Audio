package dev.sayed.uns.model

enum class ListenerLevelTier(
    val levelNumber: Int,
    val minMinutes: Int,
    val maxMinutes: Int
) {
    TIER_1(1, 0, 300),
    TIER_2(2, 300, 1200),
    TIER_3(3, 1200, 3000),
    TIER_4(4, 3000, 6000),
    TIER_5(5, 6000, Int.MAX_VALUE)
}

data class ListenerLevel(
    val currentTier: ListenerLevelTier,
    val totalListeningMinutes: Int,
    val progressFraction: Float,
    val nextLevelMinutesRemaining: Int
)

fun calculateListenerLevel(totalListeningMinutes: Int): ListenerLevel {
    val tier = ListenerLevelTier.entries.find {
        totalListeningMinutes in it.minMinutes until it.maxMinutes
    } ?: ListenerLevelTier.TIER_5

    val progressFraction = if (tier.maxMinutes == Int.MAX_VALUE) {
        1.0f
    } else {
        val span = tier.maxMinutes - tier.minMinutes
        val currentInTier = totalListeningMinutes - tier.minMinutes
        (currentInTier.toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    val remaining = if (tier.maxMinutes == Int.MAX_VALUE) {
        0
    } else {
        (tier.maxMinutes - totalListeningMinutes).coerceAtLeast(0)
    }

    return ListenerLevel(
        currentTier = tier,
        totalListeningMinutes = totalListeningMinutes,
        progressFraction = progressFraction,
        nextLevelMinutesRemaining = remaining
    )
}
