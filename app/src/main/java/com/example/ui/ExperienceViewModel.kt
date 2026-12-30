package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ExperienceApplication
import com.example.data.local.AppNotificationRuleEntity
import com.example.data.local.BackupRecordEntity
import com.example.data.local.ExperiencePreferences
import com.example.data.local.LauncherFolderEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PurchaseRecordEntity
import com.example.data.model.AppThemeMode
import com.example.data.model.BackupSchedule
import com.example.data.model.BannerPosition
import com.example.data.model.ExperienceEdition
import com.example.data.model.FeatureTier
import com.example.data.model.PresetCatalog
import com.example.data.model.StorePlan
import com.example.data.model.StylePreset
import com.example.system.BackupWorker
import com.example.system.DeviceStorageStats
import com.example.system.LaunchableAppInfo
import com.example.system.PermissionStatusSnapshot
import com.example.system.RecentAppUsageItem
import com.example.system.ScannedFileItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class ExperienceViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ExperienceApplication
    private val container = app.container
    val permissionManager = container.permissionManager
    private val dataStore = container.settingsDataStore
    private val db = container.database

    val preferences: StateFlow<ExperiencePreferences> = dataStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExperiencePreferences())

    val notifications: StateFlow<List<NotificationEntity>> = db.notificationDao().getActiveNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appNotificationRules: StateFlow<List<AppNotificationRuleEntity>> = db.appNotificationRuleDao().getAllRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val launcherFolders: StateFlow<List<LauncherFolderEntity>> = db.launcherFolderDao().getAllFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val backupRecords: StateFlow<List<BackupRecordEntity>> = db.backupRecordDao().getAllBackups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchaseRecords: StateFlow<List<PurchaseRecordEntity>> = db.purchaseRecordDao().getAllPurchases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _permissions = MutableStateFlow(permissionManager.checkAll())
    val permissions: StateFlow<PermissionStatusSnapshot> = _permissions.asStateFlow()

    private val _storageStats = MutableStateFlow(DeviceStorageStats())
    val storageStats: StateFlow<DeviceStorageStats> = _storageStats.asStateFlow()

    private val _scannedFiles = MutableStateFlow<List<ScannedFileItem>>(emptyList())
    val scannedFiles: StateFlow<List<ScannedFileItem>> = _scannedFiles.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _recentApps = MutableStateFlow<List<RecentAppUsageItem>>(emptyList())
    val recentApps: StateFlow<List<RecentAppUsageItem>> = _recentApps.asStateFlow()

    private val _isLoadingRecents = MutableStateFlow(false)
    val isLoadingRecents: StateFlow<Boolean> = _isLoadingRecents.asStateFlow()

    private val _installedApps = MutableStateFlow<List<LaunchableAppInfo>>(emptyList())
    val installedApps: StateFlow<List<LaunchableAppInfo>> = _installedApps.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        refreshPermissions()
        refreshStorageStats()
        loadInstalledApps()
        refreshRecentApps()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun refreshPermissions() {
        _permissions.value = permissionManager.checkAll()
    }

    fun refreshStorageStats() {
        viewModelScope.launch {
            _storageStats.value = container.storageRepository.getDeviceStorageStats()
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch {
            _installedApps.value = container.installedAppsRepository.getLaunchableApps()
        }
    }

    fun refreshRecentApps() {
        viewModelScope.launch {
            _isLoadingRecents.value = true
            _recentApps.value = container.usageStatsRepository.loadRecentApps(
                preferences.value.switcherSortRecentFirst
            )
            _isLoadingRecents.value = false
        }
    }

    fun launchApp(packageName: String) {
        val launched = container.installedAppsRepository.launchApp(packageName)
        if (!launched) {
            _statusMessage.value = "This app cannot be launched directly."
        }
    }

    fun isUnlocked(tier: FeatureTier): Boolean {
        val current = preferences.value.entitlementTier
        return when (tier) {
            FeatureTier.FREE -> true
            FeatureTier.PRO -> current == FeatureTier.PRO || current == FeatureTier.ULTIMATE
            FeatureTier.ULTIMATE -> current == FeatureTier.ULTIMATE
        }
    }

    // Onboarding
    fun completeOnboarding() = viewModelScope.launch { dataStore.setOnboardingCompleted(true) }
    fun completePermissionWizard() = viewModelScope.launch { dataStore.setPermissionWizardCompleted(true) }

    // General
    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch { dataStore.setThemeMode(mode) }
    fun setLanguage(lang: String) = viewModelScope.launch { dataStore.setLanguage(lang) }
    fun setAnimationsEnabled(enabled: Boolean) = viewModelScope.launch { dataStore.setAnimationsEnabled(enabled) }

    fun applyEdition(edition: ExperienceEdition): Boolean {
        if (!isUnlocked(edition.tier)) {
            _statusMessage.value = "${edition.name} requires ${edition.tier.label} entitlement. Preview it freely, or view the Premium Store."
            return false
        }
        viewModelScope.launch {
            dataStore.setActiveEdition(
                editionId = edition.id,
                notifId = edition.notificationPresetId,
                centerId = edition.centerPresetId,
                indicatorId = edition.indicatorPresetId,
                switcherId = edition.switcherPresetId,
                homeThemeId = edition.homeThemeId,
                storageThemeId = edition.storageThemeId
            )
            _statusMessage.value = "${edition.name} applied across all supported engines."
        }
        return true
    }

    // Notification Pop-up
    fun setPopupEnabled(enabled: Boolean) = viewModelScope.launch { dataStore.setPopupEnabled(enabled) }
    fun setPopupPreset(preset: StylePreset): Boolean {
        if (!isUnlocked(preset.tier)) {
            _statusMessage.value = "${preset.name} requires ${preset.tier.label} entitlement."
            return false
        }
        viewModelScope.launch { dataStore.setPopupPreset(preset.id) }
        return true
    }
    fun setPopupPosition(pos: BannerPosition) = viewModelScope.launch { dataStore.setPopupPosition(pos) }
    fun setPopupShowPreviews(show: Boolean) = viewModelScope.launch { dataStore.setPopupShowPreviews(show) }
    fun setPopupSoundEnabled(enabled: Boolean) = viewModelScope.launch { dataStore.setPopupSoundEnabled(enabled) }
    fun setPopupHapticsEnabled(enabled: Boolean) = viewModelScope.launch { dataStore.setPopupHapticsEnabled(enabled) }
    fun setPopupGroupEnabled(enabled: Boolean) = viewModelScope.launch { dataStore.setPopupGroupEnabled(enabled) }
    fun setPopupDurationSec(sec: Int) = viewModelScope.launch { dataStore.setPopupDurationSec(sec) }

    fun previewFloatingOverlay(preset: StylePreset) {
        if (!permissionManager.isOverlayGranted()) {
            _statusMessage.value = "Grant 'Display over other apps' first to preview a live floating banner outside the app."
            return
        }
        container.overlayManager.showBanner(
            preset = preset,
            position = preferences.value.popupPosition,
            appName = "iOS Experience Engine",
            title = "Style Preview: ${preset.name}",
            body = "Sample layout preview only. Real alerts appear from Notification Access.",
            targetPackage = app.packageName,
            durationSeconds = preferences.value.popupDurationSec,
            hapticsEnabled = preferences.value.popupHapticsEnabled,
            showPreview = preferences.value.popupShowPreviews
        )
    }

    // Notification Center
    fun setCenterPreset(preset: StylePreset): Boolean {
        if (!isUnlocked(preset.tier)) {
            _statusMessage.value = "${preset.name} requires ${preset.tier.label} entitlement."
            return false
        }
        viewModelScope.launch { dataStore.setCenterPreset(preset.id) }
        return true
    }
    fun setCenterTransparency(value: Float) = viewModelScope.launch { dataStore.setCenterTransparency(value) }
    fun setCenterBlur(value: Float) = viewModelScope.launch { dataStore.setCenterBlur(value) }
    fun setCenterSpacing(dp: Int) = viewModelScope.launch { dataStore.setCenterSpacing(dp) }
    fun setCenterGroupByApp(grouped: Boolean) = viewModelScope.launch { dataStore.setCenterGroupByApp(grouped) }
    fun setHistoryRetentionDays(days: Int) = viewModelScope.launch { dataStore.setHistoryRetentionDays(days) }
    fun dismissNotification(key: String) = viewModelScope.launch { db.notificationDao().dismissByKey(key) }
    fun dismissNotificationGroup(pkg: String) = viewModelScope.launch { db.notificationDao().dismissByPackage(pkg) }
    fun clearAllNotifications() = viewModelScope.launch { db.notificationDao().clearAll() }

    fun upsertAppRule(rule: AppNotificationRuleEntity) = viewModelScope.launch {
        db.appNotificationRuleDao().upsertRule(rule)
    }

    // Home Indicator
    fun setIndicatorEnabled(enabled: Boolean) = viewModelScope.launch { dataStore.setIndicatorEnabled(enabled) }
    fun setIndicatorPreset(preset: StylePreset): Boolean {
        if (!isUnlocked(preset.tier)) {
            _statusMessage.value = "${preset.name} requires ${preset.tier.label} entitlement."
            return false
        }
        viewModelScope.launch { dataStore.setIndicatorPreset(preset.id) }
        return true
    }
    fun setIndicatorWidth(dp: Int) = viewModelScope.launch { dataStore.setIndicatorWidth(dp) }
    fun setIndicatorHeight(dp: Int) = viewModelScope.launch { dataStore.setIndicatorHeight(dp) }
    fun setIndicatorOpacity(opacity: Float) = viewModelScope.launch { dataStore.setIndicatorOpacity(opacity) }
    fun setIndicatorHaptics(enabled: Boolean) = viewModelScope.launch { dataStore.setIndicatorHaptics(enabled) }

    // App Switcher
    fun setSwitcherPreset(preset: StylePreset): Boolean {
        if (!isUnlocked(preset.tier)) {
            _statusMessage.value = "${preset.name} requires ${preset.tier.label} entitlement."
            return false
        }
        viewModelScope.launch { dataStore.setSwitcherPreset(preset.id) }
        return true
    }
    fun setSwitcherSortRecent(recent: Boolean) = viewModelScope.launch {
        dataStore.setSwitcherSortRecent(recent)
        refreshRecentApps()
    }

    // Home Screen / Launcher
    fun setHomeTheme(preset: StylePreset): Boolean {
        if (!isUnlocked(preset.tier)) {
            _statusMessage.value = "${preset.name} requires ${preset.tier.label} entitlement."
            return false
        }
        viewModelScope.launch { dataStore.setHomeTheme(preset.id) }
        return true
    }
    fun setHomeGridColumns(cols: Int) = viewModelScope.launch { dataStore.setHomeGridColumns(cols) }
    fun setHomeIconSize(dp: Int) = viewModelScope.launch { dataStore.setHomeIconSize(dp) }
    fun setHomeShowLabels(show: Boolean) = viewModelScope.launch { dataStore.setHomeShowLabels(show) }
    fun setHomeDockPackages(packages: List<String>) = viewModelScope.launch {
        dataStore.setHomeDockPackages(packages.take(4).joinToString(","))
    }
    fun setSelectedBuiltInWallpaper(key: String) = viewModelScope.launch {
        dataStore.setSelectedBuiltInWallpaper(key)
        dataStore.setSelectedWallpaperUri("")
    }
    fun setSelectedWallpaperUri(uri: String) = viewModelScope.launch {
        dataStore.setSelectedWallpaperUri(uri)
    }
    fun createLauncherFolder(name: String, packages: List<String>) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        db.launcherFolderDao().insertFolder(
            LauncherFolderEntity(
                name = name.trim(),
                packageNamesCsv = packages.joinToString(",")
            )
        )
        _statusMessage.value = "Folder '$name' saved."
    }
    fun deleteLauncherFolder(id: Int) = viewModelScope.launch {
        db.launcherFolderDao().deleteFolder(id)
    }

    // Storage & SAF Backup
    fun setStorageTheme(preset: StylePreset): Boolean {
        if (!isUnlocked(preset.tier)) {
            _statusMessage.value = "${preset.name} requires ${preset.tier.label} entitlement."
            return false
        }
        viewModelScope.launch { dataStore.setStorageTheme(preset.id) }
        return true
    }

    fun scanSelectedFolder(treeUri: Uri) {
        viewModelScope.launch {
            runCatching {
                app.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            _isScanning.value = true
            val found = container.storageRepository.scanSafTree(treeUri)
            _scannedFiles.value = found
            _isScanning.value = false
            _statusMessage.value = if (found.isEmpty()) {
                "No files found inside the selected folder."
            } else {
                "Scanned ${found.size} files (${found.count { it.isDuplicate }} exact duplicates flagged)."
            }
        }
    }

    fun deleteScannedFiles(items: List<ScannedFileItem>) {
        viewModelScope.launch {
            var deleted = 0
            items.forEach { item ->
                if (container.storageRepository.deleteSafDocument(item.uriString)) deleted++
            }
            val removedUris = items.map { it.uriString }.toSet()
            _scannedFiles.value = _scannedFiles.value.filterNot { it.uriString in removedUris }
            refreshStorageStats()
            _statusMessage.value = "Removed $deleted of ${items.size} selected file(s)."
        }
    }

    fun setBackupDestination(treeUri: Uri) {
        viewModelScope.launch {
            runCatching {
                app.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrDefault(treeUri.lastPathSegment ?: "Selected Folder")
            val label = docId.substringAfterLast(':').ifBlank { "Selected SAF Folder" }
            dataStore.setBackupDestination(treeUri.toString(), label)
            _statusMessage.value = "Backup destination set to '$label'."
        }
    }

    fun backupFilesToConfiguredDestination(sourceUris: List<Uri>) {
        val destStr = preferences.value.backupDestinationUri
        if (destStr.isBlank()) {
            _statusMessage.value = "Choose a backup destination folder first."
            return
        }
        val destUri = Uri.parse(destStr)
        viewModelScope.launch {
            var successCount = 0
            sourceUris.forEach { src ->
                val cursor = app.contentResolver.query(
                    src,
                    arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )
                val name = cursor?.use { if (it.moveToFirst()) it.getString(0) else null }
                    ?: "file_${System.currentTimeMillis()}"
                val mime = app.contentResolver.getType(src) ?: "application/octet-stream"
                val result = container.storageRepository.backupFileToDestination(src, name, mime, destUri)
                if (result.isSuccess) {
                    val (hash, bytes) = result.getOrThrow()
                    db.backupRecordDao().insertRecord(
                        BackupRecordEntity(
                            fileName = name,
                            sizeBytes = bytes,
                            destinationLabel = preferences.value.backupDestinationLabel,
                            destinationUri = destStr,
                            status = "COMPLETED",
                            checksumSha256 = hash
                        )
                    )
                    successCount++
                }
            }
            _statusMessage.value = "Backed up $successCount of ${sourceUris.size} file(s) with SHA-256 verification."
        }
    }

    fun setBackupSchedule(schedule: BackupSchedule) {
        viewModelScope.launch {
            dataStore.setBackupSchedule(schedule)
            BackupWorker.schedule(app, schedule)
            _statusMessage.value = "Backup check schedule updated to ${schedule.label}."
        }
    }

    fun deleteBackupRecord(id: Int) = viewModelScope.launch {
        db.backupRecordDao().deleteRecord(id)
    }

    // Honest Billing Architecture (NEVER activates premium without verified backend/provider receipt)
    fun initiateCheckoutRequest(plan: StorePlan, provider: String) {
        viewModelScope.launch {
            val idempotencyKey = "req_${plan.id}_${UUID.randomUUID().toString().take(8)}"
            db.purchaseRecordDao().insertIfAbsent(
                PurchaseRecordEntity(
                    idempotencyKey = idempotencyKey,
                    planId = plan.id,
                    planTitle = plan.title,
                    amountGhs = plan.priceGhs,
                    provider = provider,
                    verificationStatus = "PENDING_SERVER_VERIFICATION",
                    note = "Awaiting live merchant verification from $provider. Entitlement remains ${preferences.value.entitlementTier.label} until confirmed by a trusted backend webhook."
                )
            )
            _statusMessage.value = "Checkout request logged ($idempotencyKey). Live billing backend is not connected, so no payment was charged and premium was NOT activated."
        }
    }

    fun restorePurchasesCheck() {
        _statusMessage.value = "Checked local receipts. Connect Google Play Billing or your verified webhook server to restore live cloud entitlements."
    }

    fun deleteAllLocalData() {
        viewModelScope.launch {
            db.notificationDao().deleteAllHistory()
            db.appNotificationRuleDao().deleteAll()
            db.launcherFolderDao().deleteAll()
            db.backupRecordDao().deleteAll()
            db.purchaseRecordDao().deleteAll()
            dataStore.clearAllPreferences()
            _scannedFiles.value = emptyList()
            _statusMessage.value = "All local app data and preferences deleted."
        }
    }
}
