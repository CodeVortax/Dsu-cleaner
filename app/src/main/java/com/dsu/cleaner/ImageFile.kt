package com.dsu.cleaner

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

data class PickedFile(val name: String, val sizeBytes: Long, val compressed: Boolean)

/**
 * Reads name and size from a SAF [uri] without opening the content.
 * Returns null when the provider does not expose a usable size.
 */
fun readPickedFile(context: Context, uri: Uri): PickedFile? {
    var name = uri.lastPathSegment?.substringAfterLast('/') ?: "image"
    var size = -1L
    runCatching {
        context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0 && !cursor.isNull(nameIndex)) {
                        name = cursor.getString(nameIndex) ?: name
                    }
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        size = cursor.getLong(sizeIndex)
                    }
                }
            }
    }
    if (size <= 0L) return null
    return PickedFile(name, size, name.endsWith(".gz", ignoreCase = true))
}
