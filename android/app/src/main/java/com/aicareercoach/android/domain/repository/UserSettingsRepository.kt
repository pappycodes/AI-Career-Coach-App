package com.aicareercoach.android.domain.repository

import kotlinx.coroutines.flow.Flow

interface UserSettingsRepository {
    val textOnlyMode: Flow<Boolean>
    val darkTheme: Flow<Boolean>
    val warmupStreak: Flow<Int>
    val warmupCompletedToday: Flow<Boolean>

    suspend fun setTextOnlyMode(enabled: Boolean)
    suspend fun setDarkTheme(enabled: Boolean)
    suspend fun completeDailyWarmup()
}
