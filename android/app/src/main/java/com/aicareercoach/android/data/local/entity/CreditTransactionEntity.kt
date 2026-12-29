package com.aicareercoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "credit_transactions",
    indices = [
        Index(value = ["provider", "externalReference"], unique = true),
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["createdAt"]),
    ],
)
data class CreditTransactionEntity(
    @PrimaryKey val id: String,
    val type: CreditTransactionType,
    val provider: CreditProvider,
    val status: CreditTransactionStatus,
    val creditsDelta: Int,
    val amountMinor: Long?,
    val currency: String?,
    val externalReference: String?,
    val idempotencyKey: String?,
    val description: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

enum class CreditTransactionType {
    PURCHASE,
    SPEND,
    REFUND,
    ADJUSTMENT,
}

enum class CreditProvider {
    MPESA,
    GOOGLE_PLAY,
    PROMOTIONAL,
    INTERNAL,
}

enum class CreditTransactionStatus {
    PENDING,
    SUCCEEDED,
    FAILED,
    REVERSED,
}
