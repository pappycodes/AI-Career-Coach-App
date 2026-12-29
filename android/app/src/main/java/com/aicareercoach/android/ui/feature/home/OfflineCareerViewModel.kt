package com.aicareercoach.android.ui.feature.home

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aicareercoach.android.core.reminders.FollowUpScheduler
import com.aicareercoach.android.core.salary.KenyanNetPayCalculator
import com.aicareercoach.android.domain.model.ApplicationStage
import com.aicareercoach.android.domain.repository.CareerRepository
import com.aicareercoach.android.domain.repository.UserSettingsRepository
import com.aicareercoach.android.domain.usecase.OfflineScamTriageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OfflineCareerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: CareerRepository,
    private val settings: UserSettingsRepository,
    private val offlineScamTriage: OfflineScamTriageUseCase,
) : ViewModel() {

    val savedJobs = repository.savedJobs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val cvs = repository.cvDrafts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val applications = repository.applications.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val scamChecks = repository.scamChecks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val interviews = repository.interviews.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val portfolio = repository.portfolioCards.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val salaries = repository.salaryEstimates.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val vaultDocuments = repository.vaultDocuments.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val creditBalance = repository.availableCredits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)
    val textOnlyMode = settings.textOnlyMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    val darkTheme = settings.darkTheme.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)
    val warmupStreak = settings.warmupStreak.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
    val warmupCompletedToday = settings.warmupCompletedToday
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun setTextOnlyMode(enabled: Boolean) {
        viewModelScope.launch { settings.setTextOnlyMode(enabled) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settings.setDarkTheme(enabled) }
    }

    fun completeDailyWarmup() {
        viewModelScope.launch { settings.completeDailyWarmup() }
    }

    fun saveJob(title: String, company: String, description: String, url: String?) {
        viewModelScope.launch {
            repository.saveJob(title, company, description, url)
        }
    }

    fun unsaveJob(id: String) {
        viewModelScope.launch { repository.removeSavedJob(id) }
    }

    fun checkScamOffline(text: String, url: String?) {
        viewModelScope.launch {
            val triage = offlineScamTriage(text)
            repository.recordScamCheck(
                text = text,
                url = url,
                trustScore = triage.trustScore,
                risk = triage.risk,
                redFlags = triage.indicators,
                verdict = triage.verdict,
            )
        }
    }

    fun saveCvDraft(title: String, role: String, profile: String, evidence: List<String>) {
        viewModelScope.launch {
            repository.saveCvDraft(title, role, profile, evidence)
        }
    }

    fun addApplication(role: String, company: String) {
        viewModelScope.launch {
            val application = repository.addApplication(role, company)
            FollowUpScheduler.schedule(context, application.id, role, company)
        }
    }

    fun setApplicationStatus(id: String, status: ApplicationStage) {
        viewModelScope.launch {
            repository.updateApplicationStatus(id, status)
        }
    }

    fun saveInterview(
        role: String,
        question: String,
        transcript: String,
        durationSeconds: Int,
        wordsPerMinute: Int,
        fillerCount: Int,
    ) {
        viewModelScope.launch {
            repository.saveInterview(role, question, transcript, durationSeconds, wordsPerMinute, fillerCount)
        }
    }

    fun savePortfolioCard(
        title: String,
        problem: String,
        action: String,
        result: String,
        link: String?,
    ) {
        viewModelScope.launch {
            repository.savePortfolioCard(title, problem, action, result, link)
        }
    }

    fun saveSalary(gross: Double) {
        viewModelScope.launch {
            val result = KenyanNetPayCalculator.calculate(gross)
            repository.saveSalaryEstimate(
                result.grossKsh,
                result.netKsh,
                result.nssfKsh,
                result.shifKsh,
                result.housingLevyKsh,
                result.payeKsh,
            )
        }
    }

    suspend fun addVaultDocument(uri: Uri, title: String, mimeType: String) =
        repository.addVaultDocument(uri.toString(), title, mimeType)

    fun deleteVaultDocument(id: String) {
        viewModelScope.launch { repository.removeVaultDocument(id) }
    }

    fun removeScamCheck(id: String) {
        viewModelScope.launch { repository.removeScamCheck(id) }
    }

    fun removeCv(id: String) {
        viewModelScope.launch { repository.removeCv(id) }
    }

    fun applicationStatusNext(status: ApplicationStage): ApplicationStage =
        when (status) {
            ApplicationStage.SAVED -> ApplicationStage.APPLIED
            ApplicationStage.APPLIED -> ApplicationStage.INTERVIEW
            ApplicationStage.INTERVIEW -> ApplicationStage.OFFER
            ApplicationStage.OFFER -> ApplicationStage.GHOSTED
            ApplicationStage.GHOSTED -> ApplicationStage.SAVED
        }
}
