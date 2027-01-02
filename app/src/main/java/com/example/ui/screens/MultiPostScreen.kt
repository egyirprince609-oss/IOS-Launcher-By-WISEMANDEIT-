package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.SocialPlatform
import com.example.ui.AfriPostViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.StatusPill

@Composable
fun MultiPostScreen(
    viewModel: AfriPostViewModel
) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val composerUri by viewModel.composerMediaUri.collectAsStateWithLifecycle()
    val composerType by viewModel.composerMediaType.collectAsStateWithLifecycle()
    val composerCaption by viewModel.composerCaption.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Composer, 1 = Connected Platforms
    var title by remember { mutableStateOf("") }
    var caption by remember(composerCaption) { mutableStateOf(composerCaption) }
    val selectedPlatforms = remember {
        mutableStateListOf(
            SocialPlatform.FACEBOOK,
            SocialPlatform.TIKTOK,
            SocialPlatform.WHATSAPP,
            SocialPlatform.TWITTER_X
        )
    }
    var connectingPlatform by remember { mutableStateOf<SocialPlatform?>(null) }
    var handleInput by remember { mutableStateOf("") }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val isVideo = uri.toString().contains("video", ignoreCase = true)
            viewModel.updateComposerDraft(caption, uri.toString(), if (isVideo) "VIDEO" else "IMAGE")
        }
    }

    val accountsMap = remember(accounts) { accounts.associateBy { it.platformId } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Post & Connect",
            subtitle = "Write once & share to Facebook, TikTok, WhatsApp, X & more"
        )
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Create Post") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Accounts (${accounts.size})") })
        }

        if (activeTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    DisclosureNoticeCard(
                        "Android requires official OAuth API approvals from Meta, TikTok, WhatsApp Business & X for silent background auto-posting. Here, your post is saved to Analytics and sent instantly with your caption copied to clipboard via each installed app or the universal Share Sheet."
                    )
                }

                item {
                    GlassCard(cornerRadius = 22.dp) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Campaign / Video Title (for Analytics)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = caption,
                            onValueChange = {
                                caption = it
                                viewModel.updateComposerDraft(it, composerUri, composerType)
                            },
                            label = { Text("Write your post caption, offer & hashtags…") },
                            minLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("post_caption_input")
                        )

                        Spacer(Modifier.height(12.dp))
                        if (composerUri.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AsyncImage(
                                    model = Uri.parse(composerUri),
                                    contentDescription = "Attached post media",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Attached $composerType", style = MaterialTheme.typography.labelLarge)
                                    Text("Ready to send to selected platforms", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { viewModel.clearComposerMedia() }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove media")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }

                        OutlinedButton(
                            onClick = {
                                mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (composerUri.isBlank()) "Attach Photo or Video" else "Replace Media")
                        }
                    }
                }

                item {
                    GlassCard(cornerRadius = 22.dp) {
                        Text("Target Platforms (${selectedPlatforms.size} selected)", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SocialPlatform.entries.forEach { platform ->
                                val selected = platform in selectedPlatforms
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        if (selected) selectedPlatforms.remove(platform)
                                        else selectedPlatforms.add(platform)
                                    },
                                    label = { Text(platform.displayName) }
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                viewModel.publishAndShareToPlatforms(
                                    title = title,
                                    caption = caption,
                                    mediaUriString = composerUri,
                                    mediaType = composerType,
                                    selectedPlatforms = selectedPlatforms.toList(),
                                    launchChooserNow = true
                                )
                            },
                            enabled = caption.isNotBlank() || composerUri.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("post_share_all"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save & Share to All Platforms")
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("Direct 1-Tap App Dispatch", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        selectedPlatforms.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                pair.forEach { platform ->
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.socialBridge.shareToPlatform(
                                                platform = platform,
                                                caption = caption,
                                                mediaUri = composerUri.takeIf { it.isNotBlank() }?.let { Uri.parse(it) },
                                                mediaType = composerType
                                            )
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(15.dp), tint = platform.accentColor)
                                        Spacer(Modifier.width(6.dp))
                                        Text(platform.shortName)
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(SocialPlatform.entries, key = { it.id }) { platform ->
                    val linked = accountsMap[platform.id]
                    val installed = viewModel.socialBridge.isInstalled(platform)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(0.9.dp, if (linked != null) platform.accentColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(platform.displayName, style = MaterialTheme.typography.titleMedium, color = platform.accentColor)
                                    Text(
                                        if (linked != null) "Handle: ${linked.handle}" else if (installed) "App detected on device" else "Available via web / share sheet",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    label = if (linked != null) "LINKED" else if (installed) "INSTALLED" else "WEB",
                                    granted = linked != null || installed
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(platform.apiNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        handleInput = linked?.handle.orEmpty()
                                        connectingPlatform = platform
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (linked != null) "Update" else "Connect Profile")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.socialBridge.openPlatformWebOrApp(platform) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Open")
                                }
                                if (linked != null) {
                                    TextButton(onClick = { viewModel.disconnectAccount(platform) }) {
                                        Text("Remove", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    connectingPlatform?.let { platform ->
        AlertDialog(
            onDismissRequest = { connectingPlatform = null },
            title = { Text("Link ${platform.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Save your ${platform.displayName} business handle/page locally for campaign tracking & quick dispatch. Official silent API posting requires a registered developer OAuth backend.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = handleInput,
                        onValueChange = { handleInput = it },
                        label = { Text("Page / @Username / Phone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveAccount(platform, handleInput, true)
                    connectingPlatform = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { connectingPlatform = null }) { Text("Cancel") }
            }
        )
    }
}
