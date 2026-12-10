package com.dsu.cleaner

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private data class Preset(val label: String, val image: Int, val userdata: Int)

private val presets = listOf(
    Preset("4 + 2 GiB", 4, 2),
    Preset("6 + 4 GiB", 6, 4),
    Preset("8 + 2 GiB", 8, 2),
)

@Composable
fun CleanerScreen(
    state: UiState,
    onImage: (String) -> Unit,
    onUserdata: (String) -> Unit,
    onReserve: (String) -> Unit,
    onFreeUp: () -> Unit,
    onWipeDsu: () -> Unit,
    onPickImage: (Uri) -> Unit,
    onReset: () -> Unit,
    onCopyReport: () -> Unit,
    onScanFolder: (Uri) -> Unit,
    onDeleteFile: (ScannedFile) -> Unit,
    onUseFile: (ScannedFile) -> Unit,
    onReturn: () -> Unit,
    onOpenSnap: () -> Unit,
    onRefresh: () -> Unit,
) {
    val progress by animateFloatAsState(
        targetValue = (state.freeBytes.toFloat() / state.requiredBytes.coerceAtLeast(1L)).coerceIn(0f, 1f),
        label = "progress",
    )
    val freeAnimated by animateFloatAsState(state.freeBytes.toFloat(), label = "free")
    val pulse = rememberInfiniteTransition(label = "pulse")
    val glow by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "glow",
    )

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainerHighest) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            TopBar(onRefresh)
            Surface(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = MaterialTheme.colorScheme.background,
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SectionTitle("Space")
                    HeroCard(state, progress, freeAnimated, if (state.enough) 1f else glow)
                    SectionTitle("Image & userdata")
                    RequestCard(state, onImage, onUserdata, onReserve, onPickImage, onReset)
                    SectionTitle("Free up")
                    ActionCard(state, onFreeUp, onWipeDsu, onCopyReport)
                    SectionTitle("Storage")
                    FilesCard(state, onScanFolder, onDeleteFile, onUseFile)
                    if (!state.enough) {
                        SectionTitle("Tip")
                        TipCard()
                    }
                    Spacer(Modifier.height(8.dp))
                    if (state.fromSnap) {
                        PrimaryActionButton(
                            text = "Return to Dsu Snap",
                            onClick = onReturn,
                            modifier = Modifier.fillMaxWidth(),
                            glow = true,
                        )
                    } else {
                        SecondaryActionButton(
                            text = "Open Dsu Snap",
                            onClick = onOpenSnap,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun TopBar(onRefresh: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 6.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Dsu Cleaner", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Make room before you install",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onRefresh) {
            Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
        }
    }
}

@Composable
private fun HeroCard(state: UiState, progress: Float, freeAnimated: Float, glow: Float) {
    CleanerCard(contentPadding = PaddingValues(18.dp)) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                SpaceGauge(progress, state.enough, glow, Modifier.size(200.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${(progress * 100).roundToInt()}%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (state.enough) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error,
                    )
                    Text(
                        "of required",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                if (state.enough) "You're ready to install" else "Missing ${fmtGib(state.missingBytes)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            RootPill(state.rootAvailable, state.rootChecking)
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MetricRow("Free on /data", fmtGib(freeAnimated.toLong()))
                MetricRow("Required", fmtGib(state.requiredBytes), bold = true)
                MetricRow("  System image", fmtGib(state.imageBytes))
                MetricRow("  Userdata", fmtGib(state.userdataBytes))
                MetricRow("  Reserve for gsid", fmtGib(state.reserveBytes))
            }
        }
    }
}

