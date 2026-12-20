package dev.sayed.uns.presentation.utils

expect object ImageCompressor {
    fun compressToWebp(bytes: ByteArray, maxDimension: Int = 512, quality: Int = 80): ByteArray
}
