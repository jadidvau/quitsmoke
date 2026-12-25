package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.update.AvailableUpdate
import com.example.data.update.UpdateUiState
import com.example.ui.theme.LocalQuitSmokeColors
import com.example.ui.util.FormatUtils

@Composable
fun UpdateStatusDialog(
    state: UpdateUiState,
    onStartDownload: (AvailableUpdate) -> Unit,
    onOpenInstallPermission: () -> Unit,
    onRetryInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalQuitSmokeColors.current

    when (state) {
        UpdateUiState.Idle -> Unit
        UpdateUiState.Checking -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = colors.card,
                title = { Text("Checking GitHub Releases", color = colors.ink) },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colors.emerald,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Looking up ${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = colors.muted) }
                }
            )
        }
        UpdateUiState.UpToDate -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = colors.card,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.emerald,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = { Text("You're up to date", color = colors.ink) },
                text = {
                    Text(
                        text = "QuitSmoke v${BuildConfig.VERSION_NAME} is the latest release available.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.emerald, contentColor = Color.White)
                    ) { Text("Done") }
                }
            )
        }
        is UpdateUiState.UpdateAvailable -> {
            val update = state.update
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = colors.card,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = colors.emerald,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = "Update Available · v${update.newVersion}",
                        color = colors.ink
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.subtleSurface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Current: v${update.currentVersion}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = colors.muted
                                )
                                Text(
                                    text = FormatUtils.formatBytes(update.fileSizeBytes),
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = colors.emerald
                                )
                            }
                        }
                        Text(
                            text = "What's New",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.ink
                        )
                        Text(
                            text = update.releaseNotes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                            modifier = Modifier
                                .heightIn(max = 180.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onStartDownload(update) },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.emerald, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Update Now") }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text("Later", color = colors.muted) }
                }
            )
        }
        is UpdateUiState.Downloading -> {
            val pct = state.progressPercent
            AlertDialog(
                onDismissRequest = {},
                containerColor = colors.card,
                title = { Text("Downloading v${state.update.newVersion}", color = colors.ink) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LinearProgressIndicator(
                            progress = { (pct / 100f).coerceIn(0f, 1f) },
                            color = colors.emerald,
                            trackColor = colors.subtleSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${FormatUtils.formatBytes(state.bytesDownloaded)} / ${FormatUtils.formatBytes(state.totalBytes)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = colors.muted
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colors.emerald
                            )
                        }
                    }
                },
                confirmButton = {}
            )
        }
        is UpdateUiState.NeedsInstallPermission -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = colors.card,
                title = { Text("Allow App Installation", color = colors.ink) },
                text = {
                    Text(
                        text = "Android requires permission to install QuitSmoke updates from this app. Enable \"Install unknown apps\" and return to complete the in-place update without losing any data.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onOpenInstallPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.emerald, contentColor = Color.White)
                    ) { Text("Open Settings") }
                },
                dismissButton = {
                    TextButton(onClick = onRetryInstall) { Text("Install", color = colors.emerald) }
                }
            )
        }
        is UpdateUiState.ReadyToInstall -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = colors.card,
                title = { Text("Installer Opened", color = colors.ink) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Confirm the update in Android's installer to keep all your local streaks, brands, and logs.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Note: If Android reports a package signature conflict during testing, ensure every release is built with the same GitHub keystore.",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.terracotta
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onRetryInstall,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.emerald, contentColor = Color.White)
                    ) { Text("Re-open Installer") }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text("Close", color = colors.muted) }
                }
            )
        }
        is UpdateUiState.Error -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = colors.card,
                title = { Text("Update Check", color = colors.ink) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                        if (state.isSignatureHint) {
                            Text(
                                text = "Tip: Consistent keystore signing is required for in-place updates over an existing install.",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.terracotta
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.emerald, contentColor = Color.White)
                    ) { Text("OK") }
                }
            )
        }
    }
}
