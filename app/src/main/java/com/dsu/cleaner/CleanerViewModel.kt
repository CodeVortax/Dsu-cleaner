package com.dsu.cleaner

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dsu.cleaner.api.CleanerContract as C
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StepStatus { RUNNING, DONE, FAILED, SKIPPED }

data class LogEntry(val name: String, val message: String, val status: StepStatus)

data class UiState(
    val imageBytes: Long = 4L * GIB,
    val userdataBytes: Long = 2L * GIB,
    val reserveBytes: Long = C.DEFAULT_RESERVE_BYTES,
    val imageText: String = "4",
    val userdataText: String = "2",
    val reserveText: String = gibText(C.DEFAULT_RESERVE_BYTES),
    val freeBytes: Long = 0L,
    val rootAvailable: Boolean? = null,
    val rootChecking: Boolean = false,
    val busy: Boolean = false,
    val freedBytes: Long = 0L,
    val lastFreedBytes: Long = 0L,
    val hasRun: Boolean = false,
    val cleaned: Boolean = false,
    val fromSnap: Boolean = false,
    val pickedName: String? = null,
    val pickedCompressed: Boolean = false,
    val scanning: Boolean = false,
    val scanned: Boolean = false,
    val scanRoot: String? = null,
    val scannedFiles: List<ScannedFile> = emptyList(),
    val scanTotalBytes: Long = 0L,
    val scanError: String? = null,
    val log: List<LogEntry> = emptyList(),
) {
    val requiredBytes get() = imageBytes + userdataBytes + reserveBytes
    val missingBytes get() = (requiredBytes - freeBytes).coerceAtLeast(0L)
    val enough get() = missingBytes == 0L
}

class CleanerViewModel(app: Application) : AndroidViewModel(app) {
    private val cleaner = SpaceCleaner(app)
    private val _state = MutableStateFlow(UiState(freeBytes = freeBytesOnData()))
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun applyRequest(intent: Intent?) {
        if (intent?.action != C.ACTION_FREE_SPACE) return
        val image = intent.getLongExtra(C.EXTRA_IMAGE_BYTES, 4L * GIB).coerceAtLeast(0L)
        val userdata = intent.getLongExtra(C.EXTRA_USERDATA_BYTES, 2L * GIB).coerceAtLeast(0L)
        val reserve = intent.getLongExtra(C.EXTRA_RESERVE_BYTES, C.DEFAULT_RESERVE_BYTES).coerceAtLeast(0L)
        _state.update {
            it.copy(
                fromSnap = true,
                imageBytes = image,
                userdataBytes = userdata,
                reserveBytes = reserve,
                imageText = gibText(image),
                userdataText = gibText(userdata),
                reserveText = gibText(reserve),
                pickedName = null,
                pickedCompressed = false,
            )
        }
    }

    fun refresh() = _state.update { it.copy(freeBytes = freeBytesOnData()) }

