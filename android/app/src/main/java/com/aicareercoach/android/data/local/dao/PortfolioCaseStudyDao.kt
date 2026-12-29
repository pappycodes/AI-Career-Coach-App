package com.aicareercoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aicareercoach.android.data.local.entity.PortfolioCaseStudyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PortfolioCaseStudyDao {
    @Query("SELECT * FROM portfolio_case_studies ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PortfolioCaseStudyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(caseStudy: PortfolioCaseStudyEntity)

    @Query("DELETE FROM portfolio_case_studies WHERE id = :id")
    suspend fun deleteById(id: String)
}
