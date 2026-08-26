package com.example.data.local

import androidx.room.*
import com.example.data.model.AudioTake
import com.example.data.model.ContentPlanItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentPlanDao {
    @Query("SELECT * FROM content_plans ORDER BY createdAt DESC")
    fun getAllPlans(): Flow<List<ContentPlanItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(item: ContentPlanItem): Long

    @Update
    suspend fun updatePlan(item: ContentPlanItem)

    @Delete
    suspend fun deletePlan(item: ContentPlanItem)
}

@Dao
interface AudioTakeDao {
    @Query("SELECT * FROM audio_takes ORDER BY createdAt DESC")
    fun getAllTakes(): Flow<List<AudioTake>>

    @Query("SELECT * FROM audio_takes WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getTakesForProject(projectId: Long): Flow<List<AudioTake>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTake(take: AudioTake): Long

    @Delete
    suspend fun deleteTake(take: AudioTake)
}
