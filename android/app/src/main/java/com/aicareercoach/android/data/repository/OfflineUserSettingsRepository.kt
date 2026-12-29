package com.aicareercoach.android.data.repository

import android.content.Context
import com.aicareercoach.android.data.local.UserPreferences
import com.aicareercoach.android.domain.repository.UserSettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class OfflineUserSettingsRepository @Inject constructor(
    @ApplicationContext context: Context,
) : UserSettingsRepository {
    private val preferences = UserPreferences(context)

    override val textOnlyMode: Flow<Boolean> = preferences.textOnlyMode
    override val darkTheme: Flow<Boolean> = preferences.darkTheme
    override val warmupStreak: Flow<Int> = preferences.warmupStreak
    override val warmupCompletedToday: Flow<Boolean> = preferences.warmupCompletedToday

    override suspend fun setTextOnlyMode(enabled: Boolean) = preferences.setTextOnlyMode(enabled)
    override suspend fun setDarkTheme(enabled: Boolean) = preferences.setDarkTheme(enabled)
    override suspend fun completeDailyWarmup() = preferences.completeDailyWarmup()
}
