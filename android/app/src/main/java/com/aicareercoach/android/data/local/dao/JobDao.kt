package com.aicareercoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aicareercoach.android.data.local.entity.JobEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JobDao {
    @Query("SELECT * FROM jobs WHERE isSaved = 1 ORDER BY savedAt DESC")
    fun observeSavedJobs(): Flow<List<JobEntity>>

    @Query(
        """
        SELECT * FROM jobs
        WHERE title LIKE '%' || :query || '%'
           OR company LIKE '%' || :query || '%'
           OR location LIKE '%' || :query || '%'
        ORDER BY postedAt DESC
        """,
    )
    fun searchCachedJobs(query: String): Flow<List<JobEntity>>

    @Query("SELECT * FROM jobs WHERE id = :jobId LIMIT 1")
    suspend fun getById(jobId: String): JobEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(job: JobEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(jobs: List<JobEntity>)

    @Query("UPDATE jobs SET isSaved = 1, savedAt = :savedAt WHERE id = :jobId")
    suspend fun markSaved(jobId: String, savedAt: Long)

    @Query("UPDATE jobs SET isSaved = 0, savedAt = NULL WHERE id = :jobId")
    suspend fun markUnsaved(jobId: String)

    @Query("DELETE FROM jobs WHERE isSaved = 0 AND fetchedAt < :before")
    suspend fun deleteStaleUnSaved(before: Long): Int
}
