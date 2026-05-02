package com.cropguard.ai.data.usecase.scan

import android.content.Context
import android.graphics.Bitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Persists a scan bitmap to app storage and returns the file path.
 */
class SaveScanImageUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    operator fun invoke(bitmap: Bitmap): String {
        val dir = File(context.filesDir, "scans").apply { if (!exists()) mkdirs() }
        val name = "scan_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
        val file = File(dir, name)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        return file.absolutePath
    }
}
