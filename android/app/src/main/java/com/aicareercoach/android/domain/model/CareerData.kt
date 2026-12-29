package com.aicareercoach.android.domain.model

data class SavedJob(
    val id: String,
    val title: String,
    val company: String,
    val location: String?,
    val description: String,
    val sourceUrl: String?,
    val savedAt: Long?,
)

data class CvDraft(
    val id: String,
    val title: String,
    val targetRole: String,
    val cvContent: String,
    val createdAt: Long,
    val updatedAt: Long,
)

enum class ApplicationStage { SAVED, APPLIED, INTERVIEW, OFFER, GHOSTED }

data class ApplicationRecord(
    val id: String,
    val roleTitle: String,
    val company: String,
    val status: ApplicationStage,
    val appliedAt: Long,
    val followUpAt: Long?,
    val followUpMessage: String?,
)

enum class ListingRisk { LOW, MEDIUM, HIGH, CRITICAL }

data class ScamCheckRecord(
    val id: String,
    val trustScore: Int,
    val riskLevel: ListingRisk,
    val redFlagsJson: String,
    val verdict: String,
    val checkedAt: Long,
)

data class ScamIndicator(
    val code: String,
    val evidence: String,
    val explanation: String,
)

data class OfflineScamTriage(
    val trustScore: Int,
    val risk: ListingRisk,
    val indicators: List<ScamIndicator>,
    val verdict: String,
)

data class InterviewRecord(
    val id: String,
    val role: String,
    val transcript: String,
    val durationSeconds: Int,
    val wordsPerMinute: Int,
    val fillerCount: Int,
)

data class PortfolioCard(
    val id: String,
    val title: String,
    val problem: String,
    val action: String,
    val result: String,
    val evidenceLink: String?,
)

data class SalaryEstimate(
    val id: String,
    val grossKsh: Long,
    val netKsh: Long,
    val nssfKsh: Long,
    val shifKsh: Long,
    val housingLevyKsh: Long,
    val payeKsh: Long,
)

data class VaultDocument(
    val id: String,
    val title: String,
    val mimeType: String,
)
