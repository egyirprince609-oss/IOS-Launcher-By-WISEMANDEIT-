package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PresetCatalog
import com.example.data.model.StorePlan
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.components.TierBadge
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.TitaniumGold

@Composable
fun PremiumStoreScreen(
    viewModel: ExperienceViewModel,
    onOpenPricingResearch: () -> Unit,
    onOpenEditions: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val purchases by viewModel.purchaseRecords.collectAsStateWithLifecycle()
    var checkoutPlan by remember { mutableStateOf<StorePlan?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Premium Store",
            subtitle = "Transparent GHS pricing & verified billing architecture"
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Current membership card
            item {
                GlassCard(
                    cornerRadius = 24.dp,
                    borderColor = TitaniumGold.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = TitaniumGold, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Current Membership", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "All 5 free presets per engine active",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TierBadge(prefs.entitlementTier)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.restorePurchasesCheck() },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("store_restore_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore")
                        }
                        OutlinedButton(
                            onClick = onOpenPricingResearch,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("store_pricing_research"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("GHS Economics")
                        }
                    }
                }
            }

            item {
                DisclosureNoticeCard(
                    "Security Guarantee: No payment secrets exist inside this APK. Entitlements only unlock after verified Google Play Billing or merchant-verified Ghanaian Mobile Money webhook confirmation. Requesting checkout logs a pending record without charging you."
                )
            }

            item {
                SectionHeading(
                    title = "Experience Plans (GHS)",
                    trailing = "15 Editions",
                    onTrailingClick = onOpenEditions
                )
            }

            items(PresetCatalog.experiencePlans, key = { it.id }) { plan ->
                PlanCard(plan = plan) { checkoutPlan = plan }
            }

            item { SectionHeading("Optional Cloud Storage Plans") }
            items(PresetCatalog.cloudStoragePlans, key = { it.id }) { plan ->
                PlanCard(plan = plan) { checkoutPlan = plan }
            }

            item { SectionHeading("Transaction & Verification Log (${purchases.size})") }
            if (purchases.isEmpty()) {
                item {
                    GlassCard(cornerRadius = 18.dp) {
                        Text(
                            "No transaction requests recorded yet. Preview any locked preset across the app freely before purchasing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(purchases, key = { it.idempotencyKey }) { rec ->
                    GlassCard(cornerRadius = 18.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.planTitle, style = MaterialTheme.typography.titleMedium)
                                Text("${rec.amountGhs} • ${rec.provider}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(rec.idempotencyKey, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            StatusPill(
                                label = rec.verificationStatus.replace("_", " "),
                                granted = rec.verificationStatus == "VERIFIED"
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(rec.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    checkoutPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { checkoutPlan = null },
            icon = { Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Initiate Verified Checkout") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${plan.title} — ${plan.priceGhs} (${plan.usdApprox})", style = MaterialTheme.typography.titleMedium)
                    Text(plan.providerNote, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Because no live billing backend is connected in this build, selecting a provider logs an idempotent PENDING_SERVER_VERIFICATION request and does NOT charge you or fake a successful payment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.initiateCheckoutRequest(plan, "Google Play Billing")
                        checkoutPlan = null
                    }
                ) {
                    Text("Log Play Billing")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.initiateCheckoutRequest(plan, "Paystack Ghana MoMo")
                        checkoutPlan = null
                    }
                ) {
                    Text("Log MoMo Merchant")
                }
            }
        )
    }
}

@Composable
private fun PlanCard(plan: StorePlan, onSelect: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("plan_${plan.id}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (plan.badge != null) {
                        Text(
                            plan.badge.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(plan.title, style = MaterialTheme.typography.titleLarge)
                    Text(plan.billingLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(plan.priceGhs, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    Text(plan.usdApprox, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            plan.highlights.forEach { item ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = EmeraldOk, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                    Text(item, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(plan.valueNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onSelect,
                enabled = plan.id != "cloud_saf_local",
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (plan.id == "cloud_saf_local") "Included Free via SAF" else "Request Verified Checkout")
            }
        }
    }
}