@Composable
private fun SpaceGauge(progress: Float, enough: Boolean, glow: Float, modifier: Modifier) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val accent = if (enough) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    Canvas(modifier) {
        val stroke = 20.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        drawArc(
            color = track,
            startAngle = 135f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            brush = Brush.sweepGradient(listOf(accent.copy(alpha = 0.4f * glow), accent)),
            startAngle = 135f,
            sweepAngle = 270f * progress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun RootPill(root: Boolean?, checking: Boolean) {
    val (label, background, foreground) = when {
        checking -> Triple(
            "Checking root…",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
        root == true -> Triple(
            "Root granted",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        root == false -> Triple(
            "No root",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
        else -> Triple(
            "Root not checked",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Surface(shape = CleanerShapes.Chip, color = background, contentColor = foreground) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (root == true) Icons.Filled.CheckCircle else Icons.Filled.Warning, null, Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun RequestCard(
    state: UiState,
    onImage: (String) -> Unit,
    onUserdata: (String) -> Unit,
    onReserve: (String) -> Unit,
    onPickImage: (Uri) -> Unit,
    onReset: () -> Unit,
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onPickImage(uri)
    }
    CleanerCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "What are you installing?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onReset) { Text("Reset") }
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            presets.forEach { preset ->
                FilterChip(
                    selected = state.imageBytes == preset.image * GIB &&
                        state.userdataBytes == preset.userdata * GIB,
                    onClick = {
                        onImage(preset.image.toString())
                        onUserdata(preset.userdata.toString())
                    },
                    label = { Text(preset.label) },
                    shape = CleanerShapes.Chip,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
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
        Spacer(Modifier.height(10.dp))
        SecondaryActionButton(
            text = "Choose image file (.img / .img.gz)",
            onClick = { picker.launch(arrayOf("*/*")) },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp)) },
        )
        state.pickedName?.let { name ->
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CheckCircle, contentDescription = null, Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (state.pickedCompressed) {
                Text(
                    "Compressed file: the installed image may be larger than its size here.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.reserveText, onValueChange = onReserve, singleLine = true,
            label = { Text("Reserve (GiB)") },
            supportingText = { Text("Kept free for gsid") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
    }
}

@Composable
private fun ActionCard(state: UiState, onFreeUp: () -> Unit, onWipeDsu: () -> Unit, onCopyReport: () -> Unit) {
    var confirmWipe by remember { mutableStateOf(false) }
    CleanerCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Free up space",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (state.busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        }
        Text(
            "Evicts system caches" + when (state.rootAvailable) {
                true -> " and trims every app's cache (root)."
                false -> ". Root not available, so other apps' caches are left to the system."
                null -> ", and trims every app's cache if root is granted."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        PrimaryActionButton(
            text = if (state.busy) "Working…" else "Free up space",
            onClick = onFreeUp,
            enabled = !state.busy,
            glow = true,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp)) },
        )
        Spacer(Modifier.height(8.dp))
        SecondaryActionButton(
            text = "Remove installed DSU (root)",
            onClick = { confirmWipe = true },
            enabled = !state.busy,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp)) },
        )

        if (state.log.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.log.forEach { StepRow(it) }
            }
        }
        if (state.hasRun) {
            Spacer(Modifier.height(12.dp))
            ResultRow(state)
        }
        if (state.hasRun || state.log.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            SecondaryActionButton(
                text = "Copy report",
                onClick = onCopyReport,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Remove installed DSU?") },
            text = { Text("This deletes the installed DSU system and its userdata. It cannot be undone.") },
            confirmButton = { TextButton(onClick = { confirmWipe = false; onWipeDsu() }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { confirmWipe = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun FilesCard(
    state: UiState,
    onScanFolder: (Uri) -> Unit,
    onDeleteFile: (ScannedFile) -> Unit,
    onUseFile: (ScannedFile) -> Unit,
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) onScanFolder(uri)
    }
    var pendingDelete by remember { mutableStateOf<ScannedFile?>(null) }

    CleanerCard {
        Text("Big files", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            "Scan a folder (for example Download) to find leftover DSU images and other large files.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        SecondaryActionButton(
            text = when {
                state.scanning -> "Scanning…"
                state.scanned -> "Scan another folder"
                else -> "Scan a folder"
            },
            onClick = { picker.launch(null) },
            enabled = !state.scanning,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
        )
        if (state.scanning) {
            Spacer(Modifier.height(8.dp))
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        }
        if (state.scanned) {
            Spacer(Modifier.height(10.dp))
            Text(
                "${state.scanRoot ?: "Folder"} · ${fmtGib(state.scanTotalBytes)} total",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.scanError?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            if (state.scannedFiles.isEmpty() && state.scanError == null) {
                Text("No files found in that folder.", style = MaterialTheme.typography.bodySmall)
            }
            state.scannedFiles.forEach { file ->
                FileRow(
                    file = file,
                    onUse = { onUseFile(file) },
                    onDelete = { pendingDelete = file },
                )
            }
        }
    }

    pendingDelete?.let { file ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete file?") },
            text = { Text("${file.name}\n${fmtGib(file.sizeBytes)}\n\nThis cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { pendingDelete = null; onDeleteFile(file) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun FileRow(file: ScannedFile, onUse: () -> Unit, onDelete: () -> Unit) {
    val looksLikeImage = file.name.looksLikeImage()
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                file.name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                fmtGib(file.sizeBytes),
                style = MaterialTheme.typography.bodySmall,
                color = if (looksLikeImage) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (looksLikeImage) {
            TextButton(onClick = onUse) { Text("Use") }
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Filled.Delete, contentDescription = "Delete",
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}

private fun String.looksLikeImage(): Boolean {
    val lower = lowercase()
    return lower.endsWith(".img") || lower.endsWith(".img.gz") || lower.endsWith(".gz")
}

@Composable
private fun StepRow(entry: LogEntry) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        when (entry.status) {
            StepStatus.RUNNING -> CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
            StepStatus.DONE -> Icon(
                Icons.Filled.CheckCircle, null, Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            StepStatus.FAILED -> Icon(
                Icons.Filled.Warning, null, Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.error,
            )
            StepStatus.SKIPPED -> Icon(
                Icons.Filled.Info, null, Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(entry.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
            Text(
                entry.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ResultRow(state: UiState) {
    val success = state.lastFreedBytes > 0L
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (success) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (success) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (success) Icons.Filled.CheckCircle else Icons.Filled.Warning, null)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    if (success) "Freed ${fmtGib(state.lastFreedBytes)}" else "Nothing was freed",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    if (state.enough) "${fmtGib(state.freeBytes)} free now"
                    else "Still missing ${fmtGib(state.missingBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun TipCard() {
    CleanerCard(containerColor = MaterialTheme.colorScheme.tertiaryContainer) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
            Text(
                "The Download folder lives on /data too. Moving the .img / .img.gz to an SD card or USB drive frees its full size.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (bold) FontWeight.Bold else null,
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
