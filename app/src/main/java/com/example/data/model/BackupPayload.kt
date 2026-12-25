package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val app: String = "QuitSmoke",
    val version: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val quitStartMillis: Long,
    val bestStreakMillis: Long,
    val baselineSticksPerDay: Int,
    val defaultBrandId: Long,
    val goalTitle: String,
    val goalTargetBdt: Double,
    val cravingsDefeated: Int,
    val themeMode: String,
    val language: String,
    val brands: List<CigaretteBrand>,
    val smokeLogs: List<SmokeLog>,
    val bookmarkedTips: List<BookmarkedTip>
)
