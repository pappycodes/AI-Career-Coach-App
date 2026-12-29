package com.aicareercoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aicareercoach.android.data.local.entity.TailoredCvEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TailoredCvDao {
    @Query("SELECT * FROM tailored_cvs ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<TailoredCvEntity>>

    @Query("SELECT * FROM tailored_cvs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TailoredCvEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cv: TailoredCvEntity)

    @Query("DELETE FROM tailored_cvs WHERE id = :id")
    suspend fun deleteById(id: String)
}
