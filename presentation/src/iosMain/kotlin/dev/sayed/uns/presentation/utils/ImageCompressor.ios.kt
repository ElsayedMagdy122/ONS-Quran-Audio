package dev.sayed.uns.presentation.utils

actual object ImageCompressor {
    actual fun compressToWebp(bytes: ByteArray, maxDimension: Int, quality: Int): ByteArray {
        return bytes
    }
}
