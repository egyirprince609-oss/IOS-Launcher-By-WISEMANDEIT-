package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLayoutMode
import com.example.ui.AfriPostViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeading
import com.example.ui.components.SettingToggleRow
import com.example.ui.components.StatusPill

@Composable
fun SettingsBillingScreen(
    viewModel: AfriPostViewModel
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var brandTag by remember(settings.defaultBrandTag) { mutableStateOf(settings.defaultBrandTag) }
    var businessName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Settings & Premium",
            subtitle = "Desktop adaptive layout, appearance & MoMo merchant setup"
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionHeading("Screen & Desktop Layout") }
            item {
                GlassCard(cornerRadius = 22.dp) {
                    Text("Adaptive Layout Mode", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Switch seamlessly between compact Phone view and wide Tablet / Desktop rail view.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    AppLayoutMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.layoutMode == mode,
                            onClick = { viewModel.setLayoutMode(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    SettingToggleRow("Dark Studio Theme", "Obsidian Midnight interface optimized for color grading", settings.darkTheme, viewModel::setDarkTheme)
                }
            }

            item { SectionHeading("Brand Defaults") }
            item {
                GlassCard(cornerRadius = 22.dp) {
                    OutlinedTextField(
                        value = brandTag,
                        onValueChange = { brandTag = it },
                        label = { Text("Default Brand Hashtag") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    SettingToggleRow("Auto-Append Brand Hashtag", "Add hashtag automatically when sharing posts", settings.autoAppendHashtag, viewModel::setAutoHashtag)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.setBrandTag(brandTag)
                            viewModel.showMessage("Brand defaults saved.")
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Save Brand Settings") }
                }
            }

            item { SectionHeading("Premium & Mobile Money (Ghana)") }
            item {
                GlassCard(cornerRadius = 22.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Desktop & Pro Suite", style = MaterialTheme.typography.titleMedium)
                        StatusPill(
                            label = if (settings.premiumDesktopUnlocked) "VERIFIED PRO" else "MERCHANT SETUP",
                            granted = settings.premiumDesktopUnlocked
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    DisclosureNoticeCard(
                        "Security Notice: For your protection, we never hardcode a personal Mobile Money number inside an APK or unlock paid features from screenshots. Connect a verified Ghanaian MoMo merchant gateway (e.g., Paystack or Hubtel) or Google Play Billing with server-side webhook verification."
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text("Registered Business / Merchant Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (businessName.isNotBlank()) {
                                viewModel.logMerchantPaymentSetupRequest(businessName)
                                businessName = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_merchant_request"),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Log Verified Merchant Setup") }
                    if (settings.pendingBillingNote.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(settings.pendingBillingNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
