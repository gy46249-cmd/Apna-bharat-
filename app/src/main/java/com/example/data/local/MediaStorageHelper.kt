package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object MediaStorageHelper {
    private const val DELIMITER = "|"
    private const val MAX_IMAGE_DIMENSION = 1280
    private const val JPEG_QUALITY = 80
    private const val MAX_FILE_BYTES = 10L * 1024L * 1024L // 10 MB safety limit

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
                val compressed = compressImageToFile(context, uri, targetFile)
                if (!compressed) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        var total = 0L
                        targetFile.outputStream().use { output ->
                            val buf = ByteArray(8192)
                            var read = input.read(buf)
                            while (read != -1 && total + read <= MAX_FILE_BYTES) {
                                output.write(buf, 0, read)
                                total += read
                                read = input.read(buf)
                            }
                        }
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

    suspend fun persistDocument(
        context: Context,
        uri: Uri,
        subdir: String = "resumes",
        fallbackExt: String = "dat"
    ): Pair<String, String>? = withContext(Dispatchers.IO) {
        runCatching {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val displayName = queryDisplayName(context, uri)
                ?: "file_${System.currentTimeMillis()}.$fallbackExt"
            val ext = displayName.substringAfterLast('.', fallbackExt)
                .filter { it.isLetterOrDigit() }
                .take(8)
                .ifBlank { fallbackExt }
            val dir = File(context.filesDir, subdir).apply { mkdirs() }
            val targetFile = File(dir, "doc_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.$ext")
            var totalBytes = 0L
            context.contentResolver.openInputStream(uri)?.use { input ->
                targetFile.outputStream().use { output ->
                    val buf = ByteArray(8192)
                    var read = input.read(buf)
                    while (read != -1) {
                        totalBytes += read
                        if (totalBytes > MAX_FILE_BYTES) {
                            targetFile.delete()
                            return@withContext null
                        }
                        output.write(buf, 0, read)
                        read = input.read(buf)
                    }
                }
            }
            if (targetFile.exists() && targetFile.length() > 0L && mime.length >= 0) {
                Uri.fromFile(targetFile).toString() to displayName
            } else null
        }.getOrNull()
    }

    private fun compressImageToFile(context: Context, uri: Uri, targetFile: File): Boolean {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > MAX_IMAGE_DIMENSION || bounds.outHeight / sampleSize > MAX_IMAGE_DIMENSION) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return false
            targetFile.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            }
            bitmap.recycle()
            targetFile.exists() && targetFile.length() > 0L
        }.getOrDefault(false)
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }
}
