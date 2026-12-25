package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.example.data.model.SmokeLog
import com.example.ui.components.TactileCard
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQuitSmokeColors
import com.example.ui.util.FormatUtils
import com.example.ui.viewmodel.DailyChartPoint
import com.example.ui.viewmodel.MainUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsScreen(
    uiState: MainUiState,
    onDeleteLog: (SmokeLog) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalQuitSmokeColors.current
    val strings = LocalAppStrings.current
    var show30Days by remember { mutableStateOf(false) }

    val chartPoints = if (show30Days) uiState.chart30Days else uiState.chart7Days
    val periodSaved = chartPoints.sumOf { it.savedBdt }
    val periodLost = chartPoints.sumOf { it.lostBdt }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = strings.analyticsTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.ink
                    )
                    Text(
                        text = strings.analyticsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted
                    )
                }
            }

            // 7-day / 30-day minimalist animated bar chart
            item {
                TactileCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            LegendDot(color = colors.emerald, label = "${strings.savedLegend} ${FormatUtils.formatBdtCompact(periodSaved)}")
                            LegendDot(color = colors.terracotta, label = "${strings.lostLegend} ${FormatUtils.formatBdtCompact(periodLost)}")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RangeChip(
                            label = strings.last7Days,
                            selected = !show30Days,
                            onClick = { show30Days = false }
                        )
                        RangeChip(
                            label = strings.last30Days,
                            selected = show30Days,
                            onClick = { show30Days = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    SavedVsLostBarChart(
                        points = chartPoints,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                }
            }

            // Key lifetime stats grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatTile(
                        label = strings.lifetimeAvoided,
                        value = "${uiState.cigarettesAvoided}",
                        valueColor = colors.emerald,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = strings.cravingsDefeated,
                        value = "${uiState.prefs.cravingsDefeated}",
                        valueColor = colors.emerald,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatTile(
                        label = strings.dailyBaseline,
                        value = FormatUtils.formatBdt(uiState.baselineDailyCostBdt, false),
                        valueColor = colors.ink,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = strings.lostLegend,
                        value = FormatUtils.formatBdt(uiState.totalLostBdt, false),
                        valueColor = if (uiState.totalLostBdt > 0) colors.terracotta else colors.muted,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent logs history
            item {
                Text(
                    text = strings.recentLogs,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (uiState.allLogs.isEmpty()) {
                item {
                    TactileCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.noLogsYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                    }
                }
            } else {
                items(uiState.allLogs.take(25), key = { it.id }) { log ->
                    val timeText = remember(log.timestampMillis) {
                        SimpleDateFormat("MMM d · h:mm a", Locale.US).format(Date(log.timestampMillis))
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${log.brandName} × ${log.quantity}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = timeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.muted
                                )
                            }
                            Text(
                                text = "-${FormatUtils.formatBdt(log.totalCostBdt, false)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = colors.terracotta
                            )
                            IconButton(onClick = { onDeleteLog(log) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete log entry",
                                    tint = colors.muted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SavedVsLostBarChart(
    points: List<DailyChartPoint>,
    modifier: Modifier = Modifier
) {
    val colors = LocalQuitSmokeColors.current
    val grow = remember(points.size) { Animatable(0f) }

    LaunchedEffect(points) {
        grow.snapTo(0f)
        grow.animateTo(1f, animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.8f))
    }

    val maxValue = remember(points) {
        val m = points.maxOfOrNull { maxOf(it.savedBdt, it.lostBdt) } ?: 100.0
        maxOf(m, 50.0)
    }

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val w = size.width
            val h = size.height
            val slotW = w / points.size.coerceAtLeast(1)
            val barW = if (points.size <= 7) (slotW * 0.28f).coerceAtMost(28f) else (slotW * 0.36f).coerceAtLeast(3f)
            val gap = if (points.size <= 7) 4f else 1.5f
            val anim = grow.value

            // Hairline baseline & midpoint gridlines
            drawLine(
                color = colors.border,
                start = Offset(0f, h),
                end = Offset(w, h),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = colors.border.copy(alpha = 0.5f),
                start = Offset(0f, h * 0.5f),
                end = Offset(w, h * 0.5f),
                strokeWidth = 1.dp.toPx()
            )

            points.forEachIndexed { idx, pt ->
                val centerX = idx * slotW + slotW / 2f
                val savedH = ((pt.savedBdt / maxValue) * (h - 6f)).toFloat() * anim
                val lostH = ((pt.lostBdt / maxValue) * (h - 6f)).toFloat() * anim

                if (savedH > 1f) {
                    drawRoundRect(
                        color = colors.emerald,
                        topLeft = Offset(centerX - barW - gap / 2f, h - savedH),
                        size = Size(barW, savedH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
                if (lostH > 1f) {
                    drawRoundRect(
                        color = colors.terracotta,
                        topLeft = Offset(centerX + gap / 2f, h - lostH),
                        size = Size(barW, lostH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (points.size <= 7) {
                points.forEach { pt ->
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.muted
                    )
                }
            } else {
                listOf(points.firstOrNull(), points.getOrNull(points.size / 2), points.lastOrNull())
                    .filterNotNull()
                    .forEach { pt ->
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.muted
                        )
                    }
            }
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    val colors = LocalQuitSmokeColors.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = colors.ink
        )
    }
}

@Composable
private fun RangeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalQuitSmokeColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.emeraldSoft else colors.subtleSurface,
        border = BorderStroke(1.dp, if (selected) colors.emerald.copy(alpha = 0.45f) else colors.border),
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.emerald else colors.muted
            )
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalQuitSmokeColors.current
    TactileCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = colors.muted)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
            color = valueColor
        )
    }
}
