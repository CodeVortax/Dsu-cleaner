# Dsu Cleaner

Frees `/data` space before a DSU/GSI install and tells you exactly how much is missing.
Android 10-17 (minSdk 29, target 37). No internet permission.

**Required free space** = system image + userdata + gsid reserve (default 8,388,608,000 B, the value gsid enforced on RMX3830 / Android 15).

## What it does
- No root: asks the system to evict app caches (`StorageManager.allocateBytes`, API 26+).
- Root: `pm trim-caches <target>`; optional `gsi_tool wipe` to remove an installed DSU.

## API v1 (Dsu Snap <-> Dsu Cleaner)
See `app/src/main/java/com/dsu/cleaner/api/CleanerContract.kt`.
- Snap -> Cleaner: `startActivityForResult` with action `com.dsu.cleaner.action.FREE_SPACE`, package `com.dsu.cleaner`, extras `IMAGE_BYTES`, `USERDATA_BYTES`, optional `RESERVE_BYTES` (Long).
- Cleaner -> Snap: activity result (`RESULT_OK` = cleaned, `RESULT_CANCELED` = nothing cleaned) with `FREE_BYTES`, `REQUIRED_BYTES`, `MISSING_BYTES`, `FREED_BYTES`.
- Opened standalone, the cleaner launches Snap with the same extras plus `com.dsu.snap.extra.FROM_CLEANER`.

## Build
GitHub Actions only: `gh workflow run android.yml --repo CodeVortax/Dsu-cleaner --ref master`.
Signing uses the same four secrets as Dsu Snap.
