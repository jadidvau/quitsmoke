package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

enum class BrandTier(val labelEn: String, val labelBn: String, val sortOrder: Int) {
    ULTRA_HIGH("Ultra-High / Premium", "আল্ট্রা-হাই / প্রিমিয়াম", 0),
    HIGH("High Tier", "হাই টিয়ার", 1),
    MEDIUM("Medium Tier", "মিডিয়াম টিয়ার", 2),
    LOW("Low Tier", "লো টিয়ার", 3),
    CUSTOM("Custom", "কাস্টম", 4)
}

@JsonClass(generateAdapter = true)
@Entity(tableName = "cigarette_brands")
data class CigaretteBrand(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val variant: String = "",
    val tier: String = BrandTier.HIGH.name,
    val pricePerStickBdt: Double,
    val sticksPerPack: Int = 20,
    val isCustom: Boolean = false,
    val isDefault: Boolean = false
) {
    val tierEnum: BrandTier
        get() = runCatching { BrandTier.valueOf(tier) }.getOrDefault(BrandTier.CUSTOM)

    val displayName: String
        get() = if (variant.isBlank()) name else "$name · $variant"

    val packPriceBdt: Double
        get() = pricePerStickBdt * sticksPerPack
}
