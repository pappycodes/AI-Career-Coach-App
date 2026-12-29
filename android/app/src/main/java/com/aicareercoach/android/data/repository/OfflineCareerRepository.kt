package com.aicareercoach.android.data.repository

import android.content.Context
import android.net.Uri
import com.aicareercoach.android.data.local.dao.ApplicationDao
import com.aicareercoach.android.data.local.dao.CreditTransactionDao
import com.aicareercoach.android.data.local.dao.InterviewSessionDao
import com.aicareercoach.android.data.local.dao.JobDao
import com.aicareercoach.android.data.local.dao.PortfolioCaseStudyDao
import com.aicareercoach.android.data.local.dao.SalarySnapshotDao
import com.aicareercoach.android.data.local.dao.ScamCheckDao
import com.aicareercoach.android.data.local.dao.TailoredCvDao
import com.aicareercoach.android.data.local.dao.VaultDocumentDao
import com.aicareercoach.android.data.local.SecureVaultStore
import com.aicareercoach.android.data.local.entity.ApplicationEntity
import com.aicareercoach.android.data.local.entity.ApplicationStatus
import com.aicareercoach.android.data.local.entity.InterviewSessionEntity
import com.aicareercoach.android.data.local.entity.JobEntity
import com.aicareercoach.android.data.local.entity.PortfolioCaseStudyEntity
import com.aicareercoach.android.data.local.entity.SalarySnapshotEntity
import com.aicareercoach.android.data.local.entity.ScamCheckEntity
import com.aicareercoach.android.data.local.entity.ScamCheckSource
import com.aicareercoach.android.data.local.entity.ScamRiskLevel
import com.aicareercoach.android.data.local.entity.TailoredCvEntity
import com.aicareercoach.android.data.local.entity.VaultDocumentEntity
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
import com.aicareercoach.android.domain.repository.CareerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject

class OfflineCareerRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val jobDao: JobDao,
    private val cvDao: TailoredCvDao,
    private val applicationDao: ApplicationDao,
    private val scamDao: ScamCheckDao,
    private val interviewDao: InterviewSessionDao,
    private val portfolioDao: PortfolioCaseStudyDao,
    private val salaryDao: SalarySnapshotDao,
    private val vaultDao: VaultDocumentDao,
    private val creditDao: CreditTransactionDao,
) : CareerRepository {
    private val vault = SecureVaultStore(context, vaultDao)

    override val savedJobs: Flow<List<SavedJob>> =
        jobDao.observeSavedJobs().map { rows -> rows.map { it.toDomain() } }
    override val cvDrafts: Flow<List<CvDraft>> =
        cvDao.observeAll().map { rows -> rows.map { it.toDomain() } }
    override val applications: Flow<List<ApplicationRecord>> =
        applicationDao.observeAll().map { rows -> rows.map { it.toDomain() } }
    override val scamChecks: Flow<List<ScamCheckRecord>> =
        scamDao.observeHistory().map { rows -> rows.map { it.toDomain() } }
    override val interviews: Flow<List<InterviewRecord>> =
        interviewDao.observeAll().map { rows -> rows.map { it.toDomain() } }
    override val portfolioCards: Flow<List<PortfolioCard>> =
        portfolioDao.observeAll().map { rows -> rows.map { it.toDomain() } }
    override val salaryEstimates: Flow<List<SalaryEstimate>> =
        salaryDao.observeAll().map { rows -> rows.map { it.toDomain() } }
    override val vaultDocuments: Flow<List<VaultDocument>> =
        vaultDao.observeAll().map { rows -> rows.map { it.toDomain() } }
    override val availableCredits: Flow<Long> = creditDao.observeAvailableCredits()

    override suspend fun saveJob(title: String, company: String, description: String, url: String?) {
        val now = System.currentTimeMillis()
        jobDao.upsert(
            JobEntity(
                id = UUID.randomUUID().toString(),
                title = title,
                company = company,
                location = null,
                description = description,
                sourceUrl = url,
                salaryText = null,
                employmentType = null,
                postedAt = now,
                fetchedAt = now,
                isSaved = true,
                savedAt = now,
            ),
        )
    }

    override suspend fun removeSavedJob(id: String) = jobDao.markUnsaved(id)
    override suspend fun removeCv(id: String) = cvDao.deleteById(id)
    override suspend fun removeScamCheck(id: String) = scamDao.deleteById(id)

    override suspend fun saveCvDraft(title: String, role: String, profile: String, evidence: List<String>) {
        val now = System.currentTimeMillis()
        cvDao.upsert(
            TailoredCvEntity(
                id = UUID.randomUUID().toString(),
                jobId = null,
                title = title.ifBlank { role },
                targetRole = role,
                cvContent = profile + "\n\nEvidence notes:\n" + evidence.joinToString("\n"),
                emailBody = null,
                whatsappIntro = null,
                pdfPath = null,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    override suspend fun recordScamCheck(
        text: String,
        url: String?,
        trustScore: Int,
        risk: ListingRisk,
        redFlags: List<ScamIndicator>,
        verdict: String,
    ) {
        scamDao.insert(
            ScamCheckEntity(
                id = UUID.randomUUID().toString(),
                sourceType = if (url.isNullOrBlank()) ScamCheckSource.MANUAL else ScamCheckSource.URL,
                sourceText = text,
                sourceUrl = url,
                trustScore = trustScore,
                riskLevel = ScamRiskLevel.valueOf(risk.name),
                redFlagsJson = JSONArray(redFlags.map { flag ->
                    JSONObject()
                        .put("code", flag.code)
                        .put("evidence", flag.evidence)
                        .put("explanation", flag.explanation)
                }).toString(),
                verdict = verdict,
                checkedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun addApplication(role: String, company: String): ApplicationRecord {
        val now = System.currentTimeMillis()
        val entity = ApplicationEntity(
            id = UUID.randomUUID().toString(),
            jobId = null,
            roleTitle = role,
            company = company,
            status = ApplicationStatus.APPLIED,
            appliedAt = now,
            followUpAt = now + FOLLOW_UP_DELAY_MILLIS,
            followUpMessage = "Hello, I am following up on my application for $role at $company. I remain interested and would be happy to share any additional information.",
            notes = null,
            updatedAt = now,
        )
        applicationDao.upsert(entity)
        return entity.toDomain()
    }

    override suspend fun updateApplicationStatus(id: String, status: ApplicationStage) {
        applicationDao.updateStatus(id, ApplicationStatus.valueOf(status.name), System.currentTimeMillis())
    }

    override suspend fun saveInterview(
        role: String,
        question: String,
        transcript: String,
        durationSeconds: Int,
        wordsPerMinute: Int,
        fillerCount: Int,
    ) {
        interviewDao.insert(
            InterviewSessionEntity(
                id = UUID.randomUUID().toString(),
                role = role,
                question = question,
                transcript = transcript,
                durationSeconds = durationSeconds,
                wordsPerMinute = wordsPerMinute,
                fillerCount = fillerCount,
                gradeJson = null,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun savePortfolioCard(
        title: String,
        problem: String,
        action: String,
        result: String,
        link: String?,
    ) {
        val now = System.currentTimeMillis()
        portfolioDao.upsert(
            PortfolioCaseStudyEntity(
                id = UUID.randomUUID().toString(),
                title = title,
                problem = problem,
                action = action,
                result = result,
                evidenceLink = link,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    override suspend fun saveSalaryEstimate(
        grossKsh: Double,
        netKsh: Double,
        nssfKsh: Double,
        shifKsh: Double,
        housingLevyKsh: Double,
        payeKsh: Double,
    ) {
        salaryDao.insert(
            SalarySnapshotEntity(
                id = UUID.randomUUID().toString(),
                grossKsh = grossKsh.toLong(),
                netKsh = netKsh.toLong(),
                nssfKsh = nssfKsh.toLong(),
                shifKsh = shifKsh.toLong(),
                housingLevyKsh = housingLevyKsh.toLong(),
                payeKsh = payeKsh.toLong(),
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun addVaultDocument(uri: String, title: String, mimeType: String) {
        vault.add(Uri.parse(uri), title, mimeType)
    }

    override suspend fun removeVaultDocument(id: String) = vault.remove(id)

    private fun JobEntity.toDomain() = SavedJob(id, title, company, location, description, sourceUrl, savedAt)
    private fun TailoredCvEntity.toDomain() = CvDraft(id, title, targetRole, cvContent, createdAt, updatedAt)
    private fun ApplicationEntity.toDomain() = ApplicationRecord(
        id, roleTitle, company, ApplicationStage.valueOf(status.name), appliedAt, followUpAt, followUpMessage,
    )
    private fun ScamCheckEntity.toDomain() = ScamCheckRecord(
        id, trustScore, ListingRisk.valueOf(riskLevel.name), redFlagsJson, verdict, checkedAt,
    )
    private fun InterviewSessionEntity.toDomain() = InterviewRecord(
        id, role, transcript, durationSeconds, wordsPerMinute, fillerCount,
    )
    private fun PortfolioCaseStudyEntity.toDomain() = PortfolioCard(
        id, title, problem, action, result, evidenceLink,
    )
    private fun SalarySnapshotEntity.toDomain() = SalaryEstimate(
        id, grossKsh, netKsh, nssfKsh, shifKsh, housingLevyKsh, payeKsh,
    )
    private fun VaultDocumentEntity.toDomain() = VaultDocument(
        id = id,
        title = runCatching { vault.decryptTitle(encryptedTitle) }
            .getOrElse { "Encrypted document (label unavailable)" },
        mimeType = mimeType,
    )

    private companion object {
        const val FOLLOW_UP_DELAY_MILLIS = 6L * 24 * 60 * 60 * 1_000
    }
}
