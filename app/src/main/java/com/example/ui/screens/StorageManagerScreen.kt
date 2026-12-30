package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PresetCatalog
import com.example.system.ScannedFileItem
import com.example.system.StorageManagerRepository
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PresetGridCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.StatusPill

@Composable
fun StorageManagerScreen(
    viewModel: ExperienceViewModel,
    onOpenBackup: () -> Unit,
    onOpenStore: () -> Unit
) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val stats by viewModel.storageStats.collectAsStateWithLifecycle()
    val scanned by viewModel.scannedFiles.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var previewTheme by remember(prefs.storageThemeId) {
        mutableStateOf(PresetCatalog.findStorageTheme(prefs.storageThemeId))
    }
    var showDuplicatesOnly by remember { mutableStateOf(false) }
    val selectedUris = remember { mutableStateListOf<String>() }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            selectedUris.clear()
            viewModel.scanSelectedFolder(uri)
        }
    }

    val displayedFiles: List<ScannedFileItem> = remember(scanned, showDuplicatesOnly) {
        if (showDuplicatesOnly) scanned.filter { it.isDuplicate } else scanned
    }
    val isThemeUnlocked = viewModel.isUnlocked(previewTheme.tier)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Smart Storage",
            subtitle = "${StorageManagerRepository.formatBytes(stats.availableBytes)} free • ${previewTheme.name}",
            trailing = {
                IconButton(onClick = { viewModel.refreshStorageStats() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh storage metrics")
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Overview") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Analyze") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("15 Styles") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(previewTheme.cornerDp.dp))
                                .border(1.dp, previewTheme.borderColor, RoundedCornerShape(previewTheme.cornerDp.dp)),
                            shape = RoundedCornerShape(previewTheme.cornerDp.dp),
                            color = previewTheme.surfaceColor
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(106.dp)) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawArc(
                                            color = previewTheme.textColor.copy(alpha = 0.16f),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = previewTheme.accentColor,
                                            startAngle = -90f,
                                            sweepAngle = 360f * stats.usedFraction,
                                            useCenter = false,
                                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${(stats.usedFraction * 100).toInt()}%",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = previewTheme.textColor
                                        )
                                        Text(
                                            text = "USED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = previewTheme.textColor.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Device Storage", style = MaterialTheme.typography.titleLarge, color = previewTheme.textColor)
                                    MetricRow("Total Capacity", StorageManagerRepository.formatBytes(stats.totalBytes), previewTheme.textColor)
                                    MetricRow("Used", StorageManagerRepository.formatBytes(stats.usedBytes), previewTheme.accentColor)
                                    MetricRow("Available", StorageManagerRepository.formatBytes(stats.availableBytes), previewTheme.textColor)
                                    MetricRow("App Data", StorageManagerRepository.formatBytes(stats.appPrivateBytes), previewTheme.textColor.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }

                    item {
                        DisclosureNoticeCard(
                            "No Android app can physically expand built-in storage or RAM, nor clear other apps' private caches without system rights. Cloud backup is separate from device internal storage."
                        )
                    }

                    item {
                        GlassCard(cornerRadius = 22.dp) {
                            Text("Storage Actions", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { selectedTab = 1; folderPicker.launch(null) },
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("storage_scan_folder"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Scan Selected Folder (SAF)")
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onOpenBackup,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("storage_open_backup"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Backup Center & Cloud Plans")
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    runCatching { context.startActivity(viewModel.permissionManager.storageSettingsIntent()) }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Open Android Storage Settings")
                            }
                        }
                    }
                }
            }

            1 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { folderPicker.launch(null) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Choose Folder")
                        }
                        OutlinedButton(
                            onClick = { showDuplicatesOnly = !showDuplicatesOnly },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (showDuplicatesOnly) "Show All" else "Duplicates Only")
                        }
                    }

                    if (selectedUris.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${selectedUris.size} selected for cleanup", style = MaterialTheme.typography.labelLarge)
                            Button(
                                onClick = { showDeleteConfirm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Delete")
                            }
                        }
                    }

                    if (isScanning) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(10.dp))
                                Text("Scanning & hashing files on-device…", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else if (displayedFiles.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "Pick a folder such as Downloads or Documents using Android's zero-permission Storage Access Framework to inspect large files and exact SHA-256 duplicates.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 112.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(displayedFiles, key = { it.uriString }) { file ->
                                val isChecked = file.uriString in selectedUris
                                GlassCard(
                                    cornerRadius = 18.dp,
                                    onClick = {
                                        if (isChecked) selectedUris.remove(file.uriString)
                                        else selectedUris.add(file.uriString)
                                    }
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked ->
                                                if (checked) selectedUris.add(file.uriString)
                                                else selectedUris.remove(file.uriString)
                                            }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(file.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(StorageManagerRepository.formatBytes(file.sizeBytes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if (file.isDuplicate) {
                                            StatusPill("DUPLICATE", granted = false)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Preview: ${previewTheme.name}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Button(
                                onClick = {
                                    if (isThemeUnlocked) {
                                        viewModel.setStorageTheme(previewTheme)
                                        viewModel.showMessage("${previewTheme.name} applied.")
                                    } else onOpenStore()
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (!isThemeUnlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Unlock")
                                } else Text("Save")
                            }
                        }
                    }
                    items(PresetCatalog.storageThemes.chunked(2).size) { idx ->
                        val pair = PresetCatalog.storageThemes.chunked(2)[idx]
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { preset ->
                                PresetGridCard(
                                    preset = preset,
                                    selected = previewTheme.id == preset.id,
                                    isUnlocked = viewModel.isUnlocked(preset.tier),
                                    onPreview = { previewTheme = preset },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        val toRemove = scanned.filter { it.uriString in selectedUris }
        val totalBytes = toRemove.sumOf { it.sizeBytes }
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Confirm Safe Deletion") },
            text = {
                Text("Permanently remove ${toRemove.size} selected file(s) (${StorageManagerRepository.formatBytes(totalBytes)})? Files are never deleted without your confirmation.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteScannedFiles(toRemove)
                        selectedUris.clear()
                        showDeleteConfirm = false
                    }
                ) {
                    Text("Delete Files", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MetricRow(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = color.copy(alpha = 0.72f))
        Text(value, style = MaterialTheme.typography.labelSmall, color = color)
    }
}
