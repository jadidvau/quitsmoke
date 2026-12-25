package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quitsmoke_prefs")

enum class ThemeMode { LIGHT, DARK, SYSTEM }
enum class AppLanguage { EN, BN }

data class UserPrefsState(
    val quitStartMillis: Long = System.currentTimeMillis(),
    val bestStreakMillis: Long = 0L,
    val baselineSticksPerDay: Int = 10,
    val defaultBrandId: Long = 0L,
    val goalTitle: String = "Cox's Bazar Trip",
    val goalTargetBdt: Double = 15000.0,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val language: AppLanguage = AppLanguage.EN,
    val remindersEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val cravingsDefeated: Int = 0,
    val lastUpdateCheckMillis: Long = 0L,
    val onboardingCompleted: Boolean = false
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val QUIT_START = longPreferencesKey("quit_start_millis")
        val BEST_STREAK = longPreferencesKey("best_streak_millis")
        val BASELINE_STICKS = intPreferencesKey("baseline_sticks_per_day")
        val DEFAULT_BRAND_ID = longPreferencesKey("default_brand_id")
        val GOAL_TITLE = stringPreferencesKey("goal_title")
        val GOAL_TARGET = doublePreferencesKey("goal_target_bdt")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val CRAVINGS_DEFEATED = intPreferencesKey("cravings_defeated")
        val LAST_UPDATE_CHECK = longPreferencesKey("last_update_check_millis")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
    }

    val prefsFlow: Flow<UserPrefsState> = context.dataStore.data.map { p ->
        val savedQuitStart = p[Keys.QUIT_START]
        val quitStart = savedQuitStart ?: System.currentTimeMillis()
        UserPrefsState(
            quitStartMillis = quitStart,
            bestStreakMillis = p[Keys.BEST_STREAK] ?: 0L,
            baselineSticksPerDay = p[Keys.BASELINE_STICKS] ?: 10,
            defaultBrandId = p[Keys.DEFAULT_BRAND_ID] ?: 0L,
            goalTitle = p[Keys.GOAL_TITLE] ?: "Cox's Bazar Trip",
            goalTargetBdt = p[Keys.GOAL_TARGET] ?: 15000.0,
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name) }
                .getOrDefault(ThemeMode.LIGHT),
            language = runCatching { AppLanguage.valueOf(p[Keys.LANGUAGE] ?: AppLanguage.EN.name) }
                .getOrDefault(AppLanguage.EN),
            remindersEnabled = p[Keys.REMINDERS_ENABLED] ?: false,
            hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: true,
            cravingsDefeated = p[Keys.CRAVINGS_DEFEATED] ?: 0,
            lastUpdateCheckMillis = p[Keys.LAST_UPDATE_CHECK] ?: 0L,
            onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false
        )
    }

    suspend fun ensureInitialized() {
        context.dataStore.edit { p ->
            if (!p.contains(Keys.QUIT_START)) {
                p[Keys.QUIT_START] = System.currentTimeMillis()
            }
        }
    }

    suspend fun snapshot(): UserPrefsState = prefsFlow.first()

    suspend fun updateQuitStart(millis: Long) {
        context.dataStore.edit { it[Keys.QUIT_START] = millis }
    }

    suspend fun gentleResetStreak(nowMillis: Long = System.currentTimeMillis()) {
        context.dataStore.edit { p ->
            val currentStart = p[Keys.QUIT_START] ?: nowMillis
            val currentStreak = (nowMillis - currentStart).coerceAtLeast(0L)
            val prevBest = p[Keys.BEST_STREAK] ?: 0L
            if (currentStreak > prevBest) {
                p[Keys.BEST_STREAK] = currentStreak
            }
            p[Keys.QUIT_START] = nowMillis
        }
    }

    suspend fun updateBestStreakIfNeeded(streakMillis: Long) {
        context.dataStore.edit { p ->
            val prevBest = p[Keys.BEST_STREAK] ?: 0L
            if (streakMillis > prevBest) {
                p[Keys.BEST_STREAK] = streakMillis
            }
        }
    }

    suspend fun updateBaselineSticks(sticks: Int) {
        context.dataStore.edit { it[Keys.BASELINE_STICKS] = sticks.coerceIn(1, 100) }
    }

    suspend fun updateDefaultBrandId(brandId: Long) {
        context.dataStore.edit { it[Keys.DEFAULT_BRAND_ID] = brandId }
    }

    suspend fun updateGoal(title: String, targetBdt: Double) {
        context.dataStore.edit {
            it[Keys.GOAL_TITLE] = title.trim().ifBlank { "Savings Goal" }
            it[Keys.GOAL_TARGET] = targetBdt.coerceAtLeast(100.0)
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun updateRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun updateHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun incrementCravingsDefeated() {
        context.dataStore.edit { p ->
            p[Keys.CRAVINGS_DEFEATED] = (p[Keys.CRAVINGS_DEFEATED] ?: 0) + 1
        }
    }

    suspend fun updateLastUpdateCheck(millis: Long) {
        context.dataStore.edit { it[Keys.LAST_UPDATE_CHECK] = millis }
    }

    suspend fun markOnboardingCompleted() {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    suspend fun restoreFromBackup(
        quitStartMillis: Long,
        bestStreakMillis: Long,
        baselineSticksPerDay: Int,
        defaultBrandId: Long,
        goalTitle: String,
        goalTargetBdt: Double,
        cravingsDefeated: Int,
        themeMode: String,
        language: String
    ) {
        context.dataStore.edit { p ->
            p[Keys.QUIT_START] = quitStartMillis
            p[Keys.BEST_STREAK] = bestStreakMillis
            p[Keys.BASELINE_STICKS] = baselineSticksPerDay.coerceIn(1, 100)
            p[Keys.DEFAULT_BRAND_ID] = defaultBrandId
            p[Keys.GOAL_TITLE] = goalTitle.ifBlank { "Savings Goal" }
            p[Keys.GOAL_TARGET] = goalTargetBdt.coerceAtLeast(100.0)
            p[Keys.CRAVINGS_DEFEATED] = cravingsDefeated.coerceAtLeast(0)
            p[Keys.THEME_MODE] = runCatching { ThemeMode.valueOf(themeMode).name }
                .getOrDefault(ThemeMode.LIGHT.name)
            p[Keys.LANGUAGE] = runCatching { AppLanguage.valueOf(language).name }
                .getOrDefault(AppLanguage.EN.name)
            p[Keys.ONBOARDING_DONE] = true
        }
    }
}
