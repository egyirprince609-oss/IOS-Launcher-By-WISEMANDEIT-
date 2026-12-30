package com.example.system

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.DocumentsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

data class DeviceStorageStats(
    val totalBytes: Long = 0L,
    val usedBytes: Long = 0L,
    val availableBytes: Long = 0L,
    val appPrivateBytes: Long = 0L
) {
    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

data class ScannedFileItem(
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val lastModified: Long,
    val sha256: String = "",
    val isDuplicate: Boolean = false
)

class StorageManagerRepository(private val context: Context) {

    suspend fun getDeviceStorageStats(): DeviceStorageStats = withContext(Dispatchers.IO) {
        runCatching {
            val dataDir = Environment.getDataDirectory()
            val stat = StatFs(dataDir.path)
            val total = stat.totalBytes
            val available = stat.availableBytes
            val used = (total - available).coerceAtLeast(0L)
            val appBytes = dirSize(context.filesDir) + dirSize(context.cacheDir)
            DeviceStorageStats(
                totalBytes = total,
                usedBytes = used,
                availableBytes = available,
                appPrivateBytes = appBytes
            )
        }.getOrDefault(DeviceStorageStats())
    }

    suspend fun scanSafTree(treeUri: Uri, maxFiles: Int = 200): List<ScannedFileItem> =
        withContext(Dispatchers.IO) {
            val results = mutableListOf<ScannedFileItem>()
            val resolver = context.contentResolver
            val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
                ?: return@withContext emptyList()
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, rootDocId)

            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            )

            runCatching {
                resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    while (cursor.moveToNext() && results.size < maxFiles) {
                        val docId = cursor.getString(0)
                        val name = cursor.getString(1) ?: "Unnamed"
                        val mime = cursor.getString(2) ?: "application/octet-stream"
                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) continue
                        val size = cursor.getLong(3)
                        val modified = cursor.getLong(4)
                        val fileUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        val hash = if (size in 1L..(15L * 1024L * 1024L)) {
                            computeSha256(fileUri)
                        } else ""
                        results.add(
                            ScannedFileItem(
                                uriString = fileUri.toString(),
                                displayName = name,
                                mimeType = mime,
                                sizeBytes = size,
                                lastModified = modified,
                                sha256 = hash
                            )
                        )
                    }
                }
            }

            // Flag genuine SHA-256 duplicates
            val hashCounts = results
                .filter { it.sha256.isNotBlank() }
                .groupingBy { it.sha256 }
                .eachCount()

            results.map { item ->
                item.copy(isDuplicate = item.sha256.isNotBlank() && (hashCounts[item.sha256] ?: 0) > 1)
            }.sortedByDescending { it.sizeBytes }
        }

    suspend fun deleteSafDocument(uriString: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            DocumentsContract.deleteDocument(context.contentResolver, Uri.parse(uriString))
        }.getOrDefault(false)
    }

    suspend fun backupFileToDestination(
        sourceUri: Uri,
        sourceName: String,
        mimeType: String,
        destinationTreeUri: Uri
    ): Result<Pair<String, Long>> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val parentDocId = DocumentsContract.getTreeDocumentId(destinationTreeUri)
            val parentUri = DocumentsContract.buildDocumentUriUsingTree(destinationTreeUri, parentDocId)
            val createdUri = DocumentsContract.createDocument(
                resolver,
                parentUri,
                mimeType.ifBlank { "application/octet-stream" },
                "backup_$sourceName"
            ) ?: error("Could not create backup file in selected destination")

            var totalWritten = 0L
            val digest = MessageDigest.getInstance("SHA-256")
            resolver.openInputStream(sourceUri)?.use { input ->
                resolver.openOutputStream(createdUri)?.use { output ->
                    val buffer = ByteArray(8192)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        totalWritten += read
                    }
                } ?: error("Destination stream unavailable")
            } ?: error("Source stream unavailable")

            val hex = digest.digest().joinToString("") { "%02x".format(it) }
            Pair(hex, totalWritten)
        }
    }

    private fun computeSha256(uri: Uri): String {
        return runCatching {
            val digest = MessageDigest.getInstance("SHA-256")
            context.contentResolver.openInputStream(uri)?.use { input ->
                val buf = ByteArray(8192)
                var read: Int
                while (input.read(buf).also { read = it } != -1) {
                    digest.update(buf, 0, read)
                }
            } ?: return ""
            digest.digest().joinToString("") { "%02x".format(it) }
        }.getOrDefault("")
    }

    private fun dirSize(dir: java.io.File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    companion object {
        fun formatBytes(bytes: Long): String {
            if (bytes <= 0L) return "0 B"
            val units = arrayOf("B", "KB", "MB", "GB", "TB")
            var value = bytes.toDouble()
            var idx = 0
            while (value >= 1024.0 && idx < units.lastIndex) {
                value /= 1024.0
                idx++
            }
            return String.format(java.util.Locale.getDefault(), "%.1f %s", value, units[idx])
        }
    }
}
