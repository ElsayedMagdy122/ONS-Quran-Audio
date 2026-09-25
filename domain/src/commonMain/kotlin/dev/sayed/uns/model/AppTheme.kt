package dev.sayed.uns.model

enum class AppTheme {
    LIGHT,
    DARK,
    SYSTEM;

    val value: String get() = name.lowercase()

    companion object {
        fun fromValue(value: String): AppTheme {
            return when (value.lowercase()) {
                "light" -> LIGHT
                "dark" -> DARK
                else -> SYSTEM
            }
        }
    }
}
