package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(tableName = "smoke_logs")
data class SmokeLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val brandId: Long,
    val brandName: String,
    val quantity: Int,
    val pricePerStickAtTime: Double,
    val totalCostBdt: Double,
    val timestampMillis: Long,
    val dateKey: String // yyyy-MM-dd
)
