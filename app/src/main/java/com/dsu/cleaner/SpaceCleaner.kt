package com.dsu.cleaner

import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import com.topjohnwu.superuser.Shell

const val GIB = 1024L * 1024L * 1024L
const val MIB = 1024L * 1024L

fun freeBytesOnData(): Long =
    StatFs(Environment.getDataDirectory().absolutePath).availableBytes

class SpaceCleaner(private val context: Context) {

    /** Blocking: may show the root prompt. Call off the main thread. */
    fun hasRoot(): Boolean = runCatching { Shell.getShell().isRoot }.getOrDefault(false)

    /**
     * No root needed (API 26+): asks the system to guarantee [targetFreeBytes] on the data
     * volume, which makes it evict other apps' caches to get there.
     */
    fun evictSystemCaches(targetFreeBytes: Long): String {
        val sm = context.getSystemService(StorageManager::class.java)
        val uuid = sm.getUuidForPath(context.filesDir)
        val allocatable = sm.getAllocatableBytes(uuid)
        val want = minOf(allocatable, targetFreeBytes)
        if (want <= 0L) return "nothing to evict"
        sm.allocateBytes(uuid, want)
        return "system asked to free up to ${want / MIB} MiB"
    }

    /** Root: trims every app's cache until [targetFreeBytes] is free. */
    fun trimCachesRoot(targetFreeBytes: Long): String {
        val r = Shell.cmd("pm trim-caches $targetFreeBytes").exec()
        return if (r.isSuccess) "pm trim-caches ok" else "pm trim-caches failed (${r.code})"
    }

    /** Root: removes the installed DSU image and its leftovers. Destructive. */
    fun wipeDsuRoot(): String {
        val r = Shell.cmd("gsi_tool wipe").exec()
        return if (r.isSuccess) "gsi_tool wipe ok" else "gsi_tool wipe failed (${r.code}): ${r.err.joinToString(" ")}"
    }
}
