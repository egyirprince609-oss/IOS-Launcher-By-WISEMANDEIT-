package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BackupSchedule
import com.example.data.model.PresetCatalog
import com.example.system.StorageManagerRepository
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CloudBackupScreen(
    viewModel: ExperienceViewModel,
    onBack: () -> Unit,
    onOpenStore: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val records by viewModel.backupRecords.collectAsStateWithLifecycle()

    val destPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) viewModel.setBackupDestination(uri)
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.backupFilesToConfiguredDestination(uris)
    }

    val df = SimpleDateFormat("MMM d • h:mm a", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Backup & Cloud Plans",
            subtitle = "SAF backups & honest remote cloud architecture",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DisclosureNoticeCard(
                    "Real remote cloud capacity requires a connected, authenticated cloud storage backend (e.g., Google Cloud Storage / S3 / Drive API). We never display fictional cloud storage space."
                )
            }

            item {
                GlassCard(cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Backup Destination (SAF)", style = MaterialTheme.typography.titleMedium)
                        StatusPill(
                            label = if (prefs.backupDestinationUri.isNotBlank()) "SET" else "UNSET",
                            granted = prefs.backupDestinationUri.isNotBlank()
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Destination: ${prefs.backupDestinationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { destPicker.launch(null) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("backup_choose_dest"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Set Folder")
                        }
                        Button(
                            onClick = { filePicker.launch(arrayOf("*/*")) },
                            enabled = prefs.backupDestinationUri.isNotBlank(),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("backup_select_files"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Back Up Files")
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("WorkManager Verification Schedule", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BackupSchedule.entries.forEach { schedule ->
                            FilterChip(
                                selected = prefs.backupSchedule == schedule,
                                onClick = { viewModel.setBackupSchedule(schedule) },
                                label = { Text(schedule.label) }
                            )
                        }
                    }
                }
            }

            item { SectionHeading("Proposed Infrastructure-Backed Cloud Plans") }
            items(PresetCatalog.cloudStoragePlans, key = { it.id }) { plan ->
                GlassCard(cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.title, style = MaterialTheme.typography.titleMedium)
                            Text(plan.billingLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(plan.priceGhs, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(8.dp))
                    plan.highlights.forEach { line ->
                        Text("• $line", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(plan.providerNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item { SectionHeading("Backup History (${records.size})") }
            if (records.isEmpty()) {
                item {
                    GlassCard(cornerRadius = 20.dp) {
                        Text(
                            "No backups recorded yet. Pick a destination folder and select files to create SHA-256 verified copies.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(records, key = { it.id }) { rec ->
                    GlassCard(cornerRadius = 18.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.fileName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${StorageManagerRepository.formatBytes(rec.sizeBytes)} • ${rec.destinationLabel} • ${df.format(Date(rec.createdAt))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (rec.checksumSha256.isNotBlank()) {
                                    Text(
                                        "SHA-256: ${rec.checksumSha256.take(18)}…",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            StatusPill(rec.status, granted = true)
                            IconButton(onClick = { viewModel.deleteBackupRecord(rec.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove backup log")
                            }
                        }
                    }
                }
            }
        }
    }
}
