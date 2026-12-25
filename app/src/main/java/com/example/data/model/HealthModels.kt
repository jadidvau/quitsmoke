package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(tableName = "bookmarked_tips")
data class BookmarkedTip(
    @PrimaryKey val tipId: Int,
    val bookmarkedAtMillis: Long = System.currentTimeMillis()
)

data class HealthTip(
    val id: Int,
    val categoryEn: String,
    val categoryBn: String,
    val titleEn: String,
    val titleBn: String,
    val bodyEn: String,
    val bodyBn: String
)

data class HealthMilestone(
    val id: String,
    val durationMillis: Long,
    val badgeEn: String,
    val badgeBn: String,
    val titleEn: String,
    val titleBn: String,
    val summaryEn: String,
    val summaryBn: String,
    val detailEn: String,
    val detailBn: String
)
