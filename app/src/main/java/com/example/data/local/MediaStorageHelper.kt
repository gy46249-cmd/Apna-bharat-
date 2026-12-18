package com.example.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object MediaStorageHelper {
    private const val DELIMITER = "|"

    fun parsePhotoGallery(primary: String?, galleryUris: String): List<String> {
        val combined = buildList {
            if (!primary.isNullOrBlank()) add(primary.trim())
            galleryUris.split(DELIMITER)
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .forEach { if (!contains(it)) add(it) }
        }
        return combined.take(4)
    }

    fun encodePhotoGallery(uris: List<String>): Pair<String?, String> {
        val cleaned = uris.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(4)
        val primary = cleaned.firstOrNull()
        val encoded = cleaned.joinToString(DELIMITER)
        return primary to encoded
    }

    suspend fun persistPickedPhotos(
        context: Context,
        uris: List<Uri>,
        subdir: String = "matrimony_photos"
    ): List<String> = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, subdir).apply { mkdirs() }
        uris.mapNotNull { uri ->
            if (uri.scheme == "file" && uri.path?.contains(subdir) == true) {
                return@mapNotNull uri.toString()
            }
            runCatching {
                val targetFile = File(dir, "photo_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (targetFile.exists() && targetFile.length() > 0L) {
                    Uri.fromFile(targetFile).toString()
                } else {
                    uri.toString()
                }
            }.getOrElse { uri.toString() }
        }
    }
}
