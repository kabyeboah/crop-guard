package com.cropguard.ai.domain.usecase.settings

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

/**
 * Clears app cache directories.
 */
class ClearCacheUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    operator fun invoke() {
        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        File(context.filesDir, "cache").takeIf { it.exists() }?.deleteRecursively()
    }
}