    /** Re-checks root off the main thread. Skips when a result is already known unless [force]. */
    fun checkRoot(force: Boolean = false) {
        val s = _state.value
        if (s.busy || s.rootChecking) return
        if (!force && s.rootAvailable != null) return
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(rootChecking = true) }
            val root = cleaner.hasRoot()
            _state.update { it.copy(rootAvailable = root, rootChecking = false) }
        }
    }

    fun setImage(text: String) = _state.update {
        val clean = sanitizeNumber(text)
        it.copy(imageText = clean, imageBytes = parseGib(clean), pickedName = null, pickedCompressed = false)
    }

    fun setUserdata(text: String) = _state.update {
        val clean = sanitizeNumber(text)
        it.copy(userdataText = clean, userdataBytes = parseGib(clean))
    }

    fun setReserve(text: String) = _state.update {
        val clean = sanitizeNumber(text)
        it.copy(reserveText = clean, reserveBytes = parseGib(clean))
    }

    /** Reads the picked image's display name and size off the main thread and fills the image field. */
    fun pickImage(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = readPickedFile(getApplication<Application>(), uri) ?: return@launch
            _state.update {
                it.copy(
                    imageText = gibText(file.sizeBytes),
                    imageBytes = file.sizeBytes,
                    pickedName = file.name,
                    pickedCompressed = file.compressed,
                )
            }
        }
    }

    fun resetDefaults() = _state.update {
        it.copy(
            imageBytes = 4L * GIB,
            userdataBytes = 2L * GIB,
            reserveBytes = C.DEFAULT_RESERVE_BYTES,
            imageText = "4",
            userdataText = "2",
            reserveText = gibText(C.DEFAULT_RESERVE_BYTES),
            pickedName = null,
            pickedCompressed = false,
        )
    }

    /** Walks a folder the user picked with SAF and lists its largest files. */
    fun scanFolder(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            runCatching {
                app.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
            _state.update { it.copy(scanning = true, scanError = null) }
            val result = runCatching { scanTree(app, uri) }
            _state.update { s ->
                result.fold(
                    onSuccess = { r ->
                        s.copy(
                            scanning = false,
                            scanned = true,
                            scanRoot = r.rootName,
                            scannedFiles = r.files,
                            scanTotalBytes = r.totalBytes,
                        )
                    },
                    onFailure = { e ->
                        s.copy(
                            scanning = false,
                            scanned = true,
                            scannedFiles = emptyList(),
                            scanTotalBytes = 0L,
                            scanError = e.message ?: "Could not read that folder",
                        )
                    },
                )
            }
        }
    }

    fun deleteScannedFile(file: ScannedFile) {
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val ok = runCatching {
                DocumentsContract.deleteDocument(app.contentResolver, file.uri)
            }.getOrDefault(false)
            _state.update { s ->
                if (ok) s.copy(
                    scannedFiles = s.scannedFiles.filter { it.uri != file.uri },
                    scanTotalBytes = (s.scanTotalBytes - file.sizeBytes).coerceAtLeast(0L),
                    freeBytes = freeBytesOnData(),
                    scanError = null,
                ) else s.copy(scanError = "Could not delete ${file.name}")
            }
        }
    }

    fun useScannedFile(file: ScannedFile) = _state.update {
        it.copy(
            imageText = gibText(file.sizeBytes),
            imageBytes = file.sizeBytes,
            pickedName = file.name,
            pickedCompressed = file.name.endsWith(".gz", ignoreCase = true),
        )
    }

    /** Plain-text summary of the current numbers and the last run, for sharing or support. */
    fun report(): String {
        val s = _state.value
        val root = when (s.rootAvailable) {
            true -> "yes"
            false -> "no"
            null -> "unknown"
        }
        return buildString {
            appendLine("Dsu Cleaner")
            appendLine("Free on /data: ${fmtGib(s.freeBytes)}")
            appendLine("Required: ${fmtGib(s.requiredBytes)}")
            appendLine("Missing: ${fmtGib(s.missingBytes)}")
            appendLine("Image: ${fmtGib(s.imageBytes)}" + (s.pickedName?.let { " ($it)" } ?: ""))
            appendLine("Userdata: ${fmtGib(s.userdataBytes)}")
            appendLine("Reserve: ${fmtGib(s.reserveBytes)}")
            appendLine("Root: $root")
            if (s.hasRun) appendLine("Freed this run: ${fmtGib(s.lastFreedBytes)}")
            if (s.log.isNotEmpty()) {
                appendLine("Steps:")
                s.log.forEach { appendLine("- ${it.name}: ${it.message} [${it.status.name.lowercase()}]") }
            }
        }
    }

    fun freeUp() = launchWork { s ->
        val target = s.requiredBytes + 256L * MIB
        var worked = step("System caches") { cleaner.evictSystemCaches(target) }
        if (ensureRoot()) {
            worked = step("App caches (root)") { cleaner.trimCachesRoot(target) } || worked
        } else {
            skip("App caches (root)", "Root not available")
        }
        worked
    }

    fun wipeDsu() = launchWork {
        if (ensureRoot()) step("Remove DSU data (root)") { cleaner.wipeDsuRoot() }
        else {
            skip("Remove DSU data (root)", "Root not available")
            false
        }
    }

    private fun ensureRoot(): Boolean {
        _state.value.rootAvailable?.let { return it }
        val root = cleaner.hasRoot()
        _state.update { it.copy(rootAvailable = root) }
        return root
    }

    private fun launchWork(block: suspend (UiState) -> Boolean) {
        if (_state.value.busy) return
        viewModelScope.launch(Dispatchers.IO) {
            _state.update {
                it.copy(busy = true, log = emptyList(), hasRun = false, lastFreedBytes = 0L, cleaned = false)
            }
            val before = freeBytesOnData()
            val didWork = runCatching { block(_state.value) }.getOrDefault(false)
            val after = freeBytesOnData()
            val freed = (after - before).coerceAtLeast(0L)
            _state.update {
                it.copy(
                    busy = false,
                    freeBytes = after,
                    freedBytes = it.freedBytes + freed,
                    lastFreedBytes = freed,
                    hasRun = true,
                    cleaned = didWork || freed > 0L,
                )
            }
        }
    }

    private fun step(name: String, run: () -> String): Boolean {
        _state.update { it.copy(log = it.log + LogEntry(name, "Working…", StepStatus.RUNNING)) }
        val result = runCatching(run)
        val message = result.getOrElse { "failed: ${it.javaClass.simpleName} ${it.message.orEmpty()}" }
        val status = if (result.isSuccess) StepStatus.DONE else StepStatus.FAILED
        _state.update { it.copy(log = it.log.dropLast(1) + LogEntry(name, message, status)) }
        return result.isSuccess
    }

    private fun skip(name: String, reason: String) =
        _state.update { it.copy(log = it.log + LogEntry(name, reason, StepStatus.SKIPPED)) }
}

/** Keeps digits and a single decimal separator, so the fields can never hold garbage. */
fun sanitizeNumber(text: String): String {
    var dot = false
    return buildString {
        for (c in text.replace(',', '.')) {
            when {
                c.isDigit() -> append(c)
                c == '.' && !dot -> {
                    dot = true
                    append(c)
                }
            }
        }
    }
}

fun parseGib(text: String): Long =
    ((text.replace(',', '.').toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0) * GIB).toLong()

fun gibText(bytes: Long): String = String.format(java.util.Locale.US, "%.2f", bytes / GIB.toDouble())
fun fmtGib(bytes: Long): String = String.format(java.util.Locale.US, "%.2f GiB", bytes / GIB.toDouble())
