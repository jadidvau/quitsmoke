package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BookmarkedTip
import com.example.data.model.CigaretteBrand
import com.example.data.model.SmokeLog
import kotlinx.coroutines.flow.Flow

@Dao
interface QuitSmokeDao {

    // Brands
    @Query("SELECT * FROM cigarette_brands ORDER BY isDefault DESC, isCustom ASC, pricePerStickBdt DESC, name ASC")
    fun observeBrands(): Flow<List<CigaretteBrand>>

    @Query("SELECT * FROM cigarette_brands")
    suspend fun getAllBrandsOnce(): List<CigaretteBrand>

    @Query("SELECT COUNT(*) FROM cigarette_brands")
    suspend fun getBrandCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrands(brands: List<CigaretteBrand>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrand(brand: CigaretteBrand): Long

    @Update
    suspend fun updateBrand(brand: CigaretteBrand)

    @Delete
    suspend fun deleteBrand(brand: CigaretteBrand)

    @Query("UPDATE cigarette_brands SET isDefault = 0")
    suspend fun clearDefaultBrand()

    @Query("UPDATE cigarette_brands SET isDefault = 1 WHERE id = :brandId")
    suspend fun setDefaultBrand(brandId: Long)

    @Query("DELETE FROM cigarette_brands")
    suspend fun deleteAllBrands()

    // Smoke Logs
    @Query("SELECT * FROM smoke_logs ORDER BY timestampMillis DESC")
    fun observeAllLogs(): Flow<List<SmokeLog>>

    @Query("SELECT * FROM smoke_logs WHERE dateKey = :dateKey ORDER BY timestampMillis DESC")
    fun observeLogsForDate(dateKey: String): Flow<List<SmokeLog>>

    @Query("SELECT * FROM smoke_logs ORDER BY timestampMillis DESC")
    suspend fun getAllLogsOnce(): List<SmokeLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SmokeLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<SmokeLog>)

    @Delete
    suspend fun deleteLog(log: SmokeLog)

    @Query("DELETE FROM smoke_logs")
    suspend fun deleteAllLogs()

    // Bookmarked Tips
    @Query("SELECT tipId FROM bookmarked_tips")
    fun observeBookmarkedTipIds(): Flow<List<Int>>

    @Query("SELECT * FROM bookmarked_tips")
    suspend fun getAllBookmarksOnce(): List<BookmarkedTip>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkedTip)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmarks(bookmarks: List<BookmarkedTip>)

    @Query("DELETE FROM bookmarked_tips WHERE tipId = :tipId")
    suspend fun deleteBookmark(tipId: Int)

    @Query("DELETE FROM bookmarked_tips")
    suspend fun deleteAllBookmarks()
}
