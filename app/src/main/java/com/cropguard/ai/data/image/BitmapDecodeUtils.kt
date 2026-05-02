package com.cropguard.ai.data.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.InputStream

/**
 * Decodes bitmaps with downsampling to avoid loading full-resolution camera/gallery images into memory.
 */
object BitmapDecodeUtils {

    const val DEFAULT_MAX_DIMENSION_PX = 2048

    fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    fun decodeSampledFromFile(path: String, maxDimension: Int = DEFAULT_MAX_DIMENSION_PX): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds, maxDimension, maxDimension)
            inJustDecodeBounds = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeFile(path, options)
    }

    fun decodeSampledFromInputStream(
        stream: InputStream,
        maxDimension: Int = DEFAULT_MAX_DIMENSION_PX
    ): Bitmap? {
        val bytes = stream.use { it.readBytes() }
        return decodeSampledFromByteArray(bytes, maxDimension)
    }

    fun decodeSampledFromByteArray(
        data: ByteArray,
        maxDimension: Int = DEFAULT_MAX_DIMENSION_PX
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds, maxDimension, maxDimension)
            inJustDecodeBounds = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeByteArray(data, 0, data.size, options)
    }
}
