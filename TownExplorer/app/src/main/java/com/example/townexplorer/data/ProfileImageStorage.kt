package com.example.townexplorer.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ProfileImageStorage {

    /** App-specific internal storage directory (`context.filesDir`):
     *      Source: https://developer.android.com/training/data-storage/app-specific#internal
     */
    private fun getAvatarFile(context: Context, uid: String): File {
        val dir = File(context.filesDir, "avatars")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return File(dir, "avatar_$uid.jpg")
    }

    /**
     * Returns the saved profile picture file, if it exists, if not - then null.
     */
    fun getSavedAvatarFile(context: Context, uid: String): File? {
        val file = getAvatarFile(context, uid)
        return if (file.exists() && file.length() > 0L) file else null
    }

    /**
     * Copies the chosen picture from the URI and returns the saved file.
     *      Source: https://developer.android.com/training/data-storage/shared/media#open-file-stream
     */
    suspend fun saveAvatarFromUri(context: Context, uid: String, sourceUri: Uri): File? {
        return withContext(Dispatchers.IO) {
            try {
                val targetFile = getAvatarFile(context, uid)
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }
                if (targetFile.exists() && targetFile.length() > 0L) targetFile else null
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}