package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ConnectedAccountDao {
    @Query("SELECT * FROM connected_accounts")
    fun observeAll(): Flow<List<ConnectedAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: ConnectedAccountEntity)

    @Query("DELETE FROM connected_accounts WHERE platformId = :platformId")
    suspend fun delete(platformId: String)
}

@Dao
interface SocialPostDao {
    @Query("SELECT * FROM social_posts ORDER BY postedAt DESC")
    fun observeAll(): Flow<List<SocialPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: SocialPostEntity): Long

    @Query("DELETE FROM social_posts WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface PostMetricDao {
    @Query("SELECT * FROM post_metrics ORDER BY lastUpdated DESC")
    fun observeAll(): Flow<List<PostMetricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(metric: PostMetricEntity)

    @Query("DELETE FROM post_metrics WHERE postId = :postId")
    suspend fun deleteForPost(postId: Int)
}

@Dao
interface AfricaLeadDao {
    @Query("SELECT * FROM africa_leads ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<AfricaLeadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(lead: AfricaLeadEntity)

    @Query("UPDATE africa_leads SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String)

    @Query("DELETE FROM africa_leads WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface StudioProjectDao {
    @Query("SELECT * FROM studio_projects ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<StudioProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: StudioProjectEntity)

    @Query("DELETE FROM studio_projects WHERE id = :id")
    suspend fun deleteById(id: Int)
}
