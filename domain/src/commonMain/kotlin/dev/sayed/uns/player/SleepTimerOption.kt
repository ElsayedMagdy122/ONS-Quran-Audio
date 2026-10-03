package dev.sayed.uns.player

import kotlinx.serialization.Serializable

@Serializable
enum class SleepTimerOption(val minutes: Int?) {
    OFF(null),
    MIN_5(5),
    MIN_10(10),
    MIN_15(15),
    MIN_30(30),
    MIN_45(45),
    MIN_60(60),
    END_OF_SURAH(-1)
}
