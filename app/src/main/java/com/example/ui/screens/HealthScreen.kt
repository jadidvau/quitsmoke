package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.HealthMilestoneCatalog
import com.example.data.local.HealthTipCatalog
import com.example.data.model.HealthMilestone
import com.example.data.model.HealthTip
import com.example.ui.components.AmbientPulseBox
import com.example.ui.components.TactileCard
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQuitSmokeColors
import com.example.ui.util.FormatUtils
import com.example.ui.viewmodel.MainUiState

@Composable
fun HealthScreen(
    uiState: MainUiState,
    onToggleBookmark: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalQuitSmokeColors.current
    val strings = LocalAppStrings.current

    val milestones = HealthMilestoneCatalog.milestones
    val activeIndex = remember(uiState.streakMillis) {
        milestones.indexOfFirst { uiState.streakMillis < it.durationMillis }
    }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var tipTab by remember { mutableIntStateOf(0) } // 0=Today, 1=Yesterday, 2=Saved

    val displayedTips: List<HealthTip> = remember(tipTab, uiState.todayTip, uiState.yesterdayTip, uiState.bookmarkedTipIds) {
        when (tipTab) {
            0 -> listOf(uiState.todayTip)
            1 -> listOf(uiState.yesterdayTip)
            else -> HealthTipCatalog.tips.filter { uiState.bookmarkedTipIds.contains(it.id) }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
                    Text(
                        text = strings.healthTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.ink
                    )
                    Text(
                        text = strings.healthSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted
                    )
                }
            }

            // Clinical recovery milestones vertical timeline
            itemsIndexed(milestones, key = { _, m -> m.id }) { index, milestone ->
                val isComplete = uiState.streakMillis >= milestone.durationMillis
                val isActive = index == activeIndex
                val rawProgress = (uiState.streakMillis.toDouble() / milestone.durationMillis.toDouble())
                    .toFloat().coerceIn(0f, 1f)
                val animatedProgress by animateFloatAsState(
                    targetValue = rawProgress,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "milestone_${milestone.id}"
                )
                val remainingMillis = (milestone.durationMillis - uiState.streakMillis).coerceAtLeast(0L)
                val expanded = expandedId == milestone.id

                MilestoneTimelineRow(
                    milestone = milestone,
                    progress = animatedProgress,
                    isComplete = isComplete,
                    isActive = isActive,
                    isLast = index == milestones.lastIndex,
                    remainingMillis = remainingMillis,
                    expanded = expanded,
                    onToggleExpand = {
                        expandedId = if (expanded) null else milestone.id
                    }
                )
            }

            // Daily Insights Section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.todaysInsight,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TipFilterChip(
                        label = strings.allTips,
                        selected = tipTab == 0,
                        onClick = { tipTab = 0 }
                    )
                    TipFilterChip(
                        label = strings.yesterdaysTip,
                        selected = tipTab == 1,
                        onClick = { tipTab = 1 }
                    )
                    TipFilterChip(
                        label = "${strings.bookmarkedTips} (${uiState.bookmarkedTipIds.size})",
                        selected = tipTab == 2,
                        onClick = { tipTab = 2 }
                    )
                }
            }

            if (displayedTips.isEmpty()) {
                item {
                    TactileCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.noTipsBookmarked,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                    }
                }
            } else {
                itemsIndexed(displayedTips, key = { _, t -> "tip_${t.id}" }) { _, tip ->
                    val bookmarked = uiState.bookmarkedTipIds.contains(tip.id)
                    TactileCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(8.dp), color = colors.emeraldSoft) {
                                Text(
                                    text = if (strings.isBengali) tip.categoryBn else tip.categoryEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.emerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = { onToggleBookmark(tip.id) }) {
                                Icon(
                                    imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark tip",
                                    tint = if (bookmarked) colors.emerald else colors.muted
                                )
                            }
                        }
                        Text(
                            text = if (strings.isBengali) tip.titleBn else tip.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (strings.isBengali) tip.bodyBn else tip.bodyEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun MilestoneTimelineRow(
    milestone: HealthMilestone,
    progress: Float,
    isComplete: Boolean,
    isActive: Boolean,
    isLast: Boolean,
    remainingMillis: Long,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val colors = LocalQuitSmokeColors.current
    val strings = LocalAppStrings.current

    Row(modifier = Modifier.fillMaxWidth()) {
        // Left timeline indicator
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(28.dp)
                .padding(top = 18.dp)
        ) {
            if (isComplete) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = strings.recoveryComplete,
                    tint = colors.emerald,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(if (isActive) 14.dp else 10.dp)
                        .clip(CircleShape)
                        .background(if (isActive) colors.emerald else colors.border)
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(78.dp)
                        .padding(top = 6.dp)
                        .background(if (isComplete) colors.emerald.copy(alpha = 0.45f) else colors.border)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        AmbientPulseBox(active = isActive, modifier = Modifier.weight(1f)) {
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onToggleExpand,
                borderColor = when {
                    isActive -> colors.emerald.copy(alpha = 0.65f)
                    isComplete -> colors.emerald.copy(alpha = 0.3f)
                    else -> colors.border
                },
                backgroundColor = if (isActive) colors.cardElevated else colors.card,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isComplete || isActive) colors.emeraldSoft else colors.subtleSurface
                    ) {
                        Text(
                            text = if (strings.isBengali) milestone.badgeBn else milestone.badgeEn,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = if (isComplete || isActive) colors.emerald else colors.muted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when {
                                isComplete -> "100%"
                                else -> "${(progress * 100).toInt()}% · ${FormatUtils.formatDurationRemaining(remainingMillis, strings.isBengali)} ${strings.remaining}"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (isComplete || isActive) colors.emerald else colors.muted
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle details",
                            tint = colors.muted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (strings.isBengali) milestone.titleBn else milestone.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (strings.isBengali) milestone.summaryBn else milestone.summaryEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = colors.emerald,
                    trackColor = colors.subtleSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(5.dp))
                )

                AnimatedVisibility(visible = expanded) {
                    Text(
                        text = if (strings.isBengali) milestone.detailBn else milestone.detailEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink.copy(alpha = 0.85f),
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TipFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalQuitSmokeColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.emeraldSoft else colors.card,
        border = BorderStroke(1.dp, if (selected) colors.emerald.copy(alpha = 0.5f) else colors.border),
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.emerald else colors.muted
            )
        }
    }
}
