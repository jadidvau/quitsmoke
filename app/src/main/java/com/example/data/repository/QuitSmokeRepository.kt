package com.example.data.repository

import com.example.data.local.BrandSeeds
import com.example.data.local.QuitSmokeDao
import com.example.data.local.UserPreferences
import com.example.data.local.UserPrefsState
import com.example.data.model.BackupPayload
import com.example.data.model.BookmarkedTip
import com.example.data.model.BrandTier
import com.example.data.model.CigaretteBrand
import com.example.data.model.SmokeLog
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuitSmokeRepository(
    private val dao: QuitSmokeDao,
    val prefs: UserPreferences
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(BackupPayload::class.java).indent("  ")

    val brandsFlow: Flow<List<CigaretteBrand>> = dao.observeBrands()
    val allLogsFlow: Flow<List<SmokeLog>> = dao.observeAllLogs()
    val bookmarkedTipIdsFlow: Flow<List<Int>> = dao.observeBookmarkedTipIds()
    val userPrefsFlow: Flow<UserPrefsState> = prefs.prefsFlow

    suspend fun ensureSeeded() {
        prefs.ensureInitialized()
        if (dao.getBrandCount() == 0) {
            dao.insertBrands(BrandSeeds.defaultBangladeshBrands)
        }
    }

    suspend fun selectDefaultBrand(brandId: Long) {
        dao.clearDefaultBrand()
        dao.setDefaultBrand(brandId)
        prefs.updateDefaultBrandId(brandId)
    }

    suspend fun updateBrandPrice(brand: CigaretteBrand, newPricePerStick: Double) {
        dao.updateBrand(brand.copy(pricePerStickBdt = newPricePerStick.coerceAtLeast(0.5)))
    }

    suspend fun addCustomBrand(
        name: String,
        variant: String,
        pricePerStick: Double,
        sticksPerPack: Int = 20,
        tier: BrandTier = BrandTier.CUSTOM
    ): Long {
        return dao.insertBrand(
            CigaretteBrand(
                name = name.trim(),
                variant = variant.trim(),
                tier = tier.name,
                pricePerStickBdt = pricePerStick.coerceAtLeast(0.5),
                sticksPerPack = sticksPerPack.coerceIn(1, 50),
                isCustom = true,
                isDefault = false
            )
        )
    }

    suspend fun deleteBrand(brand: CigaretteBrand) {
        dao.deleteBrand(brand)
    }

    suspend fun logCigarettes(
        brand: CigaretteBrand,
        quantity: Int,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        val qty = quantity.coerceIn(1, 60)
        val totalCost = qty * brand.pricePerStickBdt
        dao.insertLog(
            SmokeLog(
                brandId = brand.id,
                brandName = brand.displayName,
                quantity = qty,
                pricePerStickAtTime = brand.pricePerStickBdt,
                totalCostBdt = totalCost,
                timestampMillis = timestampMillis,
                dateKey = formatDateKey(timestampMillis)
            )
        )
    }

    suspend fun deleteLog(log: SmokeLog) {
        dao.deleteLog(log)
    }

    suspend fun toggleBookmark(tipId: Int, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(tipId)
        } else {
            dao.insertBookmark(BookmarkedTip(tipId = tipId))
        }
    }

    suspend fun exportBackupJson(): String {
        val state = prefs.snapshot()
        val payload = BackupPayload(
            quitStartMillis = state.quitStartMillis,
            bestStreakMillis = state.bestStreakMillis,
            baselineSticksPerDay = state.baselineSticksPerDay,
            defaultBrandId = state.defaultBrandId,
            goalTitle = state.goalTitle,
            goalTargetBdt = state.goalTargetBdt,
            cravingsDefeated = state.cravingsDefeated,
            themeMode = state.themeMode.name,
            language = state.language.name,
            brands = dao.getAllBrandsOnce(),
            smokeLogs = dao.getAllLogsOnce(),
            bookmarkedTips = dao.getAllBookmarksOnce()
        )
        return backupAdapter.toJson(payload)
    }

    suspend fun importBackupJson(json: String): Result<Int> {
        return runCatching {
            val payload = backupAdapter.fromJson(json)
                ?: throw IllegalArgumentException("Invalid backup format")
            if (payload.app != "QuitSmoke") {
                throw IllegalArgumentException("Backup file is not from QuitSmoke")
            }

            if (payload.brands.isNotEmpty()) {
                dao.deleteAllBrands()
                dao.insertBrands(payload.brands)
            }
            dao.deleteAllLogs()
            if (payload.smokeLogs.isNotEmpty()) {
                dao.insertLogs(payload.smokeLogs)
            }
            dao.deleteAllBookmarks()
            if (payload.bookmarkedTips.isNotEmpty()) {
                dao.insertBookmarks(payload.bookmarkedTips)
            }
            prefs.restoreFromBackup(
                quitStartMillis = payload.quitStartMillis,
                bestStreakMillis = payload.bestStreakMillis,
                baselineSticksPerDay = payload.baselineSticksPerDay,
                defaultBrandId = payload.defaultBrandId,
                goalTitle = payload.goalTitle,
                goalTargetBdt = payload.goalTargetBdt,
                cravingsDefeated = payload.cravingsDefeated,
                themeMode = payload.themeMode,
                language = payload.language
            )
            payload.smokeLogs.size
        }
    }

    companion object {
        fun formatDateKey(millis: Long = System.currentTimeMillis()): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
        }
    }
}
