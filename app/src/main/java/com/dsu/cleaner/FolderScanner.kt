package com.dsu.cleaner

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract

data class ScannedFile(val uri: Uri, val name: String, val sizeBytes: Long)

data class ScanResult(val rootName: String, val files: List<ScannedFile>, val totalBytes: Long)

/**
 * Walks a SAF tree (picked with OpenDocumentTree) and returns the [limit] largest files.
 * [maxEntries] caps the walk so a huge tree cannot run forever.
 */
fun scanTree(context: Context, treeUri: Uri, limit: Int = 12, maxEntries: Int = 5000): ScanResult {
    val resolver = context.contentResolver
    val rootId = DocumentsContract.getTreeDocumentId(treeUri)
    val rootName = queryName(resolver, DocumentsContract.buildDocumentUriUsingTree(treeUri, rootId))
        ?: "folder"

    val found = mutableListOf<ScannedFile>()
    var total = 0L
    var seen = 0
    val pending = ArrayDeque<Pair<String, Int>>()
    pending.addLast(rootId to 0)

    while (pending.isNotEmpty() && seen < maxEntries) {
        val (docId, depth) = pending.removeFirst()
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
        runCatching {
            resolver.query(
                children,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_SIZE,
                ),
                null, null, null,
            )?.use { cursor ->
                while (cursor.moveToNext() && seen < maxEntries) {
                    seen++
                    val id = cursor.getString(0)
                    val name = cursor.getString(1) ?: id
                    val mime = cursor.getString(2)
                    val size = if (cursor.isNull(3)) 0L else cursor.getLong(3)
                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        if (depth < 6) pending.addLast(id to depth + 1)
                    } else {
                        total += size
                        found += ScannedFile(DocumentsContract.buildDocumentUriUsingTree(treeUri, id), name, size)
                    }
                }
            }
        }
    }

    return ScanResult(rootName, found.sortedByDescending { it.sizeBytes }.take(limit), total)
}

private fun queryName(resolver: ContentResolver, uri: Uri): String? = runCatching {
    resolver.query(uri, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
        ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
}.getOrNull()
