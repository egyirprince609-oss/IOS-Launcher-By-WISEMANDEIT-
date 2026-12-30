package com.example.system

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.ExperienceApplication
import com.example.data.local.NotificationEntity
import com.example.data.model.FeatureTier
import com.example.data.model.PresetCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ExperienceNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        val notification = sbn ?: return
        if (notification.packageName == packageName) return
        if (notification.isOngoing) return

        val app = application as? ExperienceApplication ?: return
        val container = app.container

        serviceScope.launch {
            val prefs = container.settingsDataStore.preferencesFlow.first()
            val rule = container.database.appNotificationRuleDao().getRule(notification.packageName)

            val extras = notification.notification.extras
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()

            val appName = runCatching {
                val appInfo = packageManager.getApplicationInfo(notification.packageName, 0)
                packageManager.getApplicationLabel(appInfo).toString()
            }.getOrDefault(notification.packageName)

            val category = notification.notification.category ?: "general"

            // Store on-device in Room (respecting user retention policy)
            val entity = NotificationEntity(
                key = notification.key,
                packageName = notification.packageName,
                appName = appName,
                title = title.ifBlank { appName },
                text = text,
                category = category,
                postTime = notification.postTime,
                isDismissed = false
            )
            container.database.notificationDao().upsertNotification(entity)

            val cutoff = System.currentTimeMillis() - (prefs.historyRetentionDays.coerceAtLeast(1) * 86_400_000L)
            container.database.notificationDao().pruneOlderThan(cutoff)

            // Show floating banner ONLY if enabled, permitted by app rule, and overlay permission granted
            val allowBanner = prefs.popupEnabled && (rule?.bannersEnabled != false)
            if (allowBanner && container.permissionManager.isOverlayGranted()) {
                val selected = PresetCatalog.findNotificationPopup(prefs.popupPresetId)
                val effectivePreset = if (!selected.isPremium || prefs.entitlementTier != FeatureTier.FREE) {
                    selected
                } else {
                    PresetCatalog.notificationPopupStyles.first()
                }
                val allowPreview = prefs.popupShowPreviews && (rule?.showMessagePreview != false)
                container.overlayManager.showBanner(
                    preset = effectivePreset,
                    position = prefs.popupPosition,
                    appName = appName,
                    title = title,
                    body = text,
                    targetPackage = notification.packageName,
                    durationSeconds = prefs.popupDurationSec,
                    hapticsEnabled = prefs.popupHapticsEnabled,
                    showPreview = allowPreview
                )
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        val notification = sbn ?: return
        val app = application as? ExperienceApplication ?: return
        serviceScope.launch {
            app.container.database.notificationDao().dismissByKey(notification.key)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
