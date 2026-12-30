package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader

@Composable
fun HelpCenterScreen(onBack: () -> Unit) {
    val topics = listOf(
        "What does each feature do?" to "Notification Pop-up styles incoming alerts as floating banners; Notification Center provides an organized on-device inbox; Home Indicator gives an interactive gesture pill inside the app; App Switcher displays recent launchable apps via UsageStatsManager; Home Screen offers an optional launcher; Storage Manager analyzes real StatFs capacity and SAF folders.",
        "Why are special permissions required?" to "Notification Access lets our NotificationListenerService read alerts locally; Display Over Other Apps lets floating banners appear above apps; Usage Access lets UsageStatsManager populate the App Switcher. Every permission is optional and controlled inside Android Settings.",
        "Why doesn't this replace the system notification shade?" to "Android prevents ordinary third-party apps from replacing System UI components like the notification shade or Recents overview. Instead, we provide fast launcher shortcuts, an in-app screen, and a Quick Settings Tile.",
        "How do I switch back from the optional launcher?" to "Open Android Settings > Apps > Default apps > Home app and choose your previous launcher anytime.",
        "How do I safely clean storage?" to "Use the Storage tab to scan a folder with Android's Storage Access Framework. Exact SHA-256 duplicates are flagged, and nothing is deleted without your explicit confirmation dialog.",
        "How do purchases & subscriptions work?" to "Free editions include 5 presets per feature (30 total) and 5 Experience Editions. Pro/Ultimate pricing is proposed in Ghanaian cedis (GHS). Entitlements only activate after server-side or Google Play Billing verification — never from screenshots or unverified messages.",
        "Troubleshooting missing banners" to "Check that Notification Access and Display Over Other Apps are both marked GRANTED in the Permissions Dashboard, verify battery optimization isn't pausing background listener delivery on your device brand, and ensure per-app banner toggles are enabled."
    )
    InfoListScaffold("Help & Support Center", "Guides, permissions & troubleshooting", topics, onBack)
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    val topics = listOf(
        "On-Device Processing by Default" to "Notifications received through NotificationListenerService are processed and stored locally on your device inside Room SQLite. They are retained only according to your chosen history retention days (default 7 days) and are never silently uploaded.",
        "Minimal Permissions Policy" to "We do NOT request broad media/storage permissions (READ_EXTERNAL_STORAGE, READ_MEDIA_IMAGES) or QUERY_ALL_PACKAGES. Media selection uses Android Photo Picker; folder analysis uses Storage Access Framework; launchable apps use a narrow <queries> intent filter.",
        "Sensitive Usage Statistics" to "UsageStatsManager records are read strictly on-device to display your recently used launchable apps in the App Switcher. We do not force-stop apps or transmit usage telemetry.",
        "No Hardcoded Payment Keys" to "No private API keys or merchant secrets are embedded in the APK. Real billing verification requires HTTPS communication with a verified backend or Google Play Billing.",
        "Data Control & Deletion" to "You can revoke any permission in Android Settings anytime or tap 'Delete All Local App Data' inside Settings to erase Room history, folders, logs, and DataStore preferences immediately."
    )
    InfoListScaffold("Privacy Information", "Transparent data & permission disclosures", topics, onBack)
}

@Composable
fun TermsScreen(onBack: () -> Unit) {
    val topics = listOf(
        "Independent Android Application" to "iOS Experience Engine is an independent Android customization experience inspired by modern mobile aesthetics. It is not affiliated with, endorsed by, or representing Apple Inc., and does not include proprietary logos, firmware, or exclusive hardware features.",
        "Platform Limitations" to "All features operate strictly within supported Android APIs. The app does not expand physical internal storage or RAM, replace System UI shades, clear private caches of other apps, or bypass OS security policies.",
        "User Control & Liability" to "File cleanup deletes only documents explicitly chosen and confirmed by you via Android's Storage Access Framework. Backups are only stored remotely when connected to a genuine configured cloud provider.",
        "Purchases & Cancellations" to "Subscriptions offered through Google Play Billing follow Google Play's renewal and cancellation rules. Proposed Mobile Money passes require a verified merchant account controlled by the adult business owner."
    )
    InfoListScaffold("Terms & Conditions", "Usage guidelines & platform disclosures", topics, onBack)
}

@Composable
fun PricingResearchScreen(onBack: () -> Unit) {
    val topics = listOf(
        "Pro Monthly — GHS 25 / month (≈ $1.60)" to "Competitively positioned below many GHS 40–65/mo launcher/theme apps while covering ongoing Android OS compatibility updates, UI packs, and payment processing fees.",
        "Pro Annual — GHS 199 / year (≈ $12.80)" to "Saves 34% vs monthly billing (GHS 16.58/mo equivalent), reduces gateway fee overhead per transaction, and sustains continuous development.",
        "Pro One-Time — GHS 349 (≈ $22.50 once)" to "Priced at ~1.75× annual Pro for users who prefer no subscription while covering on-device feature maintenance.",
        "Ultimate Lifetime — GHS 599 (≈ $38.60 once)" to "Unlocks all 90 visual presets (15 × 6 features) and all 15 Experience Editions. Kept separate from paid cloud storage so one-time fees never subsidize recurring server bills.",
        "Cloud Vault 50 GB — GHS 35/mo & 200 GB — GHS 85/mo" to "Proposed pricing for real provider-backed object storage (e.g., GCS/S3/Drive API). Covers raw storage (~$0.02–0.026/GB-mo), bandwidth egress, payment gateway fees, and FX buffers. Never simulated without real infrastructure.",
        "Secure Payment Architecture" to "1. Initiate checkout with idempotency key -> 2. Official Google Play Billing or merchant-verified Paystack/Hubtel Ghana MoMo SDK -> 3. Server-side webhook verifies signature & amount -> 4. Server signs entitlement -> 5. App refreshes & stores receipt. Never unlock via screenshot or client-side toggle."
    )
    InfoListScaffold("GHS Pricing & Architecture", "Cost rationale & verified billing flow", topics, onBack)
}

@Composable
private fun InfoListScaffold(
    title: String,
    subtitle: String,
    sections: List<Pair<String, String>>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(title = title, subtitle = subtitle, onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            sections.forEach { (heading, body) ->
                item {
                    GlassCard(cornerRadius = 22.dp) {
                        Text(heading, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
