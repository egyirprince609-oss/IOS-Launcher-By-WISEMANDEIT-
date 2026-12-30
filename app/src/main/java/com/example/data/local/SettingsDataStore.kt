package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppThemeMode
import com.example.data.model.BackupSchedule
import com.example.data.model.BannerPosition
import com.example.data.model.FeatureTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.experienceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ios_experience_settings"
)

data class ExperiencePreferences(
    val onboardingCompleted: Boolean = false,
    val permissionWizardCompleted: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val languageCode: String = "English",
    val animationsEnabled: Boolean = true,
    val activeEditionId: String = "ed_classic",
    // Notification Pop-up
    val popupEnabled: Boolean = true,
    val popupPresetId: String = "np_classic_glass",
    val popupPosition: BannerPosition = BannerPosition.TOP,
    val popupShowPreviews: Boolean = true,
    val popupSoundEnabled: Boolean = true,
    val popupHapticsEnabled: Boolean = true,
    val popupGroupEnabled: Boolean = true,
    val popupDurationSec: Int = 4,
    // Notification Center
    val centerPresetId: String = "nc_classic_frosted",
    val centerTransparency: Float = 0.82f,
    val centerBlurIntensity: Float = 0.7f,
    val centerSpacingDp: Int = 10,
    val centerGroupByApp: Boolean = true,
    val historyRetentionDays: Int = 7,
    // Home Indicator
    val indicatorEnabled: Boolean = true,
    val indicatorPresetId: String = "hi_classic_white",
    val indicatorWidthDp: Int = 136,
    val indicatorHeightDp: Int = 5,
    val indicatorOpacity: Float = 0.9f,
    val indicatorHaptics: Boolean = true,
    // App Switcher
    val switcherPresetId: String = "as_classic_deck",
    val switcherSortRecentFirst: Boolean = true,
    // Home Screen / Launcher
    val homeThemeId: String = "hs_liquid_blue",
    val homeGridColumns: Int = 4,
    val homeIconSizeDp: Int = 58,
    val homeShowLabels: Boolean = true,
    val homeDockPackagesCsv: String = "",
    val selectedWallpaperUri: String = "",
    val selectedBuiltInWallpaper: String = "splash",
    // Storage & Backup
    val storageThemeId: String = "st_classic_ring",
    val backupDestinationUri: String = "",
    val backupDestinationLabel: String = "Not selected",
    val backupSchedule: BackupSchedule = BackupSchedule.MANUAL,
    // Privacy
    val notificationContentPrivacyOnDeviceOnly: Boolean = true,
    // Verified Entitlement (ONLY updated by verified backend/billing; always FREE until verified)
    val entitlementTier: FeatureTier = FeatureTier.FREE
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PERMISSION_WIZARD_COMPLETED = booleanPreferencesKey("permission_wizard_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val ACTIVE_EDITION_ID = stringPreferencesKey("active_edition_id")

        val POPUP_ENABLED = booleanPreferencesKey("popup_enabled")
        val POPUP_PRESET_ID = stringPreferencesKey("popup_preset_id")
        val POPUP_POSITION = stringPreferencesKey("popup_position")
        val POPUP_SHOW_PREVIEWS = booleanPreferencesKey("popup_show_previews")
        val POPUP_SOUND_ENABLED = booleanPreferencesKey("popup_sound_enabled")
        val POPUP_HAPTICS_ENABLED = booleanPreferencesKey("popup_haptics_enabled")
        val POPUP_GROUP_ENABLED = booleanPreferencesKey("popup_group_enabled")
        val POPUP_DURATION_SEC = intPreferencesKey("popup_duration_sec")

        val CENTER_PRESET_ID = stringPreferencesKey("center_preset_id")
        val CENTER_TRANSPARENCY = floatPreferencesKey("center_transparency")
        val CENTER_BLUR = floatPreferencesKey("center_blur")
        val CENTER_SPACING_DP = intPreferencesKey("center_spacing_dp")
        val CENTER_GROUP_BY_APP = booleanPreferencesKey("center_group_by_app")
        val HISTORY_RETENTION_DAYS = intPreferencesKey("history_retention_days")

        val INDICATOR_ENABLED = booleanPreferencesKey("indicator_enabled")
        val INDICATOR_PRESET_ID = stringPreferencesKey("indicator_preset_id")
        val INDICATOR_WIDTH_DP = intPreferencesKey("indicator_width_dp")
        val INDICATOR_HEIGHT_DP = intPreferencesKey("indicator_height_dp")
        val INDICATOR_OPACITY = floatPreferencesKey("indicator_opacity")
        val INDICATOR_HAPTICS = booleanPreferencesKey("indicator_haptics")

        val SWITCHER_PRESET_ID = stringPreferencesKey("switcher_preset_id")
        val SWITCHER_SORT_RECENT = booleanPreferencesKey("switcher_sort_recent")

        val HOME_THEME_ID = stringPreferencesKey("home_theme_id")
        val HOME_GRID_COLUMNS = intPreferencesKey("home_grid_columns")
        val HOME_ICON_SIZE_DP = intPreferencesKey("home_icon_size_dp")
        val HOME_SHOW_LABELS = booleanPreferencesKey("home_show_labels")
        val HOME_DOCK_PACKAGES = stringPreferencesKey("home_dock_packages")
        val SELECTED_WALLPAPER_URI = stringPreferencesKey("selected_wallpaper_uri")
        val SELECTED_BUILTIN_WALLPAPER = stringPreferencesKey("selected_builtin_wallpaper")

        val STORAGE_THEME_ID = stringPreferencesKey("storage_theme_id")
        val BACKUP_DEST_URI = stringPreferencesKey("backup_dest_uri")
        val BACKUP_DEST_LABEL = stringPreferencesKey("backup_dest_label")
        val BACKUP_SCHEDULE = stringPreferencesKey("backup_schedule")

        val ON_DEVICE_PRIVACY = booleanPreferencesKey("on_device_privacy")
        val ENTITLEMENT_TIER = stringPreferencesKey("entitlement_tier")
    }

    val preferencesFlow: Flow<ExperiencePreferences> = context.experienceDataStore.data.map { prefs ->
        ExperiencePreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            permissionWizardCompleted = prefs[Keys.PERMISSION_WIZARD_COMPLETED] ?: false,
            themeMode = runCatching { AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: "DARK") }.getOrDefault(AppThemeMode.DARK),
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "English",
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            activeEditionId = prefs[Keys.ACTIVE_EDITION_ID] ?: "ed_classic",
            popupEnabled = prefs[Keys.POPUP_ENABLED] ?: true,
            popupPresetId = prefs[Keys.POPUP_PRESET_ID] ?: "np_classic_glass",
            popupPosition = runCatching { BannerPosition.valueOf(prefs[Keys.POPUP_POSITION] ?: "TOP") }.getOrDefault(BannerPosition.TOP),
            popupShowPreviews = prefs[Keys.POPUP_SHOW_PREVIEWS] ?: true,
            popupSoundEnabled = prefs[Keys.POPUP_SOUND_ENABLED] ?: true,
            popupHapticsEnabled = prefs[Keys.POPUP_HAPTICS_ENABLED] ?: true,
            popupGroupEnabled = prefs[Keys.POPUP_GROUP_ENABLED] ?: true,
            popupDurationSec = prefs[Keys.POPUP_DURATION_SEC] ?: 4,
            centerPresetId = prefs[Keys.CENTER_PRESET_ID] ?: "nc_classic_frosted",
            centerTransparency = prefs[Keys.CENTER_TRANSPARENCY] ?: 0.82f,
            centerBlurIntensity = prefs[Keys.CENTER_BLUR] ?: 0.7f,
            centerSpacingDp = prefs[Keys.CENTER_SPACING_DP] ?: 10,
            centerGroupByApp = prefs[Keys.CENTER_GROUP_BY_APP] ?: true,
            historyRetentionDays = prefs[Keys.HISTORY_RETENTION_DAYS] ?: 7,
            indicatorEnabled = prefs[Keys.INDICATOR_ENABLED] ?: true,
            indicatorPresetId = prefs[Keys.INDICATOR_PRESET_ID] ?: "hi_classic_white",
            indicatorWidthDp = prefs[Keys.INDICATOR_WIDTH_DP] ?: 136,
            indicatorHeightDp = prefs[Keys.INDICATOR_HEIGHT_DP] ?: 5,
            indicatorOpacity = prefs[Keys.INDICATOR_OPACITY] ?: 0.9f,
            indicatorHaptics = prefs[Keys.INDICATOR_HAPTICS] ?: true,
            switcherPresetId = prefs[Keys.SWITCHER_PRESET_ID] ?: "as_classic_deck",
            switcherSortRecentFirst = prefs[Keys.SWITCHER_SORT_RECENT] ?: true,
            homeThemeId = prefs[Keys.HOME_THEME_ID] ?: "hs_liquid_blue",
            homeGridColumns = prefs[Keys.HOME_GRID_COLUMNS] ?: 4,
            homeIconSizeDp = prefs[Keys.HOME_ICON_SIZE_DP] ?: 58,
            homeShowLabels = prefs[Keys.HOME_SHOW_LABELS] ?: true,
            homeDockPackagesCsv = prefs[Keys.HOME_DOCK_PACKAGES] ?: "",
            selectedWallpaperUri = prefs[Keys.SELECTED_WALLPAPER_URI] ?: "",
            selectedBuiltInWallpaper = prefs[Keys.SELECTED_BUILTIN_WALLPAPER] ?: "splash",
            storageThemeId = prefs[Keys.STORAGE_THEME_ID] ?: "st_classic_ring",
            backupDestinationUri = prefs[Keys.BACKUP_DEST_URI] ?: "",
            backupDestinationLabel = prefs[Keys.BACKUP_DEST_LABEL] ?: "Not selected",
            backupSchedule = runCatching { BackupSchedule.valueOf(prefs[Keys.BACKUP_SCHEDULE] ?: "MANUAL") }.getOrDefault(BackupSchedule.MANUAL),
            notificationContentPrivacyOnDeviceOnly = prefs[Keys.ON_DEVICE_PRIVACY] ?: true,
            entitlementTier = runCatching { FeatureTier.valueOf(prefs[Keys.ENTITLEMENT_TIER] ?: "FREE") }.getOrDefault(FeatureTier.FREE)
        )
    }

    suspend fun update(block: suspend (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.experienceDataStore.edit { block(it) }
    }

    suspend fun setOnboardingCompleted(done: Boolean) = update { it[Keys.ONBOARDING_COMPLETED] = done }
    suspend fun setPermissionWizardCompleted(done: Boolean) = update { it[Keys.PERMISSION_WIZARD_COMPLETED] = done }
    suspend fun setThemeMode(mode: AppThemeMode) = update { it[Keys.THEME_MODE] = mode.name }
    suspend fun setLanguage(lang: String) = update { it[Keys.LANGUAGE_CODE] = lang }
    suspend fun setAnimationsEnabled(enabled: Boolean) = update { it[Keys.ANIMATIONS_ENABLED] = enabled }

    suspend fun setActiveEdition(
        editionId: String,
        notifId: String,
        centerId: String,
        indicatorId: String,
        switcherId: String,
        homeThemeId: String,
        storageThemeId: String
    ) = update {
        it[Keys.ACTIVE_EDITION_ID] = editionId
        it[Keys.POPUP_PRESET_ID] = notifId
        it[Keys.CENTER_PRESET_ID] = centerId
        it[Keys.INDICATOR_PRESET_ID] = indicatorId
        it[Keys.SWITCHER_PRESET_ID] = switcherId
        it[Keys.HOME_THEME_ID] = homeThemeId
        it[Keys.STORAGE_THEME_ID] = storageThemeId
    }

    suspend fun setPopupEnabled(enabled: Boolean) = update { it[Keys.POPUP_ENABLED] = enabled }
    suspend fun setPopupPreset(id: String) = update { it[Keys.POPUP_PRESET_ID] = id }
    suspend fun setPopupPosition(pos: BannerPosition) = update { it[Keys.POPUP_POSITION] = pos.name }
    suspend fun setPopupShowPreviews(show: Boolean) = update { it[Keys.POPUP_SHOW_PREVIEWS] = show }
    suspend fun setPopupSoundEnabled(enabled: Boolean) = update { it[Keys.POPUP_SOUND_ENABLED] = enabled }
    suspend fun setPopupHapticsEnabled(enabled: Boolean) = update { it[Keys.POPUP_HAPTICS_ENABLED] = enabled }
    suspend fun setPopupGroupEnabled(enabled: Boolean) = update { it[Keys.POPUP_GROUP_ENABLED] = enabled }
    suspend fun setPopupDurationSec(sec: Int) = update { it[Keys.POPUP_DURATION_SEC] = sec.coerceIn(2, 10) }

    suspend fun setCenterPreset(id: String) = update { it[Keys.CENTER_PRESET_ID] = id }
    suspend fun setCenterTransparency(value: Float) = update { it[Keys.CENTER_TRANSPARENCY] = value.coerceIn(0.3f, 1.0f) }
    suspend fun setCenterBlur(value: Float) = update { it[Keys.CENTER_BLUR] = value.coerceIn(0.0f, 1.0f) }
    suspend fun setCenterSpacing(dp: Int) = update { it[Keys.CENTER_SPACING_DP] = dp.coerceIn(4, 24) }
    suspend fun setCenterGroupByApp(grouped: Boolean) = update { it[Keys.CENTER_GROUP_BY_APP] = grouped }
    suspend fun setHistoryRetentionDays(days: Int) = update { it[Keys.HISTORY_RETENTION_DAYS] = days }

    suspend fun setIndicatorEnabled(enabled: Boolean) = update { it[Keys.INDICATOR_ENABLED] = enabled }
    suspend fun setIndicatorPreset(id: String) = update { it[Keys.INDICATOR_PRESET_ID] = id }
    suspend fun setIndicatorWidth(dp: Int) = update { it[Keys.INDICATOR_WIDTH_DP] = dp.coerceIn(80, 220) }
    suspend fun setIndicatorHeight(dp: Int) = update { it[Keys.INDICATOR_HEIGHT_DP] = dp.coerceIn(3, 10) }
    suspend fun setIndicatorOpacity(value: Float) = update { it[Keys.INDICATOR_OPACITY] = value.coerceIn(0.25f, 1.0f) }
    suspend fun setIndicatorHaptics(enabled: Boolean) = update { it[Keys.INDICATOR_HAPTICS] = enabled }

    suspend fun setSwitcherPreset(id: String) = update { it[Keys.SWITCHER_PRESET_ID] = id }
    suspend fun setSwitcherSortRecent(recent: Boolean) = update { it[Keys.SWITCHER_SORT_RECENT] = recent }

    suspend fun setHomeTheme(id: String) = update { it[Keys.HOME_THEME_ID] = id }
    suspend fun setHomeGridColumns(cols: Int) = update { it[Keys.HOME_GRID_COLUMNS] = cols.coerceIn(3, 5) }
    suspend fun setHomeIconSize(dp: Int) = update { it[Keys.HOME_ICON_SIZE_DP] = dp.coerceIn(44, 72) }
    suspend fun setHomeShowLabels(show: Boolean) = update { it[Keys.HOME_SHOW_LABELS] = show }
    suspend fun setHomeDockPackages(csv: String) = update { it[Keys.HOME_DOCK_PACKAGES] = csv }
    suspend fun setSelectedWallpaperUri(uri: String) = update { it[Keys.SELECTED_WALLPAPER_URI] = uri }
    suspend fun setSelectedBuiltInWallpaper(key: String) = update { it[Keys.SELECTED_BUILTIN_WALLPAPER] = key }

    suspend fun setStorageTheme(id: String) = update { it[Keys.STORAGE_THEME_ID] = id }
    suspend fun setBackupDestination(uri: String, label: String) = update {
        it[Keys.BACKUP_DEST_URI] = uri
        it[Keys.BACKUP_DEST_LABEL] = label
    }
    suspend fun setBackupSchedule(schedule: BackupSchedule) = update { it[Keys.BACKUP_SCHEDULE] = schedule.name }
    suspend fun clearAllPreferences() = update { it.clear() }
}
