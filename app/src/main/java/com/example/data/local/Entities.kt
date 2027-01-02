package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "connected_accounts")
data class ConnectedAccountEntity(
    @PrimaryKey val platformId: String,
    val handle: String,
    val isEnabledForCrossPost: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_posts")
data class SocialPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val caption: String,
    val mediaUri: String = "",
    val mediaType: String = "TEXT", // "TEXT", "IMAGE", "VIDEO"
    val platformsCsv: String,
    val status: String = "SHARED", // "DRAFT", "SHARED"
    val postedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "post_metrics")
data class PostMetricEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val platformId: String,
    val views: Int = 0,
    val likes: Int = 0,
    val dislikes: Int = 0,
    val comments: Int = 0,
    val retweetsOrShares: Int = 0,
    val replies: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "africa_leads")
data class AfricaLeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val country: String,
    val category: String,
    val sourcePlatform: String,
    val urlOrContact: String = "",
    val notes: String = "",
    val status: String = "NEW", // "NEW", "CONTACTED", "WON"
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "studio_projects")
data class StudioProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val projectType: String, // "GRAPHIC", "VIDEO"
    val mediaUri: String = "",
    val aspectLabel: String = "1:1 Feed",
    val filterLabel: String = "Original",
    val overlayText: String = "",
    val trimSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
