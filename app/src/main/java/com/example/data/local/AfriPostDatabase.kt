package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ConnectedAccountEntity::class,
        SocialPostEntity::class,
        PostMetricEntity::class,
        AfricaLeadEntity::class,
        StudioProjectEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AfriPostDatabase : RoomDatabase() {
    abstract fun connectedAccountDao(): ConnectedAccountDao
    abstract fun socialPostDao(): SocialPostDao
    abstract fun postMetricDao(): PostMetricDao
    abstract fun africaLeadDao(): AfricaLeadDao
    abstract fun studioProjectDao(): StudioProjectDao

    companion object {
        @Volatile
        private var INSTANCE: AfriPostDatabase? = null

        fun getInstance(context: Context): AfriPostDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AfriPostDatabase::class.java,
                    "afripost_studio.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
