package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Query("SELECT * FROM captured_notifications WHERE isDismissed = 0 ORDER BY postTime DESC")
    fun getActiveNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(notification: NotificationEntity)

    @Query("UPDATE captured_notifications SET isDismissed = 1 WHERE `key` = :key")
    suspend fun dismissByKey(key: String)

    @Query("UPDATE captured_notifications SET isDismissed = 1 WHERE packageName = :packageName")
    suspend fun dismissByPackage(packageName: String)

    @Query("UPDATE captured_notifications SET isDismissed = 1")
    suspend fun clearAll()

    @Query("DELETE FROM captured_notifications WHERE postTime < :cutoffMillis")
    suspend fun pruneOlderThan(cutoffMillis: Long)

    @Query("DELETE FROM captured_notifications")
    suspend fun deleteAllHistory()
}

@Dao
interface AppNotificationRuleDao {
    @Query("SELECT * FROM app_notification_rules ORDER BY appName ASC")
    fun getAllRules(): Flow<List<AppNotificationRuleEntity>>

    @Query("SELECT * FROM app_notification_rules WHERE packageName = :packageName LIMIT 1")
    suspend fun getRule(packageName: String): AppNotificationRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRule(rule: AppNotificationRuleEntity)

    @Query("DELETE FROM app_notification_rules")
    suspend fun deleteAll()
}

@Dao
interface LauncherFolderDao {
    @Query("SELECT * FROM launcher_folders ORDER BY createdAt ASC")
    fun getAllFolders(): Flow<List<LauncherFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: LauncherFolderEntity)

    @Query("DELETE FROM launcher_folders WHERE id = :id")
    suspend fun deleteFolder(id: Int)

    @Query("DELETE FROM launcher_folders")
    suspend fun deleteAll()
}

@Dao
interface BackupRecordDao {
    @Query("SELECT * FROM backup_records ORDER BY createdAt DESC")
    fun getAllBackups(): Flow<List<BackupRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: BackupRecordEntity)

    @Query("UPDATE backup_records SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String)

    @Query("DELETE FROM backup_records WHERE id = :id")
    suspend fun deleteRecord(id: Int)

    @Query("DELETE FROM backup_records")
    suspend fun deleteAll()
}

@Dao
interface PurchaseRecordDao {
    @Query("SELECT * FROM purchase_records ORDER BY createdAt DESC")
    fun getAllPurchases(): Flow<List<PurchaseRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(record: PurchaseRecordEntity)

    @Query("DELETE FROM purchase_records")
    suspend fun deleteAll()
}
