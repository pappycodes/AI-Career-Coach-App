package com.aicareercoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aicareercoach.android.data.local.entity.CreditTransactionEntity
import com.aicareercoach.android.data.local.entity.CreditTransactionStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface CreditTransactionDao {
    @Query("SELECT * FROM credit_transactions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CreditTransactionEntity>>

    @Query("SELECT COALESCE(SUM(creditsDelta), 0) FROM credit_transactions WHERE status = :successfulStatus")
    fun observeAvailableCredits(
        successfulStatus: CreditTransactionStatus = CreditTransactionStatus.SUCCEEDED,
    ): Flow<Long>

    @Query("SELECT * FROM credit_transactions WHERE idempotencyKey = :key LIMIT 1")
    suspend fun getByIdempotencyKey(key: String): CreditTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transaction: CreditTransactionEntity)

    @Query(
        """
        UPDATE credit_transactions
        SET status = :status, externalReference = :externalReference, updatedAt = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun updateStatus(
        id: String,
        status: CreditTransactionStatus,
        externalReference: String?,
        updatedAt: Long,
    )
}
