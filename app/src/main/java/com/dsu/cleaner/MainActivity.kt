package com.dsu.cleaner

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dsu.cleaner.api.CleanerContract as C

class MainActivity : ComponentActivity() {
    private val vm: CleanerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) vm.applyRequest(intent)
        setContent {
            DsuCleanerTheme {
                val state by vm.state.collectAsStateWithLifecycle()
                // Keep the activity result current so back/finish always returns fresh numbers.
                LaunchedEffect(state.cleaned, state.freeBytes, state.freedBytes, state.requiredBytes) {
                    if (callingActivity != null) {
                        setResult(if (state.cleaned) RESULT_OK else RESULT_CANCELED, resultIntent(state))
                    }
                }
                CleanerScreen(
                    state = state,
                    onImage = vm::setImage,
                    onUserdata = vm::setUserdata,
                    onReserve = vm::setReserve,
                    onFreeUp = vm::freeUp,
                    onWipeDsu = vm::wipeDsu,
                    onPickImage = vm::pickImage,
                    onReset = vm::resetDefaults,
                    onCopyReport = { copyReport() },
                    onScanFolder = vm::scanFolder,
                    onDeleteFile = vm::deleteScannedFile,
                    onUseFile = vm::useScannedFile,
                    onReturn = { finish() },
                    onOpenSnap = { openSnap(state) },
                    onRefresh = {
                        vm.refresh()
                        vm.checkRoot(force = true)
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refresh()
    }

    private fun resultIntent(s: UiState) = Intent()
        .putExtra(C.EXTRA_API_VERSION, C.API_VERSION)
        .putExtra(C.EXTRA_FREE_BYTES, s.freeBytes)
        .putExtra(C.EXTRA_REQUIRED_BYTES, s.requiredBytes)
        .putExtra(C.EXTRA_MISSING_BYTES, s.missingBytes)
        .putExtra(C.EXTRA_FREED_BYTES, s.freedBytes)

    private fun copyReport() {
        val clipboard = getSystemService(ClipboardManager::class.java) ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText("Dsu Cleaner report", vm.report()))
        Toast.makeText(this, "Report copied", Toast.LENGTH_SHORT).show()
    }

    private fun openSnap(s: UiState) {
        val launch = packageManager.getLaunchIntentForPackage(C.SNAP_PACKAGE)
        if (launch == null) {
            Toast.makeText(this, "Dsu Snap is not installed", Toast.LENGTH_SHORT).show()
            return
        }
        startActivity(launch.putExtras(resultIntent(s)).putExtra(C.EXTRA_FROM_CLEANER, true))
    }
}
