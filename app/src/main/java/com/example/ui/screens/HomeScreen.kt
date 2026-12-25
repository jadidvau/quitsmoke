package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.CelebrationRippleBurst
import com.example.ui.components.ClearingSmokeBackground
import com.example.ui.components.RollingCounterText
import com.example.ui.components.SlipEmberOverlay
import com.example.ui.components.TactileCard
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQuitSmokeColors
import com.example.ui.util.FormatUtils
import com.example.ui.viewmodel.MainUiState

@Composable
fun HomeScreen(
    uiState: MainUiState,
    slipTrigger: Int,
    celebrationTrigger: Int,
    onOpenLogSheet: () -> Unit,
    onOpenCravingRescue: () -> Unit,
    onGentleReset: () -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onEditGoal: () -> Unit,
    onOpenBrands: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalQuitSmokeColors.current
    val strings = LocalAppStrings.current

    var showDailyLogMode by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    val totalSec = uiState.streakMillis / 1000L
    val days = totalSec / 86_400L
    val hours = (totalSec % 86_400L) / 3_600L
    val mins = (totalSec % 3_600L) / 60L
    val secs = totalSec % 60L

    val bestDays = uiState.bestStreakMillis / 86_400_000L
    val goalProgress = if (uiState.prefs.goalTargetBdt > 0) {
        (uiState.netTotalSavedBdt / uiState.prefs.goalTargetBdt).toFloat().coerceIn(0f, 1f)
    } else 0f

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle editorial clearing smoke background
        ClearingSmokeBackground(streakDays = uiState.streakDaysDouble)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.ink
                        )
                        Text(
                            text = strings.greetingSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .clickable { onOpenBrands() }
                            .testTag("home_brand_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.emerald)
                            )
                            Text(
                                text = uiState.defaultBrand?.let {
                                    "${it.name} · ${FormatUtils.formatBdt(it.pricePerStickBdt, it.pricePerStickBdt % 1.0 != 0.0)}"
                                } ?: "Gold Leaf · ৳16",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = colors.ink
                            )
                        }
                    }
                }
            }

            // Seamless Mode Switcher (Quit Mode vs Daily Log)
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.subtleSurface,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ModePill(
                            label = strings.quitMode,
                            selected = !showDailyLogMode,
                            selectedColor = colors.emerald,
                            onClick = { showDailyLogMode = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_quit_button")
                        )
                        ModePill(
                            label = strings.todayLogMode,
                            selected = showDailyLogMode,
                            selectedColor = colors.terracotta,
                            onClick = { showDailyLogMode = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_log_button")
                        )
                    }
                }
            }

            // Hero Savings / Daily Log Card
            item {
                AnimatedContent(
                    targetState = showDailyLogMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "hero_mode_switch"
                ) { logMode ->
                    if (!logMode) {
                        TactileCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = colors.card.copy(alpha = 0.94f),
                            contentPadding = PaddingValues(22.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.moneySavedLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.muted
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.emeraldSoft
                                ) {
                                    Text(
                                        text = "${strings.netSavingsToday}: ${FormatUtils.formatBdt(uiState.todayNetSavedBdt, false)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = if (uiState.todayNetSavedBdt >= 0) colors.emerald else colors.terracotta,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            RollingCounterText(
                                text = FormatUtils.formatBdt(uiState.netTotalSavedBdt, showDecimals = true),
                                style = MaterialTheme.typography.displayLarge,
                                color = colors.emerald,
                                countDownward = uiState.todayLostBdt > uiState.todaySavedPotentialBdt
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            HorizontalDivider(color = colors.border)
                            Spacer(modifier = Modifier.height(14.dp))

                            // Daily / Weekly / Monthly progress bars
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SavingsProgressRow(
                                    label = strings.daily,
                                    targetText = FormatUtils.formatBdt(uiState.baselineDailyCostBdt, false),
                                    progress = uiState.dailyProgress,
                                    barColor = colors.emerald
                                )
                                SavingsProgressRow(
                                    label = strings.weekly,
                                    targetText = FormatUtils.formatBdt(uiState.baselineDailyCostBdt * 7, false),
                                    progress = uiState.weeklyProgress,
                                    barColor = colors.emerald
                                )
                                SavingsProgressRow(
                                    label = strings.monthly,
                                    targetText = FormatUtils.formatBdt(uiState.baselineDailyCostBdt * 30, false),
                                    progress = uiState.monthlyProgress,
                                    barColor = colors.slate
                                )
                            }
                        }
                    } else {
                        TactileCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = colors.card.copy(alpha = 0.94f),
                            borderColor = if (uiState.todaySticksSmoked > 0) colors.terracotta.copy(alpha = 0.4f) else colors.border,
                            contentPadding = PaddingValues(22.dp)
                        ) {
                            Text(
                                text = strings.todayLogMode,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.muted
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.sticksToday,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.muted
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    RollingCounterText(
                                        text = "${uiState.todaySticksSmoked}",
                                        style = MaterialTheme.typography.displayMedium,
                                        color = if (uiState.todaySticksSmoked > 0) colors.terracotta else colors.ink,
                                        countDownward = true
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.moneyLostToday,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.muted
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    RollingCounterText(
                                        text = FormatUtils.formatBdt(uiState.todayLostBdt, false),
                                        style = MaterialTheme.typography.displayMedium,
                                        color = if (uiState.todayLostBdt > 0) colors.terracotta else colors.ink,
                                        countDownward = true
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = colors.border)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = strings.netSavingsToday,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.muted
                                )
                                Text(
                                    text = FormatUtils.formatBdt(uiState.todayNetSavedBdt, true),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                    color = if (uiState.todayNetSavedBdt >= 0) colors.emerald else colors.terracotta
                                )
                            }
                        }
                    }
                }
            }

            // Primary Tactile Actions: Craving Rescue + Discreet Log Cigarette
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onOpenCravingRescue,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("craving_rescue_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.emerald,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Air,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.cravingRescue, style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onOpenLogSheet,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("log_cigarette_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.terracotta.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.card,
                            contentColor = colors.terracotta
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.logCigarette, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Smoke-Free Streak Hero Card
            item {
                TactileCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = colors.card.copy(alpha = 0.96f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.smokeFreeStreak,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.muted
                        )
                        TextButton(
                            onClick = { showResetDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("gentle_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.gentleReset,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.muted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StreakUnit(value = "$days", label = strings.days, color = colors.ink)
                        StreakUnit(value = String.format("%02d", hours), label = strings.hours, color = colors.ink)
                        StreakUnit(value = String.format("%02d", mins), label = strings.minutes, color = colors.ink)
                        StreakUnit(value = String.format("%02d", secs), label = strings.seconds, color = colors.muted)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = colors.border)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = colors.emerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${strings.bestStreak}: ${bestDays}d",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = colors.muted
                            )
                        }
                        Text(
                            text = "${strings.avoided}: ${uiState.cigarettesAvoided}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.emerald
                        )
                    }
                }
            }

            // Personal Savings Goal Tracker
            item {
                val animatedGoal by animateFloatAsState(
                    targetValue = goalProgress,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "goal_progress"
                )
                TactileCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onEditGoal
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.emeraldSoft,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Savings,
                                        contentDescription = null,
                                        tint = colors.emerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = uiState.prefs.goalTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = strings.savingsGoal,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.muted
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = strings.editGoal,
                            tint = colors.muted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { animatedGoal },
                        color = colors.emerald,
                        trackColor = colors.subtleSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${FormatUtils.formatBdt(uiState.netTotalSavedBdt, false)} / ${FormatUtils.formatBdt(uiState.prefs.goalTargetBdt, false)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.ink
                        )
                        Text(
                            text = "${(goalProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.emerald
                        )
                    }
                }
            }

            // Today's Insight Card
            item {
                val tip = uiState.todayTip
                val isBookmarked = uiState.bookmarkedTipIds.contains(tip.id)
                TactileCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.slateSoft
                            ) {
                                Text(
                                    text = if (strings.isBengali) tip.categoryBn else tip.categoryEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.slate,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = strings.todaysInsight,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.muted
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(tip.id) },
                            modifier = Modifier.testTag("bookmark_today_tip_home")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Bookmark tip",
                                tint = if (isBookmarked) colors.emerald else colors.muted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (strings.isBengali) tip.titleBn else tip.titleEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (strings.isBengali) tip.bodyBn else tip.bodyEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        // Brief 2-second ember + smoke curl overlay when a cigarette is logged
        SlipEmberOverlay(triggerKey = slipTrigger)

        // Delicate emerald particle/ripple burst when defeating a craving
        CelebrationRippleBurst(triggerKey = celebrationTrigger)
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = colors.card,
            title = { Text(strings.gentleResetTitle, color = colors.ink) },
            text = { Text(strings.gentleResetDesc, style = MaterialTheme.typography.bodyMedium, color = colors.muted) },
            confirmButton = {
                Button(
                    onClick = {
                        onGentleReset()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.terracotta, contentColor = Color.White)
                ) {
                    Text(strings.resetConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(strings.cancel, color = colors.muted)
                }
            }
        )
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalQuitSmokeColors.current
    Surface(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.card else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, colors.border) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) selectedColor else colors.muted
            )
        }
    }
}

@Composable
private fun SavingsProgressRow(
    label: String,
    targetText: String,
    progress: Float,
    barColor: Color
) {
    val colors = LocalQuitSmokeColors.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "savings_row_$label"
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = colors.muted)
            Text(
                text = "${(progress * 100).toInt()}% of $targetText",
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = colors.ink
            )
        }
        LinearProgressIndicator(
            progress = { animated },
            color = barColor,
            trackColor = colors.subtleSurface,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(6.dp))
        )
    }
}

@Composable
private fun StreakUnit(
    value: String,
    label: String,
    color: Color
) {
    val colors = LocalQuitSmokeColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted
        )
    }
}
