package com.aicareercoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scam_checks",
    indices = [Index(value = ["checkedAt"]), Index(value = ["riskLevel"])],
)
data class ScamCheckEntity(
    @PrimaryKey val id: String,
    val sourceType: ScamCheckSource,
    val sourceText: String,
    val sourceUrl: String?,
    val trustScore: Int,
    val riskLevel: ScamRiskLevel,
    val redFlagsJson: String,
    val verdict: String,
    val checkedAt: Long,
)

enum class ScamCheckSource {
    SHARED_TEXT,
    IMAGE_OCR,
    PDF_TEXT,
    URL,
    MANUAL,
}

enum class ScamRiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL,
}
