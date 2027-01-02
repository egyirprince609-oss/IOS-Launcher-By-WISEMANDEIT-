package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AfricaMarkets
import com.example.ui.AfriPostViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill

@Composable
fun AfricaLeadFinderScreen(
    viewModel: AfriPostViewModel,
    onPitchInComposer: (String) -> Unit
) {
    val leads by viewModel.leads.collectAsStateWithLifecycle()

    var country by remember { mutableStateOf("Ghana") }
    var category by remember { mutableStateOf("Video Editing") }
    var customKeyword by remember { mutableStateOf("") }
    var searchSource by remember { mutableStateOf("Google") }
    var showAddDialog by remember { mutableStateOf(false) }

    val builtQuery = remember(country, category, customKeyword) {
        val base = if (customKeyword.isNotBlank()) customKeyword else "need $category OR looking for $category"
        val loc = if (country == "All Africa") "Africa" else country
        "$base $loc"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Africa Lead Finder",
            subtitle = "Find clients needing video, websites & design across Africa"
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(cornerRadius = 22.dp) {
                    Text("Live Opportunity Search", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Country / Region", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AfricaMarkets.countries.forEach { c ->
                            FilterChip(selected = country == c, onClick = { country = c }, label = { Text(c) })
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Service Needed", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AfricaMarkets.serviceCategories.forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customKeyword,
                        onValueChange = { customKeyword = it },
                        label = { Text("Optional keyword (e.g. church, wedding, brand)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Search On Platform", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Google", "X (Twitter)", "TikTok", "Facebook", "YouTube", "LinkedIn").forEach { src ->
                            FilterChip(selected = searchSource == src, onClick = { searchSource = src }, label = { Text(src) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Query: \"$builtQuery\"", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.socialBridge.openWebSearch(builtQuery, searchSource) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("africa_search_web"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Explore on $searchSource")
                        }
                        OutlinedButton(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.height(48.dp).testTag("africa_add_lead"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save Lead")
                        }
                    }
                }
            }

            item { SectionHeading("Saved Client Opportunities (${leads.size})") }
            if (leads.isEmpty()) {
                item {
                    GlassCard(cornerRadius = 20.dp) {
                        Text(
                            "Tap 'Explore' to search real posts across Africa, then save promising leads here to track outreach and pitch your video or website services.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(leads, key = { it.id }) { lead ->
                    GlassCard(cornerRadius = 20.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lead.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${lead.country} • ${lead.category} • ${lead.sourcePlatform}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            StatusPill(lead.status, granted = lead.status == "WON" || lead.status == "CONTACTED")
                        }
                        if (lead.urlOrContact.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Contact: ${lead.urlOrContact}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (lead.notes.isNotBlank()) {
                            Text(lead.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf("NEW", "CONTACTED", "WON").forEach { st ->
                                FilterChip(
                                    selected = lead.status == st,
                                    onClick = { viewModel.updateLeadStatus(lead.id, st) },
                                    label = { Text(st) }
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = {
                                onPitchInComposer("Hi ${lead.title}! We create high-converting ${lead.category.lowercase()} tailored for ${lead.country}. Let's build your next viral video or website.")
                            }) {
                                Icon(Icons.Rounded.Send, contentDescription = "Create pitch post", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { viewModel.deleteLead(lead.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete lead")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var contact by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Save Client Lead") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Business / Client Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("URL / WhatsApp / Handle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Project notes") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveLead(title, country, category, searchSource, contact, notes)
                    showAddDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}
