package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppLanguage
import com.example.data.local.HealthTipCatalog
import com.example.data.local.ThemeMode
import com.example.data.local.UserPrefsState
import com.example.data.model.BrandTier
import com.example.data.model.CigaretteBrand
import com.example.data.model.HealthTip
import com.example.data.model.SmokeLog
import com.example.data.repository.QuitSmokeRepository
import com.example.data.update.AppUpdater
import com.example.data.update.AvailableUpdate
import com.example.data.update.UpdateUiState
import com.example.notifications.ReminderWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

data class DailyChartPoint(
    val dateKey: String,
    val label: String,
    val savedBdt: Double,
    val lostBdt: Double
)

data class MainUiState(
    val isReady: Boolean = false,
    val prefs: UserPrefsState = UserPrefsState(),
    val nowMillis: Long = System.currentTimeMillis(),
    val brands: List<CigaretteBrand> = emptyList(),
    val defaultBrand: CigaretteBrand? = null,
    val allLogs: List<SmokeLog> = emptyList(),
    val bookmarkedTipIds: Set<Int> = emptySet(),
    val todayTip: HealthTip = HealthTipCatalog.tipForDayOffset(0),
    val yesterdayTip: HealthTip = HealthTipCatalog.tipForDayOffset(-1),
    val streakMillis: Long = 0L,
    val bestStreakMillis: Long = 0L,
    val baselineDailyCostBdt: Double = 160.0,
    val totalGrossSavedBdt: Double = 0.0,
    val totalLostBdt: Double = 0.0,
    val netTotalSavedBdt: Double = 0.0,
    val todaySavedPotentialBdt: Double = 0.0,
    val todayLostBdt: Double = 0.0,
    val todayNetSavedBdt: Double = 0.0,
    val todaySticksSmoked: Int = 0,
    val cigarettesAvoided: Int = 0,
    val dailyProgress: Float = 0f,
    val weeklyProgress: Float = 0f,
    val monthlyProgress: Float = 0f,
    val chart7Days: List<DailyChartPoint> = emptyList(),
    val chart30Days: List<DailyChartPoint> = emptyList()
) {
    val streakDaysDouble: Double
        get() = streakMillis / 86_400_000.0
}

