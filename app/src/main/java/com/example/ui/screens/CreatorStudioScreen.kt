package com.example.ui.screens

import android.content.ContentValues
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.AfricaMarkets
import com.example.data.model.PhotoFilter
import com.example.data.model.StudioAspect
import com.example.social.MediaExporter
import com.example.social.VideoClipMeta
import com.example.ui.AfriPostViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.theme.AfriGold

@Composable
fun CreatorStudioScreen(
    viewModel: AfriPostViewModel,
    onGoToPost: () -> Unit
) {
    val context = LocalContext.current
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    var activeTab by remember { mutableIntStateOf(0) } // 0=Graphic & Photo Lab, 1=Video Editor, 2=Saved Drafts

    // Graphic / Photo Lab state
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var aspect by remember { mutableStateOf(StudioAspect.SQUARE) }
    var filter by remember { mutableStateOf(PhotoFilter.ORIGINAL) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var paletteIndex by remember { mutableIntStateOf(0) }
    var headlineText by remember { mutableStateOf("Your Brand, Across Africa") }
    var badgeText by remember { mutableStateOf("NEW DROP") }
    var lightText by remember { mutableStateOf(true) }

    // Video Editor state
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var videoMeta by remember { mutableStateOf(VideoClipMeta()) }
    var videoFilter by remember { mutableStateOf(PhotoFilter.ORIGINAL) }
    var videoOverlay by remember { mutableStateOf("") }
    var videoSpeed by remember { mutableFloatStateOf(1f) }
    var trimRange by remember { mutableStateOf(0f..1f) }

    // Zero-permission pickers
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedImageUri = uri
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedVideoUri = uri
    }
    // Zero-permission camera photo shoot helper
    val cameraCapture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "PhotoShoot_${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AfriPostStudio")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                selectedImageUri = uri
                viewModel.showMessage("Photo Shoot captured into Photo Lab!")
            }
        }
    }

    LaunchedEffect(selectedVideoUri) {
        selectedVideoUri?.let { videoMeta = viewModel.inspectVideo(it) }
    }

    val (bgStartHex, bgEndHex) = AfricaMarkets.studioBgPalettes[paletteIndex]
    val liveMatrix = remember(filter, brightness, contrast, saturation) {
        ColorMatrix(MediaExporter.buildColorMatrix(filter, brightness, contrast, saturation).array)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Creator Studio",
            subtitle = "Graphic Design • Photo Lab • Photo Shoot • Video Editor"
        )
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Photo & Design") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Video Editor") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Projects (${projects.size})") })
        }

        when (activeTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Live Artboard Canvas Preview
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(aspect.ratio.coerceIn(0.62f, 1.8f))
                                .clip(RoundedCornerShape(24.dp))
                                .background(Brush.linearGradient(listOf(Color(bgStartHex), Color(bgEndHex))))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                        ) {
                            if (selectedImageUri != null) {
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Photo lab canvas",
                                    contentScale = ContentScale.Crop,
                                    colorFilter = ColorFilter.colorMatrix(liveMatrix),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (headlineText.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color.Transparent, Color(0xCC070B16))
                                            )
                                        )
                                )
                            }
                            if (badgeText != "NONE") {
                                Surface(
                                    modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                                    color = AfriGold,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF0A1020),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            if (headlineText.isNotBlank()) {
                                Text(
                                    text = headlineText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (lightText) Color.White else Color(0xFF0F172A),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(18.dp)
                                )
                            }
                        }
                    }

                    // Pick / Photo Shoot actions
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("studio_pick_photo"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pick Photo")
                            }
                            OutlinedButton(
                                onClick = { cameraCapture.launch(null) },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("studio_photo_shoot"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Photo Shoot")
                            }
                        }
                    }

                    // Design Controls
                    item {
                        GlassCard(cornerRadius = 22.dp) {
                            Text("Canvas Ratio & Background", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StudioAspect.entries.forEach { a ->
                                    FilterChip(selected = aspect == a, onClick = { aspect = a }, label = { Text(a.label) })
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AfricaMarkets.studioBgPalettes.forEachIndexed { idx, (s, e) ->
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(Color(s), Color(e))))
                                            .border(
                                                width = if (paletteIndex == idx) 2.5.dp else 1.dp,
                                                color = if (paletteIndex == idx) AfriGold else Color.White.copy(alpha = 0.25f),
                                                shape = CircleShape
                                            )
                                            .clickable { paletteIndex = idx }
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = headlineText,
                                onValueChange = { headlineText = it },
                                label = { Text("Headline / Poster Text") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Promo Badge", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AfricaMarkets.quickBadges.forEach { b ->
                                    FilterChip(selected = badgeText == b, onClick = { badgeText = b }, label = { Text(b) })
                                }
                                FilterChip(
                                    selected = lightText,
                                    onClick = { lightText = !lightText },
                                    label = { Text(if (lightText) "White Text" else "Dark Text") }
                                )
                            }
                        }
                    }

                    // Photo Lab Filters & Sliders
                    item {
                        GlassCard(cornerRadius = 22.dp) {
                            Text("Photo Lab Filters", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PhotoFilter.entries.forEach { f ->
                                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f.label) })
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Brightness: ${(brightness * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                            Slider(value = brightness, onValueChange = { brightness = it }, valueRange = -0.5f..0.5f)
                            Text("Contrast: ${String.format(java.util.Locale.getDefault(), "%.2f", contrast)}x", style = MaterialTheme.typography.labelMedium)
                            Slider(value = contrast, onValueChange = { contrast = it }, valueRange = 0.5f..1.8f)
                            Text("Saturation: ${String.format(java.util.Locale.getDefault(), "%.2f", saturation)}x", style = MaterialTheme.typography.labelMedium)
                            Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..2f)
                        }
                    }

                    // Real PNG Export & Send to Composer
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.exportAndSaveGraphic(
                                        selectedImageUri, bgStartHex, bgEndHex, aspect, filter,
                                        brightness, contrast, saturation, headlineText, badgeText,
                                        if (lightText) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#0F172A"),
                                        sendToComposer = false
                                    )
                                },
                                modifier = Modifier.weight(1f).height(52.dp).testTag("studio_export_png"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save PNG")
                            }
                            Button(
                                onClick = {
                                    viewModel.exportAndSaveGraphic(
                                        selectedImageUri, bgStartHex, bgEndHex, aspect, filter,
                                        brightness, contrast, saturation, headlineText, badgeText,
                                        if (lightText) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#0F172A"),
                                        sendToComposer = true
                                    )
                                    onGoToPost()
                                },
                                modifier = Modifier.weight(1f).height(52.dp).testTag("studio_export_and_post"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export & Post")
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("studio_pick_video"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (selectedVideoUri == null) "Select Video from Gallery" else "Replace Video Clip")
                        }
                    }

                    if (selectedVideoUri != null) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color.Black)
                            ) {
                                AndroidView(
                                    factory = { ctx ->
                                        VideoView(ctx).apply {
                                            val controller = MediaController(ctx)
                                            controller.setAnchorView(this)
                                            setMediaController(controller)
                                            setVideoURI(selectedVideoUri)
                                            setOnPreparedListener { mp ->
                                                mp.isLooping = true
                                                start()
                                            }
                                        }
                                    },
                                    update = { vv -> vv.setVideoURI(selectedVideoUri) },
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (videoOverlay.isNotBlank()) {
                                    Text(
                                        text = videoOverlay,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(16.dp)
                                            .background(Color(0x99000000), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        item {
                            GlassCard(cornerRadius = 22.dp) {
                                Text("Video Details & Timeline Trim", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "${videoMeta.width}×${videoMeta.height} • ${MediaExporter.formatDuration(videoMeta.durationMs)} • ${videoMeta.mimeType}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(10.dp))
                                val startMs = (trimRange.start * videoMeta.durationMs).toLong()
                                val endMs = (trimRange.endInclusive * videoMeta.durationMs).toLong()
                                Text(
                                    "Trim Range: ${MediaExporter.formatDuration(startMs)} → ${MediaExporter.formatDuration(endMs)}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                RangeSlider(value = trimRange, onValueChange = { trimRange = it })

                                Text("Color Grade Preset", style = MaterialTheme.typography.labelLarge)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PhotoFilter.entries.forEach { f ->
                                        FilterChip(selected = videoFilter == f, onClick = { videoFilter = f }, label = { Text(f.label) })
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("Speed Target: ${videoSpeed}x", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(0.5f, 1f, 1.25f, 1.5f, 2f).forEach { sp ->
                                        FilterChip(selected = videoSpeed == sp, onClick = { videoSpeed = sp }, label = { Text("${sp}x") })
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = videoOverlay,
                                    onValueChange = { videoOverlay = it },
                                    label = { Text("Caption / Lower-Third Overlay") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(12.dp))
                                val trimSummary = "${MediaExporter.formatDuration(startMs)}-${MediaExporter.formatDuration(endMs)} @ ${videoSpeed}x"
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.saveVideoProject(
                                                name = videoOverlay.ifBlank { "Video Clip" },
                                                videoUri = selectedVideoUri!!,
                                                filter = videoFilter,
                                                overlayText = videoOverlay,
                                                trimSummary = trimSummary,
                                                sendToComposer = false
                                            )
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Save Draft")
                                    }
                                    Button(
                                        onClick = {
                                            viewModel.saveVideoProject(
                                                name = videoOverlay.ifBlank { "Video Clip" },
                                                videoUri = selectedVideoUri!!,
                                                filter = videoFilter,
                                                overlayText = videoOverlay,
                                                trimSummary = trimSummary,
                                                sendToComposer = true
                                            )
                                            onGoToPost()
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Share Video")
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            GlassCard(cornerRadius = 22.dp) {
                                Text(
                                    "Pick a video using Android's zero-permission Photo Picker to preview playback, inspect real resolution/duration, mark trim points, choose color grade & speed presets, and launch directly into TikTok, Facebook, WhatsApp, or X.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (projects.isEmpty()) {
                        item {
                            GlassCard(cornerRadius = 22.dp) {
                                Text("No saved designs or video drafts yet. Export a graphic or save a video edit to see it here.")
                            }
                        }
                    } else {
                        items(projects, key = { it.id }) { proj ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (proj.projectType == "GRAPHIC" && proj.mediaUri.isNotBlank()) {
                                        AsyncImage(
                                            model = Uri.parse(proj.mediaUri),
                                            contentDescription = proj.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(proj.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${proj.projectType} • ${proj.aspectLabel} • ${proj.filterLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (proj.trimSummary.isNotBlank()) {
                                            Text(proj.trimSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    if (proj.mediaUri.isNotBlank()) {
                                        IconButton(onClick = {
                                            viewModel.sendMediaToComposer(
                                                Uri.parse(proj.mediaUri),
                                                if (proj.projectType == "VIDEO") "VIDEO" else "IMAGE",
                                                proj.overlayText
                                            )
                                            onGoToPost()
                                        }) {
                                            Icon(Icons.Rounded.Send, contentDescription = "Send to Composer", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteProject(proj.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete project")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
