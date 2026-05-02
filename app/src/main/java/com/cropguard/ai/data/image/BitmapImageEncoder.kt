package com.cropguard.ai.data.image

import android.graphics.Bitmap
import java.io.ByteArrayOutputStream
import javax.inject.Inject

/**
 * Encodes a [Bitmap] to JPEG bytes for the domain/data boundary (no [Bitmap] in domain APIs).
 */
class BitmapImageEncoder @Inject constructor() {

    fun toJpeg(bitmap: Bitmap, quality: Int = 85): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        return out.toByteArray()
    }
}
