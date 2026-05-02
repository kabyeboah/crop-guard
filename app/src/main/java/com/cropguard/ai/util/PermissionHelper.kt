package com.cropguard.ai.util

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/**
 * Helper for runtime permission checks.
 * Call before camera or storage access.
 */
object PermissionHelper {

    val CAMERA_PERMISSION = Manifest.permission.CAMERA
    val READ_MEDIA_IMAGES_PERMISSION = if (android.os.Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    /**
     * Returns true if the given permission is granted.
     */
    fun isGranted(context: android.content.Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Returns true if both camera and storage/read-media permissions are granted.
     */
    fun hasScannerPermissions(context: android.content.Context): Boolean {
        return isGranted(context, CAMERA_PERMISSION) &&
            isGranted(context, READ_MEDIA_IMAGES_PERMISSION)
    }
}
