package com.weathersnap.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ImageCompressor {

    data class CompressionResult(
        val compressedFile: File,
        val originalSizeBytes: Long,
        val compressedSizeBytes: Long
    )

    suspend fun compress(
        context: Context,
        sourceFile: File,
        quality: Int = 60,
        maxWidth: Int = 1280,
        maxHeight: Int = 1280
    ): CompressionResult = withContext(Dispatchers.IO) {
        val originalSize = sourceFile.length()

        // Decode with sub-sampling to avoid OOM
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourceFile.absolutePath, options)

        val sampleSize = calculateSampleSize(options.outWidth, options.outHeight, maxWidth, maxHeight)
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = BitmapFactory.decodeFile(sourceFile.absolutePath, decodeOptions)
            ?: throw IllegalStateException("Failed to decode bitmap")

        // Scale if still too large
        val scaledBitmap = scaleBitmap(bitmap, maxWidth, maxHeight)

        // Write compressed
        val compressedFile = File(context.filesDir, "compressed_${sourceFile.name}")
        FileOutputStream(compressedFile).use { out ->
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }

        if (scaledBitmap != bitmap) scaledBitmap.recycle()
        bitmap.recycle()

        CompressionResult(
            compressedFile = compressedFile,
            originalSizeBytes = originalSize,
            compressedSizeBytes = compressedFile.length()
        )
    }

    private fun calculateSampleSize(
        width: Int, height: Int, reqWidth: Int, reqHeight: Int
    ): Int {
        var sampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / sampleSize) >= reqHeight && (halfWidth / sampleSize) >= reqWidth) {
                sampleSize *= 2
            }
        }
        return sampleSize
    }

    private fun scaleBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxWidth && height <= maxHeight) return bitmap

        val ratio = minOf(maxWidth.toFloat() / width, maxHeight.toFloat() / height)
        return Bitmap.createScaledBitmap(
            bitmap,
            (width * ratio).toInt(),
            (height * ratio).toInt(),
            true
        )
    }
}
