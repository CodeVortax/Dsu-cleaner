package com.dsu.cleaner.api

/**
 * Public contract between Dsu Snap and Dsu Cleaner (API v1).
 * Keep this file identical to com.dsu.snap.util.CleanerBridge's constants.
 *
 * Snap -> Cleaner: startActivityForResult(Intent(ACTION_FREE_SPACE).setPackage(CLEANER_PACKAGE)
 *     .putExtra(EXTRA_IMAGE_BYTES, ...).putExtra(EXTRA_USERDATA_BYTES, ...))
 * Cleaner -> Snap: result intent (RESULT_OK = something was cleaned, RESULT_CANCELED = nothing cleaned)
 *     carrying EXTRA_FREE_BYTES / EXTRA_REQUIRED_BYTES / EXTRA_MISSING_BYTES / EXTRA_FREED_BYTES.
 * When started standalone, the cleaner launches Snap with the same result extras + EXTRA_FROM_CLEANER.
 */
object CleanerContract {
    const val API_VERSION = 1
    const val CLEANER_PACKAGE = "com.dsu.cleaner"
    const val SNAP_PACKAGE = "com.dsu.snap"
    const val RELEASES_URL = "https://github.com/CodeVortax/Dsu-cleaner/releases/latest"

    const val ACTION_FREE_SPACE = "com.dsu.cleaner.action.FREE_SPACE"

    // request extras (all Long, bytes)
    const val EXTRA_IMAGE_BYTES = "com.dsu.cleaner.extra.IMAGE_BYTES"
    const val EXTRA_USERDATA_BYTES = "com.dsu.cleaner.extra.USERDATA_BYTES"
    const val EXTRA_RESERVE_BYTES = "com.dsu.cleaner.extra.RESERVE_BYTES"

    // result extras (all Long, bytes, plus API version Int)
    const val EXTRA_API_VERSION = "com.dsu.cleaner.extra.API_VERSION"
    const val EXTRA_FREE_BYTES = "com.dsu.cleaner.extra.FREE_BYTES"
    const val EXTRA_REQUIRED_BYTES = "com.dsu.cleaner.extra.REQUIRED_BYTES"
    const val EXTRA_MISSING_BYTES = "com.dsu.cleaner.extra.MISSING_BYTES"
    const val EXTRA_FREED_BYTES = "com.dsu.cleaner.extra.FREED_BYTES"

    // set on the intent the cleaner uses to open Snap
    const val EXTRA_FROM_CLEANER = "com.dsu.snap.extra.FROM_CLEANER"

    /** Free space gsid insisted on leaving on /data on Realme C51 / Android 15 (8000 MiB). */
    const val DEFAULT_RESERVE_BYTES = 8_388_608_000L
}
