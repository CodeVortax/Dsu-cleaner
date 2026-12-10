# Dsu Cleaner

Frees `/data` space before a DSU/GSI install and tells you exactly how much is missing.
Android 10-17 (minSdk 29, target 37). No internet permission.

**Required free space** = system image + userdata + gsid reserve (default 8,388,608,000 B, the value gsid enforced on RMX3830 / Android 15).

## What it does
- No root: asks the system to evict app caches (`StorageManager.allocateBytes`, API 26+).
- Root: `pm trim-caches <target>`; optional `gsi_tool wipe` to remove an installed DSU.
- Live space gauge: free on `/data`, required, missing, and the gsid reserve.
- Pick the system image (`.img` / `.img.gz`) and its size is filled in automatically.
- Scan a folder (SAF, no storage permission) to find the largest leftover files, then delete them or reuse one as the image.
- Copy a plain-text report of the numbers and the last run.

The UI follows the same Material 3 Expressive design language as Dsu Snap
(electric-blue seed palette, expressive shapes, Google Sans Flex).

## API v1 (Dsu Snap <-> Dsu Cleaner)
See `app/src/main/java/com/dsu/cleaner/api/CleanerContract.kt`.
- Snap -> Cleaner: `startActivityForResult` with action `com.dsu.cleaner.action.FREE_SPACE`, package `com.dsu.cleaner`, extras `IMAGE_BYTES`, `USERDATA_BYTES`, optional `RESERVE_BYTES` (Long).
- Cleaner -> Snap: activity result (`RESULT_OK` = cleaned, `RESULT_CANCELED` = nothing cleaned) with `FREE_BYTES`, `REQUIRED_BYTES`, `MISSING_BYTES`, `FREED_BYTES`.
- Opened standalone, the cleaner launches Snap with the same extras plus `com.dsu.snap.extra.FROM_CLEANER`.

## Build and release

All builds run in GitHub Actions; the app is not built on the phone.

| Workflow | When | Output |
| --- | --- | --- |
| `.github/workflows/android.yml` | push / PR to `main`, `master`, `Dev`, `nightly`, or manual | signed release APK + debug APK (artifacts) |
| `.github/workflows/release.yml` | `v*` tag, or manual with `publish` | signed APK, provenance bundle, GitHub Release |

### Signing
Release signing uses the same four repository secrets as Dsu Snap:

- `KEYSTORE_BASE64`
- `SIGNING_STORE_PASSWORD`
- `SIGNING_KEY_ALIAS`
- `SIGNING_KEY_PASSWORD`

`app/build.gradle.kts` reads them from `SIGNING_KEYSTORE_FILE`,
`SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS` and `SIGNING_KEY_PASSWORD`.
`android.yml` falls back to an **unsigned** release APK when they are missing;
`release.yml` requires them and fails without them.

Optionally set the repository variable `EXPECTED_SIGNER_DIGEST` (SHA-256 of the
release certificate, lowercase, no colons) to make CI fail when the APK is signed
by an unexpected key. The digest is printed in the workflow log.

### Cutting a release
1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Commit, then push a tag matching the version: `git tag v1.0.0 && git push origin v1.0.0`.
3. `release.yml` validates the tag against `versionName` (and that `versionCode`
   increased), builds the signed APK, attests provenance and publishes the release.

The APK is published both as `Dsu-Cleaner-v<version>.apk` and as the stable
`app-release.apk` alias, with `SHA256SUMS` and a Sigstore provenance bundle.

### Local build (desktop only)
```sh
./gradlew :app:assembleDebug
```
