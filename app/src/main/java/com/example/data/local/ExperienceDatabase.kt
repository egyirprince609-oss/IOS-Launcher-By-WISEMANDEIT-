package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        NotificationEntity::class,
        AppNotificationRuleEntity::class,
        LauncherFolderEntity::class,
        BackupRecordEntity::class,
        PurchaseRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ExperienceDatabase : RoomDatabase() {
    abstract fun notificationDao(): NotificationDao
    abstract fun appNotificationRuleDao(): AppNotificationRuleDao
    abstract fun launcherFolderDao(): LauncherFolderDao
    abstract fun backupRecordDao(): BackupRecordDao
    abstract fun purchaseRecordDao(): PurchaseRecordDao

    companion object {
        @Volatile
        private var INSTANCE: ExperienceDatabase? = null

        fun getInstance(context: Context): ExperienceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExperienceDatabase::class.java,
                    "ios_experience_engine.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
