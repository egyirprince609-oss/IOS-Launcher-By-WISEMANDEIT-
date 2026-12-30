package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PresetCatalog
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PresetGridCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeading
import com.example.ui.components.SettingToggleRow
import kotlin.math.roundToInt

@Composable
fun HomeIndicatorScreen(
    viewModel: ExperienceViewModel,
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenSwitcher: () -> Unit,
    onOpenStore: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    var previewPreset by remember(prefs.indicatorPresetId) {
        mutableStateOf(PresetCatalog.findHomeIndicator(prefs.indicatorPresetId))
    }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var lastGesture by remember { mutableStateOf("Try swiping up, holding, or left/right on the pill") }

    val isUnlocked = viewModel.isUnlocked(previewPreset.tier)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Home Indicator",
            subtitle = "Interactive gesture pill • 15 visual styles",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Interactive gesture playground
            item {
                GlassCard(cornerRadius = 26.dp) {
                    Text("Live Gesture Preview Stage", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = lastGesture,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(128.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceContainerLow,
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                )
                            )
                            .pointerInput(prefs.indicatorHaptics) {
                                detectDragGestures(
                                    onDragEnd = {
                                        when {
                                            dragY < -75f -> {
                                                if (prefs.indicatorHaptics) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                lastGesture = "Swipe up detected — opening App Switcher"
                                                onOpenSwitcher()
                                            }
                                            dragY < -35f -> {
                                                if (prefs.indicatorHaptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                lastGesture = "Quick swipe up — returning Home"
                                                onOpenHome()
                                            }
                                            dragX > 65f -> {
                                                if (prefs.indicatorHaptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                lastGesture = "Swipe right gesture registered"
                                            }
                                            dragX < -65f -> {
                                                if (prefs.indicatorHaptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                lastGesture = "Swipe left gesture registered"
                                            }
                                        }
                                        dragX = 0f
                                        dragY = 0f
                                    },
                                    onDragCancel = { dragX = 0f; dragY = 0f }
                                ) { change, dragAmount ->
                                    change.consume()
                                    dragX = (dragX + dragAmount.x).coerceIn(-120f, 120f)
                                    dragY = (dragY + dragAmount.y).coerceIn(-120f, 20f)
                                }
                            },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 18.dp)
                        ) {
                            Text(
                                "Swipe Up • Swipe Hold • Horizontal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(dragX.roundToInt() / 3, dragY.roundToInt() / 3) }
                                    .width(prefs.indicatorWidthDp.dp)
                                    .height(prefs.indicatorHeightDp.dp)
                                    .alpha(prefs.indicatorOpacity)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(previewPreset.surfaceColor, previewPreset.surfaceAltColor)
                                        )
                                    )
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                if (isUnlocked) {
                                    viewModel.setIndicatorPreset(previewPreset)
                                    viewModel.showMessage("${previewPreset.name} applied.")
                                } else onOpenStore()
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("hi_apply_preset"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (!isUnlocked) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Unlock")
                            } else Text(if (prefs.indicatorPresetId == previewPreset.id) "Active Style" else "Save Style")
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching { context.startActivity(viewModel.permissionManager.systemGestureSettingsIntent()) }
                            },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("System Nav")
                        }
                    }
                }
            }

            // Dimensions & opacity controls
            item {
                GlassCard(cornerRadius = 22.dp) {
                    SettingToggleRow("Show In-App Indicator", "Display customizable pill inside app screens", prefs.indicatorEnabled, viewModel::setIndicatorEnabled)
                    SettingToggleRow("Haptic Feedback", "Pulse on swipe navigation actions", prefs.indicatorHaptics, viewModel::setIndicatorHaptics)

                    Spacer(Modifier.height(8.dp))
                    Text("Width: ${prefs.indicatorWidthDp} dp", style = MaterialTheme.typography.labelLarge)
                    Slider(value = prefs.indicatorWidthDp.toFloat(), onValueChange = { viewModel.setIndicatorWidth(it.toInt()) }, valueRange = 80f..220f)

                    Text("Height: ${prefs.indicatorHeightDp} dp", style = MaterialTheme.typography.labelLarge)
                    Slider(value = prefs.indicatorHeightDp.toFloat(), onValueChange = { viewModel.setIndicatorHeight(it.toInt()) }, valueRange = 3f..10f, steps = 6)

                    Text("Opacity: ${(prefs.indicatorOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                    Slider(value = prefs.indicatorOpacity, onValueChange = viewModel::setIndicatorOpacity, valueRange = 0.25f..1.0f)
                }
            }

            item {
                DisclosureNoticeCard(
                    "Ordinary Android apps cannot globally hijack the system gesture bar. Use the System Nav button above to enable Android's built-in gesture navigation alongside our in-app indicator."
                )
            }

            item { SectionHeading("15 Indicator Styles (5 Free • 10 Premium)") }
            items(PresetCatalog.homeIndicatorStyles.chunked(2).size) { idx ->
                val pair = PresetCatalog.homeIndicatorStyles.chunked(2)[idx]
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { preset ->
                        PresetGridCard(
                            preset = preset,
                            selected = previewPreset.id == preset.id,
                            isUnlocked = viewModel.isUnlocked(preset.tier),
                            onPreview = { previewPreset = preset },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
