package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "captured_notifications")
data class NotificationEntity(
    @PrimaryKey val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val category: String,
    val postTime: Long,
    val isDismissed: Boolean = false
)

@Entity(tableName = "app_notification_rules")
data class AppNotificationRuleEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val bannersEnabled: Boolean = true,
    val showMessagePreview: Boolean = true,
    val soundEnabled: Boolean = true
)

@Entity(tableName = "launcher_folders")
data class LauncherFolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val packageNamesCsv: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "backup_records")
data class BackupRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val sizeBytes: Long,
    val destinationLabel: String,
    val destinationUri: String,
    val status: String, // "COMPLETED", "FAILED", "RESTORED"
    val createdAt: Long = System.currentTimeMillis(),
    val checksumSha256: String = ""
)

@Entity(tableName = "purchase_records")
data class PurchaseRecordEntity(
    @PrimaryKey val idempotencyKey: String,
    val planId: String,
    val planTitle: String,
    val amountGhs: String,
    val provider: String, // "Google Play Billing", "Paystack Ghana MoMo"
    val verificationStatus: String, // "PENDING_SERVER_VERIFICATION", "VERIFIED", "FAILED", "REFUNDED"
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)