class QuitSmokeViewModel(
    application: Application,
    private val repository: QuitSmokeRepository,
    private val appUpdater: AppUpdater
) : AndroidViewModel(application) {

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())

    private val _slipAnimationTrigger = MutableStateFlow(0)
    val slipAnimationTrigger: StateFlow<Int> = _slipAnimationTrigger.asStateFlow()

    private val _celebrationTrigger = MutableStateFlow(0)
    val celebrationTrigger: StateFlow<Int> = _celebrationTrigger.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val updateState: StateFlow<UpdateUiState> = appUpdater.state

    val uiState: StateFlow<MainUiState> = combine(
        repository.userPrefsFlow,
        repository.brandsFlow,
        repository.allLogsFlow,
        repository.bookmarkedTipIdsFlow,
        _nowMillis
    ) { prefs, brands, logs, bookmarkIds, now ->
        computeUiState(prefs, brands, logs, bookmarkIds.toSet(), now)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            checkUpdateOnLaunchIfNeeded()
        }
        // Real-time 1-second ticker for live ৳ savings and streak timer
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    private suspend fun checkUpdateOnLaunchIfNeeded() {
        val prefs = repository.prefs.snapshot()
        val now = System.currentTimeMillis()
        if (now - prefs.lastUpdateCheckMillis >= AppUpdater.AUTO_CHECK_INTERVAL_MILLIS) {
            repository.prefs.updateLastUpdateCheck(now)
            appUpdater.checkForUpdates(isManual = false)
        }
    }

    fun checkForUpdatesManual() {
        viewModelScope.launch {
            repository.prefs.updateLastUpdateCheck(System.currentTimeMillis())
            appUpdater.checkForUpdates(isManual = true)
        }
    }

    fun startUpdateDownload(update: AvailableUpdate) {
        viewModelScope.launch {
            appUpdater.downloadAndInstall(update)
        }
    }

    fun openUnknownSourcesSettings() {
        appUpdater.openUnknownSourcesSettings()
    }

    fun retryInstallIfPermitted() {
        appUpdater.retryInstallIfPermitted()
    }

    fun dismissUpdateDialog() {
        appUpdater.dismiss()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun logCigarettes(brand: CigaretteBrand, quantity: Int) {
        viewModelScope.launch {
            repository.logCigarettes(brand, quantity)
            _slipAnimationTrigger.value += 1
        }
    }

    fun deleteLog(log: SmokeLog) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }

    fun gentleResetStreak() {
        viewModelScope.launch {
            repository.prefs.gentleResetStreak(System.currentTimeMillis())
        }
    }

    fun selectDefaultBrand(brandId: Long) {
        viewModelScope.launch {
            repository.selectDefaultBrand(brandId)
        }
    }

    fun updateBrandPrice(brand: CigaretteBrand, newPricePerStick: Double) {
        viewModelScope.launch {
            repository.updateBrandPrice(brand, newPricePerStick)
        }
    }

    fun addCustomBrand(
        name: String,
        variant: String,
        pricePerStick: Double,
        sticksPerPack: Int,
        tier: BrandTier
    ) {
        viewModelScope.launch {
            val id = repository.addCustomBrand(name, variant, pricePerStick, sticksPerPack, tier)
            repository.selectDefaultBrand(id)
        }
    }

    fun deleteBrand(brand: CigaretteBrand) {
        viewModelScope.launch {
            repository.deleteBrand(brand)
        }
    }

    fun updateBaselineSticks(sticks: Int) {
        viewModelScope.launch {
            repository.prefs.updateBaselineSticks(sticks)
        }
    }

    fun updateGoal(title: String, targetBdt: Double) {
        viewModelScope.launch {
            repository.prefs.updateGoal(title, targetBdt)
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.prefs.updateThemeMode(mode)
        }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.prefs.updateLanguage(language)
        }
    }

    fun updateHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.prefs.updateHapticsEnabled(enabled)
        }
    }

    fun updateRemindersEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            repository.prefs.updateRemindersEnabled(enabled)
            if (enabled) {
                ReminderWorker.scheduleDailyReminders(context)
            } else {
                ReminderWorker.cancelReminders(context)
            }
        }
    }

    fun toggleBookmark(tipId: Int) {
        val current = uiState.value.bookmarkedTipIds.contains(tipId)
        viewModelScope.launch {
            repository.toggleBookmark(tipId, current)
        }
    }

    fun recordCravingDefeated() {
        viewModelScope.launch {
            repository.prefs.incrementCravingsDefeated()
            _celebrationTrigger.value += 1
        }
    }

    fun exportBackupToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = repository.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open destination file")
                }
            }
            _statusMessage.value = if (result.isSuccess) {
                "Backup exported successfully."
            } else {
                "Could not export backup file."
            }
        }
    }

    fun importBackupFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Cannot read selected file")
                    repository.importBackupJson(json).getOrThrow()
                }
            }
            _statusMessage.value = result.fold(
                onSuccess = { count -> "Backup restored ($count logs imported)." },
                onFailure = { "Invalid QuitSmoke backup file." }
            )
        }
    }

    private fun computeUiState(
        prefs: UserPrefsState,
        brands: List<CigaretteBrand>,
        logs: List<SmokeLog>,
        bookmarkIds: Set<Int>,
        now: Long
    ): MainUiState {
        val defaultBrand = brands.firstOrNull { it.id == prefs.defaultBrandId }
            ?: brands.firstOrNull { it.isDefault }
            ?: brands.firstOrNull()

        val stickPrice = defaultBrand?.pricePerStickBdt ?: 16.0
        val baselineDailyCost = prefs.baselineSticksPerDay * stickPrice

        val streakMillis = (now - prefs.quitStartMillis).coerceAtLeast(0L)
        val bestStreakMillis = maxOf(prefs.bestStreakMillis, streakMillis)

        val msPerDay = 86_400_000.0
        val grossSaved = (streakMillis / msPerDay) * baselineDailyCost

        val totalLogsCost = logs.sumOf { it.totalCostBdt }
        val totalLoggedSticks = logs.sumOf { it.quantity }
        val avoidedRaw = ((streakMillis / msPerDay) * prefs.baselineSticksPerDay).toInt()
        val cigarettesAvoided = (avoidedRaw - totalLoggedSticks).coerceAtLeast(0)

        val todayKey = QuitSmokeRepository.formatDateKey(now)
        val todayLogs = logs.filter { it.dateKey == todayKey }
        val todayLost = todayLogs.sumOf { it.totalCostBdt }
        val todaySticks = todayLogs.sumOf { it.quantity }

        // Fraction of today elapsed since local midnight (or quit start if quit today)
        val startOfToday = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val effectiveDayStart = maxOf(startOfToday, prefs.quitStartMillis.coerceAtMost(now))
        val dayFraction = ((now - effectiveDayStart) / msPerDay).coerceIn(0.0, 1.0)
        val todaySavedPotential = dayFraction * baselineDailyCost
        val todayNet = todaySavedPotential - todayLost
        val netTotal = (grossSaved - totalLost(logs, prefs.quitStartMillis)).coerceAtLeast(0.0)

        val dailyProg = if (baselineDailyCost > 0) {
            (todayNet / baselineDailyCost).toFloat().coerceIn(0f, 1f)
        } else 0f
        val weeklyProg = if (baselineDailyCost > 0) {
            (netTotal / (baselineDailyCost * 7.0)).toFloat().coerceIn(0f, 1f)
        } else 0f
        val monthlyProg = if (baselineDailyCost > 0) {
            (netTotal / (baselineDailyCost * 30.0)).toFloat().coerceIn(0f, 1f)
        } else 0f

        val chart7 = buildChartData(7, now, prefs.quitStartMillis, baselineDailyCost, logs)
        val chart30 = buildChartData(30, now, prefs.quitStartMillis, baselineDailyCost, logs)

        return MainUiState(
            isReady = brands.isNotEmpty(),
            prefs = prefs,
            nowMillis = now,
            brands = brands,
            defaultBrand = defaultBrand,
            allLogs = logs,
            bookmarkedTipIds = bookmarkIds,
            todayTip = HealthTipCatalog.tipForDayOffset(0),
            yesterdayTip = HealthTipCatalog.tipForDayOffset(-1),
            streakMillis = streakMillis,
            bestStreakMillis = bestStreakMillis,
            baselineDailyCostBdt = baselineDailyCost,
            totalGrossSavedBdt = grossSaved,
            totalLostBdt = totalLogsCost,
            netTotalSavedBdt = netTotal,
            todaySavedPotentialBdt = todaySavedPotential,
            todayLostBdt = todayLost,
            todayNetSavedBdt = todayNet,
            todaySticksSmoked = todaySticks,
            cigarettesAvoided = cigarettesAvoided,
            dailyProgress = dailyProg,
            weeklyProgress = weeklyProg,
            monthlyProgress = monthlyProg,
            chart7Days = chart7,
            chart30Days = chart30
        )
    }

    private fun totalLost(logs: List<SmokeLog>, quitStartMillis: Long): Double {
        return logs.filter { it.timestampMillis >= quitStartMillis }.sumOf { it.totalCostBdt }
    }

    private fun buildChartData(
        daysCount: Int,
        nowMillis: Long,
        quitStartMillis: Long,
        baselineDailyCost: Double,
        logs: List<SmokeLog>
    ): List<DailyChartPoint> {
        val groupedLost = logs.groupBy { it.dateKey }.mapValues { entry ->
            entry.value.sumOf { it.totalCostBdt }
        }
        val dayLetters = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val list = mutableListOf<DailyChartPoint>()
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMillis

        for (i in (daysCount - 1) downTo 0) {
            val c = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -i)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }
            val key = QuitSmokeRepository.formatDateKey(c.timeInMillis)
            val lost = groupedLost[key] ?: 0.0
            val saved = if (c.timeInMillis >= quitStartMillis) {
                (baselineDailyCost - lost).coerceAtLeast(0.0)
            } else {
                0.0
            }
            val label = if (daysCount <= 7) {
                dayLetters[c.get(Calendar.DAY_OF_WEEK) - 1]
            } else {
                c.get(Calendar.DAY_OF_MONTH).toString()
            }
            list.add(DailyChartPoint(dateKey = key, label = label, savedBdt = saved, lostBdt = lost))
        }
        return list
    }

    class Factory(
        private val application: Application,
        private val repository: QuitSmokeRepository,
        private val appUpdater: AppUpdater
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuitSmokeViewModel(application, repository, appUpdater) as T
        }
    }
}
