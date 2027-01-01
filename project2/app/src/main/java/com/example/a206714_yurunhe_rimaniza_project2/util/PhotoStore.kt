package com.example.a206714_yurunhe_rimaniza_project2.util

import android.content.Context
import android.net.Uri
import java.io.File

/** Copies a picked gallery image into the app's private folder so it survives restarts. */
object PhotoStore {

    /** Destination file for a camera photo; created inside the app's private folder. */
    fun newPhotoFile(context: Context): File {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        return File(dir, "camera_${System.currentTimeMillis()}.jpg")
    }

    fun copyToInternal(context: Context, uri: Uri): String? = try {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        if (file.length() > 0) file.absolutePath else null
    } catch (e: Exception) {
        null
    }

    /** Deletes a photo file that is no longer referenced by any reading. */
    fun delete(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            File(path).delete()
        } catch (e: Exception) {
            // ignore: the file may already be gone
        }
    }
}
