package com.aicareercoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aicareercoach.android.data.local.entity.SalarySnapshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SalarySnapshotDao {
    @Query("SELECT * FROM salary_snapshots ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SalarySnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: SalarySnapshotEntity)

    @Query("DELETE FROM salary_snapshots WHERE id = :id")
    suspend fun deleteById(id: String)
}
