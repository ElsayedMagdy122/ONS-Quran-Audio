package dev.sayed.uns.presentation.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import java.io.ByteArrayOutputStream

actual object ImageCompressor {
    actual fun compressToWebp(bytes: ByteArray, maxDimension: Int, quality: Int): ByteArray {
        if (bytes.isEmpty()) return bytes
        return try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)

            if (options.outWidth <= 0 || options.outHeight <= 0) return bytes

            var sampleSize = 1
            while (options.outWidth / sampleSize > maxDimension || options.outHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions) ?: return bytes

            val scaledBitmap = if (bitmap.width > maxDimension || bitmap.height > maxDimension) {
                val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
                val (targetW, targetH) = if (bitmap.width > bitmap.height) {
                    maxDimension to (maxDimension / aspect).toInt().coerceAtLeast(1)
                } else {
                    (maxDimension * aspect).toInt().coerceAtLeast(1) to maxDimension
                }
                Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
            } else {
                bitmap
            }

            val stream = ByteArrayOutputStream()
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }

            scaledBitmap.compress(format, quality, stream)
            val compressedBytes = stream.toByteArray()

            if (scaledBitmap != bitmap) {
                scaledBitmap.recycle()
            }
            bitmap.recycle()

            if (compressedBytes.isNotEmpty()) compressedBytes else bytes
        } catch (_: Exception) {
            bytes
        }
    }
}
