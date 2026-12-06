package com.dsu.cleaner

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dsu.cleaner.api.CleanerContract as C
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val imageBytes: Long = 4L * GIB,
    val userdataBytes: Long = 2L * GIB,
    val reserveBytes: Long = C.DEFAULT_RESERVE_BYTES,
    val imageText: String = "4",
    val userdataText: String = "2",
    val freeBytes: Long = 0L,
    val rootAvailable: Boolean? = null,
    val busy: Boolean = false,
    val freedBytes: Long = 0L,
    val cleaned: Boolean = false,
    val fromSnap: Boolean = false,
    val log: List<String> = emptyList(),
) {
    val requiredBytes get() = imageBytes + userdataBytes + reserveBytes
    val missingBytes get() = (requiredBytes - freeBytes).coerceAtLeast(0L)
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
            )
        }
    }

    fun refresh() = _state.update { it.copy(freeBytes = freeBytesOnData()) }

    fun setImage(text: String) = _state.update { it.copy(imageText = text, imageBytes = parseGib(text)) }
    fun setUserdata(text: String) = _state.update { it.copy(userdataText = text, userdataBytes = parseGib(text)) }

    fun freeUp() = launchWork { s ->
        val target = s.requiredBytes + 256L * MIB
        step("System caches") { cleaner.evictSystemCaches(target) }
        if (ensureRoot()) {
            step("App caches (root)") { cleaner.trimCachesRoot(target) }
        } else {
            addLog("Root not available: skipped app cache trim")
        }
    }

    fun wipeDsu() = launchWork {
        if (ensureRoot()) step("Remove DSU data (root)") { cleaner.wipeDsuRoot() }
        else addLog("Root not available: cannot remove DSU data")
    }

    private fun ensureRoot(): Boolean {
        val root = _state.value.rootAvailable ?: cleaner.hasRoot().also { r ->
            _state.update { it.copy(rootAvailable = r) }
        }
        return root
    }

    private fun launchWork(block: suspend (UiState) -> Unit) {
        if (_state.value.busy) return
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(busy = true, log = emptyList()) }
            val before = freeBytesOnData()
            block(_state.value)
            val after = freeBytesOnData()
            _state.update {
                it.copy(
                    busy = false,
                    freeBytes = after,
                    freedBytes = it.freedBytes + (after - before).coerceAtLeast(0L),
                    cleaned = true,
                )
            }
        }
    }

    private fun step(name: String, run: () -> String) {
        val msg = runCatching(run).getOrElse { "failed: ${it.javaClass.simpleName} ${it.message.orEmpty()}" }
        addLog("$name: $msg")
    }

    private fun addLog(line: String) = _state.update { it.copy(log = it.log + line) }
}

fun parseGib(text: String): Long =
    ((text.replace(',', '.').toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0) * GIB).toLong()

fun gibText(bytes: Long): String = String.format(java.util.Locale.US, "%.2f", bytes / GIB.toDouble())
fun fmtGib(bytes: Long): String = String.format(java.util.Locale.US, "%.2f GiB", bytes / GIB.toDouble())
