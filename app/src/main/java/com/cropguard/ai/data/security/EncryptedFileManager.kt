package com.cropguard.ai.data.security

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import java.io.File

/**
 * Helper for storing scan images and reports using EncryptedFile.
 */
class EncryptedFileManager(
    private val context: Context
) {

    private val masterKey: MasterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    /**
     * Writes the provided bytes to an encrypted file and returns its absolute path.
     */
    fun writeEncrypted(bytes: ByteArray, fileName: String): String {
        val file = File(context.filesDir, fileName)
        if (file.exists()) {
            file.delete()
        }
        val encryptedFile = EncryptedFile.Builder(
            context,
            file,
            masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()

        encryptedFile.openFileOutput().use { output ->
            output.write(bytes)
            output.flush()
        }

        return file.absolutePath
    }

    /**
     * Reads bytes from an encrypted file path, or null if not found.
     */
    fun readEncrypted(path: String): ByteArray? {
        val file = File(path)
        if (!file.exists()) return null

        val encryptedFile = EncryptedFile.Builder(
            context,
            file,
            masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()

        return encryptedFile.openFileInput().use { input ->
            input.readBytes()
        }
    }

    /**
     * Returns a content URI for sharing an encrypted file.
     */
    fun getFileUri(path: String): Uri {
        val file = File(path)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
}

