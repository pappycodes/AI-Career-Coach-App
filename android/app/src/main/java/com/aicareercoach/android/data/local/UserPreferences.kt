package com.aicareercoach.android.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.settingsStore by preferencesDataStore(name = "career_coach_settings")

class UserPreferences(private val context: Context) {
    val textOnlyMode: Flow<Boolean> = context.settingsStore.data.map { preferences ->
        preferences[TEXT_ONLY_MODE] ?: false
    }

    val darkTheme: Flow<Boolean> = context.settingsStore.data.map { preferences ->
        preferences[DARK_THEME] ?: true
    }

    val warmupStreak: Flow<Int> = context.settingsStore.data.map { preferences ->
        preferences[WARMUP_STREAK] ?: 0
    }

    val warmupCompletedToday: Flow<Boolean> = context.settingsStore.data.map { preferences ->
        preferences[LAST_WARMUP_DATE] == LocalDate.now().toString()
    }

    suspend fun setTextOnlyMode(enabled: Boolean) {
        context.settingsStore.edit { it[TEXT_ONLY_MODE] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.settingsStore.edit { it[DARK_THEME] = enabled }
    }

    suspend fun completeDailyWarmup() {
        val today = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()
        context.settingsStore.edit { preferences ->
            val lastDate = preferences[LAST_WARMUP_DATE]
            if (lastDate != today) {
                preferences[WARMUP_STREAK] = if (lastDate == yesterday) {
                    (preferences[WARMUP_STREAK] ?: 0) + 1
                } else {
                    1
                }
                preferences[LAST_WARMUP_DATE] = today
            }
        }
    }

    private companion object {
        val TEXT_ONLY_MODE = booleanPreferencesKey("text_only_mode")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val WARMUP_STREAK = intPreferencesKey("warmup_streak")
        val LAST_WARMUP_DATE = androidx.datastore.preferences.core.stringPreferencesKey("last_warmup_date")
    }
}
