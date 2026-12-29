package com.aicareercoach.android.domain.repository

import com.aicareercoach.android.domain.model.ApplicationRecord
import com.aicareercoach.android.domain.model.ApplicationStage
import com.aicareercoach.android.domain.model.CvDraft
import com.aicareercoach.android.domain.model.InterviewRecord
import com.aicareercoach.android.domain.model.ListingRisk
import com.aicareercoach.android.domain.model.PortfolioCard
import com.aicareercoach.android.domain.model.SalaryEstimate
import com.aicareercoach.android.domain.model.SavedJob
import com.aicareercoach.android.domain.model.ScamCheckRecord
import com.aicareercoach.android.domain.model.ScamIndicator
import com.aicareercoach.android.domain.model.VaultDocument
import kotlinx.coroutines.flow.Flow

interface CareerRepository {
    val savedJobs: Flow<List<SavedJob>>
    val cvDrafts: Flow<List<CvDraft>>
    val applications: Flow<List<ApplicationRecord>>
    val scamChecks: Flow<List<ScamCheckRecord>>
    val interviews: Flow<List<InterviewRecord>>
    val portfolioCards: Flow<List<PortfolioCard>>
    val salaryEstimates: Flow<List<SalaryEstimate>>
    val vaultDocuments: Flow<List<VaultDocument>>
    val availableCredits: Flow<Long>

    suspend fun saveJob(title: String, company: String, description: String, url: String?)
    suspend fun removeSavedJob(id: String)
    suspend fun removeCv(id: String)
    suspend fun saveCvDraft(title: String, role: String, profile: String, evidence: List<String>)
    suspend fun recordScamCheck(
        text: String,
        url: String?,
        trustScore: Int,
        risk: ListingRisk,
        redFlags: List<ScamIndicator>,
        verdict: String,
    )
    suspend fun removeScamCheck(id: String)
    suspend fun addApplication(role: String, company: String): ApplicationRecord
    suspend fun updateApplicationStatus(id: String, status: ApplicationStage)
    suspend fun saveInterview(
        role: String,
        question: String,
        transcript: String,
        durationSeconds: Int,
        wordsPerMinute: Int,
        fillerCount: Int,
    )
    suspend fun savePortfolioCard(
        title: String,
        problem: String,
        action: String,
        result: String,
        link: String?,
    )
    suspend fun saveSalaryEstimate(
        grossKsh: Double,
        netKsh: Double,
        nssfKsh: Double,
        shifKsh: Double,
        housingLevyKsh: Double,
        payeKsh: Double,
    )
    suspend fun addVaultDocument(uri: String, title: String, mimeType: String)
    suspend fun removeVaultDocument(id: String)
}
