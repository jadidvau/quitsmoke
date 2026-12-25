package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.data.local.AppLanguage
import com.example.data.local.ThemeMode
import com.example.ui.components.TactileCard
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQuitSmokeColors
import com.example.ui.util.FormatUtils
import com.example.ui.viewmodel.MainUiState

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateBaselineSticks: (Int) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onOpenBrandCatalog: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onCheckForUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalQuitSmokeColors.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleReminders(true)
        }
    }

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
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.ink,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Appearance & Language
            item {
                SectionLabel(strings.appearance)
                Spacer(modifier = Modifier.height(8.dp))
                TactileCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SegmentOption(
                            label = strings.themeLight,
                            selected = uiState.prefs.themeMode == ThemeMode.LIGHT,
                            onClick = { onSelectTheme(ThemeMode.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentOption(
                            label = strings.themeDark,
                            selected = uiState.prefs.themeMode == ThemeMode.DARK,
                            onClick = { onSelectTheme(ThemeMode.DARK) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentOption(
                            label = strings.themeSystem,
                            selected = uiState.prefs.themeMode == ThemeMode.SYSTEM,
                            onClick = { onSelectTheme(ThemeMode.SYSTEM) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = colors.border)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = strings.languageLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.muted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SegmentOption(
                            label = "English",
                            selected = uiState.prefs.language == AppLanguage.EN,
                            onClick = { onSelectLanguage(AppLanguage.EN) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentOption(
                            label = "বাংলা (Bengali)",
                            selected = uiState.prefs.language == AppLanguage.BN,
                            onClick = { onSelectLanguage(AppLanguage.BN) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Habit & BD Brand Catalog
            item {
                SectionLabel(strings.habitBaseline)
                Spacer(modifier = Modifier.height(8.dp))
                TactileCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenBrandCatalog)
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                            .testTag("open_brand_catalog_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = null,
                            tint = colors.emerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.manageBrands,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Text(
                                text = uiState.defaultBrand?.let {
                                    "${it.displayName} · ${FormatUtils.formatBdt(it.pricePerStickBdt, it.pricePerStickBdt % 1.0 != 0.0)}/${strings.perStick}"
                                } ?: "",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = colors.muted
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = colors.muted
                        )
                    }
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.sticksPerDay,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Text(
                                text = "${FormatUtils.formatBdt(uiState.baselineDailyCostBdt, false)} / day",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = colors.muted
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalIconButton(
                                onClick = {
                                    if (uiState.prefs.baselineSticksPerDay > 1) {
                                        onUpdateBaselineSticks(uiState.prefs.baselineSticksPerDay - 1)
                                    }
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = colors.subtleSurface,
                                    contentColor = colors.ink
                                )
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease daily baseline")
                            }
                            Text(
                                text = "${uiState.prefs.baselineSticksPerDay}",
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                color = colors.ink
                            )
                            FilledTonalIconButton(
                                onClick = {
                                    onUpdateBaselineSticks(uiState.prefs.baselineSticksPerDay + 1)
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = colors.subtleSurface,
                                    contentColor = colors.ink
                                )
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase daily baseline")
                            }
                        }
                    }
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.haptics,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                        Switch(
                            checked = uiState.prefs.hapticsEnabled,
                            onCheckedChange = onToggleHaptics,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.emerald
                            )
                        )
                    }
                }
            }

            // Notifications & Offline Backup
            item {
                SectionLabel(strings.backupData)
                Spacer(modifier = Modifier.height(8.dp))
                TactileCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = colors.emerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.dailyReminders,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = strings.remindersSub,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.muted
                                )
                            }
                        }
                        Switch(
                            checked = uiState.prefs.remindersEnabled,
                            onCheckedChange = { enable ->
                                if (!enable) {
                                    onToggleReminders(false)
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleReminders(true)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.emerald
                            )
                        )
                    }
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 18.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.Upload,
                        title = strings.exportJson,
                        onClick = onExportJson
                    )
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 18.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.Download,
                        title = strings.importJson,
                        onClick = onImportJson
                    )
                }
            }

            // Updates Section
            item {
                SectionLabel(strings.updatesSection)
                Spacer(modifier = Modifier.height(8.dp))
                TactileCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.SystemUpdate,
                        title = strings.checkForUpdates,
                        subtitle = "${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO} · v${BuildConfig.VERSION_NAME}",
                        onClick = onCheckForUpdates,
                        modifier = Modifier.testTag("check_updates_button")
                    )
                }
            }

            // About & Developer Profile Card (Jadid Mollik)
            item {
                SectionLabel(strings.aboutSection)
                Spacer(modifier = Modifier.height(8.dp))
                TactileCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = strings.craftedBy,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${strings.versionLabel} ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.muted
                        )
                    }
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                FormatUtils.openExternalUrl(context, BuildConfig.DEVELOPER_URL)
                            }
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                            .testTag("developer_profile_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = strings.developerProfile,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.emerald
                            )
                            Text(
                                text = "jadidmollikiub.netlify.app",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.muted
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open Jadid Mollik Developer Profile",
                            tint = colors.emerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val colors = LocalQuitSmokeColors.current
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = colors.muted,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun SegmentOption(
    label: String,
    selected: Boolean,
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
        color = if (selected) colors.emeraldSoft else colors.subtleSurface,
        border = BorderStroke(1.dp, if (selected) colors.emerald.copy(alpha = 0.5f) else colors.border)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.emerald else colors.muted
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalQuitSmokeColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.emerald,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.ink)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = colors.muted
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.muted
        )
    }
}
