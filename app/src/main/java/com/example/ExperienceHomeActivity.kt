package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.ExperiencePreferences
import com.example.data.model.PresetCatalog
import com.example.system.LaunchableAppInfo
import com.example.ui.theme.MyApplicationTheme

class ExperienceHomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ExperienceApplication).container
        setContent {
            val prefs by container.settingsDataStore.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = ExperiencePreferences())
            var apps by remember { mutableStateOf<List<LaunchableAppInfo>>(emptyList()) }
            var query by remember { mutableStateOf("") }

            LaunchedEffect(Unit) {
                apps = container.installedAppsRepository.getLaunchableApps()
            }

            val filtered = remember(apps, query) {
                if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
            }
            val theme = PresetCatalog.findHomeTheme(prefs.homeThemeId)
            val wallpaperModel: Any = when {
                prefs.selectedWallpaperUri.isNotBlank() -> Uri.parse(prefs.selectedWallpaperUri)
                prefs.selectedBuiltInWallpaper == "aurora" -> R.drawable.img_wallpaper_aurora_1798601325821
                prefs.selectedBuiltInWallpaper == "titanium" -> R.drawable.img_wallpaper_titanium_1798601328229
                else -> R.drawable.img_splash_hero_1798601313929
            }

            MyApplicationTheme(themeMode = prefs.themeMode, accentOverride = theme.accentColor) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = wallpaperModel,
                        contentDescription = "Launcher wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0x55000000), Color(0x88000000))))
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = { Text("Search apps", color = Color.White.copy(alpha = 0.72f)) },
                                singleLine = true,
                                shape = RoundedCornerShape(22.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0x66000000),
                                    unfocusedContainerColor = Color(0x44000000),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = theme.accentColor,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.28f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { finish() }) {
                                Icon(Icons.Rounded.Tune, contentDescription = "Open Experience Engine", tint = Color.White)
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(prefs.homeGridColumns),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filtered, key = { it.packageName }) { app ->
                                LauncherIconItem(
                                    app = app,
                                    iconSizeDp = prefs.homeIconSizeDp,
                                    showLabel = prefs.homeShowLabels,
                                    cornerDp = theme.cornerDp.coerceAtMost(20),
                                    onClick = { container.installedAppsRepository.launchApp(app.packageName) }
                                )
                            }
                        }

                        // Frosted iOS-inspired Dock
                        if (apps.isNotEmpty()) {
                            val dockApps = apps.take(4)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(30.dp))
                                    .background(theme.surfaceColor.copy(alpha = 0.72f))
                                    .border(1.dp, theme.borderColor, RoundedCornerShape(30.dp))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                dockApps.forEach { app ->
                                    LauncherIconItem(
                                        app = app,
                                        iconSizeDp = 50,
                                        showLabel = false,
                                        cornerDp = 16,
                                        onClick = { container.installedAppsRepository.launchApp(app.packageName) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LauncherIconItem(
    app: LaunchableAppInfo,
    iconSizeDp: Int,
    showLabel: Boolean,
    cornerDp: Int,
    onClick: () -> Unit
) {
    val bmp = remember(app.packageName) { iconToBitmap(app.icon) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = app.label,
                modifier = Modifier.size(iconSizeDp.dp).clip(RoundedCornerShape(cornerDp.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(iconSizeDp.dp)
                    .clip(RoundedCornerShape(cornerDp.dp))
                    .background(Color(0x55FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = Color.White)
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun iconToBitmap(drawable: Drawable?): ImageBitmap? {
    drawable ?: return null
    return runCatching {
        val w = drawable.intrinsicWidth.coerceIn(48, 128)
        val h = drawable.intrinsicHeight.coerceIn(48, 128)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    }.getOrNull()
}
