package com.aicareercoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aicareercoach.android.data.local.entity.ApplicationEntity
import com.aicareercoach.android.data.local.entity.ApplicationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ApplicationDao {
    @Query("SELECT * FROM applications WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ApplicationEntity?

    @Query("SELECT * FROM applications ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ApplicationEntity>>

    @Query("SELECT * FROM applications WHERE status = :status ORDER BY updatedAt DESC")
    fun observeByStatus(status: ApplicationStatus): Flow<List<ApplicationEntity>>

    @Query("SELECT * FROM applications WHERE followUpAt <= :now AND status = :appliedStatus")
    suspend fun getDueFollowUps(
        now: Long,
        appliedStatus: ApplicationStatus = ApplicationStatus.APPLIED,
    ): List<ApplicationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(application: ApplicationEntity)

    @Query("UPDATE applications SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: ApplicationStatus, updatedAt: Long)

    @Query("DELETE FROM applications WHERE id = :id")
    suspend fun deleteById(id: String)
}
