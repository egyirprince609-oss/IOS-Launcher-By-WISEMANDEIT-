package com.example

import android.content.Context
import com.example.data.local.ExperienceDatabase
import com.example.data.local.SettingsDataStore
import com.example.system.FloatingBannerOverlayManager
import com.example.system.InstalledAppsRepository
import com.example.system.PermissionManager
import com.example.system.StorageManagerRepository
import com.example.system.UsageStatsRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: ExperienceDatabase = ExperienceDatabase.getInstance(appContext)
    val settingsDataStore: SettingsDataStore = SettingsDataStore(appContext)
    val permissionManager: PermissionManager = PermissionManager(appContext)
    val overlayManager: FloatingBannerOverlayManager = FloatingBannerOverlayManager(appContext)
    val installedAppsRepository: InstalledAppsRepository = InstalledAppsRepository(appContext)
    val usageStatsRepository: UsageStatsRepository = UsageStatsRepository(appContext, permissionManager)
    val storageRepository: StorageManagerRepository = StorageManagerRepository(appContext)
}
