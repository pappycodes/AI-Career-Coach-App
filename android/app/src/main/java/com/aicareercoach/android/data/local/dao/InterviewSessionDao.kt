package com.aicareercoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aicareercoach.android.data.local.entity.InterviewSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InterviewSessionDao {
    @Query("SELECT * FROM interview_sessions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<InterviewSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: InterviewSessionEntity)

    @Query("DELETE FROM interview_sessions WHERE id = :id")
    suspend fun deleteById(id: String)
}
