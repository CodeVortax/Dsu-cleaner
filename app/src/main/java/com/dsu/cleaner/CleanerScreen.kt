package com.dsu.cleaner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun CleanerScreen(
    state: UiState,
    onImage: (String) -> Unit,
    onUserdata: (String) -> Unit,
    onFreeUp: () -> Unit,
    onWipeDsu: () -> Unit,
    onReturn: () -> Unit,
    onOpenSnap: () -> Unit,
) {
    var confirmWipe by remember { mutableStateOf(false) }
    val enough = state.missingBytes == 0L

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Dsu Cleaner", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

            // ── Space check ──────────────────────────────────────────────
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (enough) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.errorContainer,
                ),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (enough) Icons.Filled.CheckCircle else Icons.Filled.Warning, contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            if (enough) "Enough space" else "Missing ${fmtGib(state.missingBytes)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (state.freeBytes.toFloat() / state.requiredBytes.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Line("Free on /data", fmtGib(state.freeBytes))
                    Line("Required", fmtGib(state.requiredBytes), bold = true)
                    Line("   System image", fmtGib(state.imageBytes))
                    Line("   Userdata", fmtGib(state.userdataBytes))
                    Line("   Reserve kept by gsid", fmtGib(state.reserveBytes))
                }
            }

            // ── Inputs ───────────────────────────────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.imageText, onValueChange = onImage, singleLine = true,
                    label = { Text("Image (GiB)") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = state.userdataText, onValueChange = onUserdata, singleLine = true,
                    label = { Text("Userdata (GiB)") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }

            // ── Actions ──────────────────────────────────────────────────
            Card(shape = RoundedCornerShape(28.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Free up space", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Evicts system caches" + when (state.rootAvailable) {
                            true -> " and trims every app's cache (root)."
                            false -> ". Root not available, so other apps' caches are left to the system."
                            null -> ", and trims every app's cache if root is granted.",
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(onClick = onFreeUp, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                        Text(if (state.busy) "Working…" else "Free up space")
                    }
                    FilledTonalButton(onClick = { confirmWipe = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                        Text("Remove installed DSU (root)")
                    }
                    if (state.cleaned) Text("Freed so far: ${fmtGib(state.freedBytes)}", style = MaterialTheme.typography.labelLarge)
                    state.log.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                }
            }

            if (!enough) {
                Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Text(
                        "Tip: the Download folder lives on /data too. Moving the .img / .img.gz to an SD card or USB drive frees its full size.",
                        Modifier.padding(20.dp), style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            if (state.fromSnap) {
                Button(onClick = onReturn, modifier = Modifier.fillMaxWidth()) { Text("Return to Dsu Snap") }
            } else {
                OutlinedButton(onClick = onOpenSnap, modifier = Modifier.fillMaxWidth()) { Text("Open Dsu Snap") }
            }
        }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            title = { Text("Remove installed DSU?") },
            text = { Text("This deletes the installed DSU system and its userdata. It cannot be undone.") },
            confirmButton = { TextButton(onClick = { confirmWipe = false; onWipeDsu() }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { confirmWipe = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun Line(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (bold) FontWeight.Bold else null)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = if (bold) FontWeight.Bold else null)
    }
}
