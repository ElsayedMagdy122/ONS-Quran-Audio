package dev.sayed.uns.presentation.utils

fun Int.toLocalizedNumber(isArabic: Boolean = true): String = this.toString().toLocalizedNumber(isArabic)

fun Long.toLocalizedNumber(isArabic: Boolean = true): String = this.toString().toLocalizedNumber(isArabic)

fun String.toLocalizedNumber(isArabic: Boolean = true): String {
    if (!isArabic) return this
    return this
        .replace('0', '٠')
        .replace('1', '١')
        .replace('2', '٢')
        .replace('3', '٣')
        .replace('4', '٤')
        .replace('5', '٥')
        .replace('6', '٦')
        .replace('7', '٧')
        .replace('8', '٨')
        .replace('9', '٩')
}

fun Int.toLocalizedPercentage(isArabic: Boolean = true): String {
    val localizedNum = this.toLocalizedNumber(isArabic)
    return if (isArabic) "$localizedNum٪" else "$localizedNum%"
}
