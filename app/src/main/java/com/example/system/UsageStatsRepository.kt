package com.example.system

import android.app.usage.UsageStatsManager
import android.content.Context
import android.graphics.drawable.Drawable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class RecentAppUsageItem(
    val packageName: String,
    val appName: String,
    val lastTimeUsed: Long,
    val totalTimeForegroundMs: Long,
    val icon: Drawable? = null
)

class UsageStatsRepository(
    private val context: Context,
    private val permissionManager: PermissionManager
) {
    suspend fun loadRecentApps(sortRecentFirst: Boolean = true): List<RecentAppUsageItem> =
        withContext(Dispatchers.IO) {
            if (!permissionManager.isUsageAccessGranted()) return@withContext emptyList()
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return@withContext emptyList()

            val end = System.currentTimeMillis()
            val start = end - (7L * 24L * 60L * 60L * 1000L) // last 7 days
            val stats = runCatching {
                usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            }.getOrNull().orEmpty()

            val pm = context.packageManager
            val merged = stats
                .filter { it.lastTimeUsed > 0L && it.packageName != context.packageName }
                .groupBy { it.packageName }
                .mapNotNull { (pkg, entries) ->
                    // Only include launchable apps
                    pm.getLaunchIntentForPackage(pkg) ?: return@mapNotNull null
                    val label = runCatching {
                        val ai = pm.getApplicationInfo(pkg, 0)
                        pm.getApplicationLabel(ai).toString()
                    }.getOrDefault(pkg)
                    val icon = runCatching { pm.getApplicationIcon(pkg) }.getOrNull()
                    RecentAppUsageItem(
                        packageName = pkg,
                        appName = label,
                        lastTimeUsed = entries.maxOf { it.lastTimeUsed },
                        totalTimeForegroundMs = entries.sumOf { it.totalTimeInForeground },
                        icon = icon
                    )
                }

            if (sortRecentFirst) merged.sortedByDescending { it.lastTimeUsed }
            else merged.sortedBy { it.appName.lowercase() }
        }
}
