package com.aicareercoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aicareercoach.android.data.local.entity.ScamCheckEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScamCheckDao {
    @Query("SELECT * FROM scam_checks ORDER BY checkedAt DESC")
    fun observeHistory(): Flow<List<ScamCheckEntity>>

    @Query("SELECT * FROM scam_checks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ScamCheckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(check: ScamCheckEntity)

    @Query("DELETE FROM scam_checks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM scam_checks WHERE checkedAt < :before")
    suspend fun deleteOlderThan(before: Long): Int
}
